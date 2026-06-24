package com.example.service;

import com.example.controller.TimetableController;
import com.example.drools.ScheduleFact;
import com.example.entity.Classroom;
import com.example.entity.TimeSlot;
import com.example.entity.Timetable;
import com.example.mapper.ClassroomMapper;
import com.example.mapper.TimeSlotMapper;
import com.example.mapper.TimetableMapper;
import jakarta.annotation.Resource;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 排课服务类
 * 集成Drools规则引擎进行冲突检测
 * 核心算法：基于DFS（深度优先搜索）的回溯算法 + 贪心策略
 */
@Service
public class SchedulingService {
    @Resource
    private TimeSlotMapper timeSlotMapper;
    @Resource
    private ClassroomMapper classroomMapper;
    @Resource
    private TimetableMapper timetableMapper;

    /**
     * Drools规则引擎容器，用于创建规则会话
     */
    @Resource
    private KieContainer kieContainer;

    /**
     * 自动排课主方法
     * 算法流程：
     * 1. 数据准备：查询时段、教室信息
     * 2. 任务生成：根据教学计划生成排课任务列表
     * 3. 贪心排序：按周课时数降序排序，优先安排课时多的课程
     * 4. 容量检查：检查可用时段和教室是否足够
     * 5. DFS回溯：递归搜索可行解
     * 6. 结果保存：将排课结果保存到数据库
     *
     * @param request 排课请求，包含教学计划和可选的指定教室列表
     * @return 排课结果，包含成功创建的课程数量和提示信息
     */
    public Map<String, Object> autoSchedule(TimetableController.AutoScheduleRequest request) {
        List<TimetableController.SchedulePlan> plans = request.getPlans();
        List<Integer> classroomIds = request.getClassroomIds();

        // 检查是否有教学计划
        if (CollectionUtils.isEmpty(plans)) {
            Map<String, Object> r = new HashMap<>();
            r.put("created", 0);
            r.put("message", "无教学计划");
            return r;
        }

        // 获取或初始化时间段列表
        List<TimeSlot> slots = timeSlotMapper.findAll();
        if (CollectionUtils.isEmpty(slots)) {
            List<TimeSlot> defaults = defaultTimeSlots();
            for (TimeSlot t : defaults) {
                timeSlotMapper.insert(t);
            }
            slots = timeSlotMapper.findAll();
        }

        // 获取教室列表，优先使用指定的教室
        List<Classroom> rooms = new ArrayList<>();
        try {
            // 如果指定了教室ID，则只查询指定的教室
            if (!CollectionUtils.isEmpty(classroomIds)) {
                for (Integer id : classroomIds) {
                    Classroom c = classroomMapper.selectById(id);
                    if (c != null) {
                        rooms.add(c);
                    }
                }
            } else {
                rooms = classroomMapper.selectAll();
            }
        } catch (Exception ignored) {
        }

        // 如果没有找到教室，使用默认教室列表
        List<String> roomNames;
        if (CollectionUtils.isEmpty(rooms)) {
            roomNames = Arrays.asList("A-101", "A-102", "B-201", "B-202", "C-301", "C-302");
        } else {
            roomNames = rooms.stream().map(Classroom::getRoomName).filter(Objects::nonNull).collect(Collectors.toList());
            if (roomNames.isEmpty()) {
                roomNames = Arrays.asList("A-101", "A-102", "B-201", "B-202", "C-301", "C-302");
            }
        }

        // 生成排课任务列表
        // 每个教学计划根据周课时数生成对应数量的任务
        List<Task> tasks = new ArrayList<>();
        for (TimetableController.SchedulePlan p : plans) {
            // 如果提供了总课时和结束周，计算每周课时数
            if (p.getTotalHours() != null && p.getEndWeek() != null && p.getEndWeek() > 0) {
                int calculatedWeekly = (int) Math.ceil((double) p.getTotalHours() / p.getEndWeek());
                if (calculatedWeekly > 0) {
                    p.setWeeklyHours(calculatedWeekly);
                }
            }
            // 根据周课时数生成任务，每周一节对应一个任务
            int count = p.getWeeklyHours() == null ? 1 : Math.max(1, p.getWeeklyHours());
            for (int i = 0; i < count; i++) {
                tasks.add(new Task(p));
            }
        }

        // 贪心策略：按周课时数降序排序，优先安排课时多的课程
        // 这样可以提高找到可行解的概率
        tasks.sort((a, b) -> {
            int aw = a.plan.getWeeklyHours() == null ? 1 : a.plan.getWeeklyHours();
            int bw = b.plan.getWeeklyHours() == null ? 1 : b.plan.getWeeklyHours();
            return Integer.compare(bw, aw);
        });

        // 计算总容量：工作日数 × 每天时段数 × 教室数
        int weekdays = 5;
        int capacity = weekdays * slots.size() * roomNames.size();

        // 检查任务数量是否超过容量
        if (tasks.size() > capacity) {
            Map<String, Object> r = new HashMap<>();
            r.put("created", 0);
            r.put("message", "可用时段与教室不足");
            return r;
        }

        // 初始化占用记录（已废弃，使用Map方式替代）
        Set<String> teacherBusy = new HashSet<>();
        Set<String> classBusy = new HashSet<>();
        Set<String> roomBusy = new HashSet<>();
        List<Timetable> result = new ArrayList<>();

        // 根据任务中的最大结束周计算全局截止时间，默认20周
        int deadline = 20;
        for (Task t : tasks) {
            if (t.plan.getEndWeek() != null && t.plan.getEndWeek() > deadline) {
                deadline = t.plan.getEndWeek();
            }
        }

        // 使用Map记录各维度的周范围占用情况
        // key格式：教师ID/班级ID/教室名#星期#时段ID
        // value：该组合占用的周范围列表
        Map<String, List<WeekRange>> teacherOccupancy = new HashMap<>();
        Map<String, List<WeekRange>> classOccupancy = new HashMap<>();
        Map<String, List<WeekRange>> roomOccupancy = new HashMap<>();

        // 执行DFS回溯算法搜索可行解
        boolean ok = dfs(0, tasks, weekdays, slots, roomNames, teacherOccupancy, classOccupancy, roomOccupancy, result, deadline);
        if (!ok) {
            Map<String, Object> r = new HashMap<>();
            r.put("created", 0);
            r.put("message", "排课未找到可行解");
            return r;
        }

        // 保存排课结果到数据库
        try {
            timetableMapper.deleteAll();
        } catch (Exception ignored) {
        }
        for (Timetable t : result) {
            timetableMapper.insert(t);
        }

        Map<String, Object> r = new HashMap<>();
        r.put("created", result.size());
        r.put("message", "排课完成");
        return r;
    }

    /**
     * DFS回溯算法核心方法
     * 递归地为每个任务寻找可行的时间、教室安排
     *
     * @param idx 当前处理的任务索引
     * @param tasks 任务列表
     * @param weekdays 工作日数量（周一到周五）
     * @param slots 可用时段列表
     * @param roomNames 可用教室名称列表
     * @param teacherOccupancy 教师占用记录 Map<key, List<WeekRange>>
     * @param classOccupancy 班级占用记录 Map<key, List<WeekRange>>
     * @param roomOccupancy 教室占用记录 Map<key, List<WeekRange>>
     * @param out 输出结果列表，存储已安排的课程
     * @param deadline 最大周数限制
     * @return true-找到可行解，false-无解
     */
    private boolean dfs(int idx,
                        List<Task> tasks,
                        int weekdays,
                        List<TimeSlot> slots,
                        List<String> roomNames,
                        Map<String, List<WeekRange>> teacherOccupancy,
                        Map<String, List<WeekRange>> classOccupancy,
                        Map<String, List<WeekRange>> roomOccupancy,
                        List<Timetable> out,
                        int deadline) {
        // 所有任务都已安排，找到可行解
        if (idx >= tasks.size()) return true;

        Task task = tasks.get(idx);

        // 生成星期列表并随机打乱，增加解的多样性
        List<Integer> days = new ArrayList<>();
        for (int d = 1; d <= weekdays; d++) days.add(d);
        Collections.shuffle(days, new Random(1L + idx));

        // 获取课程持续时间（周数）
        int duration = task.plan.getEndWeek() != null ? task.plan.getEndWeek() : 16;

        // 遍历所有可能的组合：星期 × 时段 × 教室
        for (Integer day : days) {
            for (TimeSlot slot : slots) {
                for (String room : roomNames) {
                    // 生成占用记录的key
                    String tk = key(task.plan.getTeacherId(), day, slot.getId());  // 教师+星期+时段
                    String ck = key(task.plan.getClassId(), day, slot.getId());    // 班级+星期+时段
                    String rk = key(room, day, slot.getId());                      // 教室+星期+时段

                    // 获取当前组合在各维度的已占用周范围
                    List<WeekRange> tOcc = teacherOccupancy.getOrDefault(tk, Collections.emptyList());
                    List<WeekRange> cOcc = classOccupancy.getOrDefault(ck, Collections.emptyList());
                    List<WeekRange> rOcc = roomOccupancy.getOrDefault(rk, Collections.emptyList());

                    // 合并所有占用记录，用于查找可用周范围
                    List<WeekRange> combined = new ArrayList<>();
                    combined.addAll(tOcc);
                    combined.addAll(cOcc);
                    combined.addAll(rOcc);

                    // 查找可用的周范围
                    WeekRange available = findAvailableWeeks(duration, deadline, combined);

                    // 没有可用周范围，跳过此组合
                    if (available == null) {
                        continue;
                    }

                    // 创建候选课程安排对象
                    Timetable candidate = new Timetable();
                    candidate.setClassId(task.plan.getClassId().longValue());
                    candidate.setCourseName(task.plan.getCourseName());
                    candidate.setTextbookId(task.plan.getTextbookId() != null ? task.plan.getTextbookId().longValue() : null);
                    candidate.setTeacherId(task.plan.getTeacherId().longValue());
                    candidate.setWeekday(day);
                    candidate.setTimeSlotId(slot.getId());
                    candidate.setClassroom(room);
                    candidate.setStartWeek(available.start);
                    candidate.setEndWeek(available.end);
                    candidate.setWeekType(available.type);

                    // 使用Drools规则引擎检测冲突
                    if (checkConflictWithDrools(candidate, out)) {
                        continue; // Drools检测到冲突，跳过此安排
                    }

                    // 记录占用情况
                    addOccupancy(teacherOccupancy, tk, available);
                    addOccupancy(classOccupancy, ck, available);
                    addOccupancy(roomOccupancy, rk, available);

                    // 添加到结果列表
                    out.add(candidate);

                    // 递归处理下一个任务
                    if (dfs(idx + 1, tasks, weekdays, slots, roomNames, teacherOccupancy, classOccupancy, roomOccupancy, out, deadline)) {
                        return true;
                    }

                    // 回溯：撤销当前选择，尝试其他组合
                    out.remove(out.size() - 1);
                    removeOccupancy(teacherOccupancy, tk);
                    removeOccupancy(classOccupancy, ck);
                    removeOccupancy(roomOccupancy, rk);
                }
            }
        }
        // 遍历完所有组合仍未找到可行解
        return false;
    }

    /**
     * 添加占用记录
     * 将周范围添加到指定key的占用列表中
     *
     * @param map 占用记录Map
     * @param key 占用记录的key
     * @param range 要添加的周范围
     */
    private void addOccupancy(Map<String, List<WeekRange>> map, String key, WeekRange range) {
        map.computeIfAbsent(key, k -> new ArrayList<>()).add(range);
    }

    /**
     * 移除占用记录
     * 从指定key的占用列表中移除最后一个周范围（回溯时使用）
     *
     * @param map 占用记录Map
     * @param key 占用记录的key
     */
    private void removeOccupancy(Map<String, List<WeekRange>> map, String key) {
        List<WeekRange> list = map.get(key);
        if (list != null && !list.isEmpty()) {
            list.remove(list.size() - 1);
        }
    }

    /**
     * 查找可用的周范围
     * 策略：
     * 1. 优先查找连续周次（每周上课，type=0）
     * 2. 如果连续周次不可行且满足条件，尝试单周（type=1）或双周（type=2）
     *
     * @param duration 需要的周数
     * @param deadline 最大周数限制
     * @param occupied 已占用的周范围列表
     * @return 可用的周范围，如果找不到则返回null
     */
    private WeekRange findAvailableWeeks(int duration, int deadline, List<WeekRange> occupied) {
        // 1. 扫描连续周次（每周上课，type=0）
        // 需要找到duration个连续的周次
        for (int s = 1; s <= deadline - duration + 1; s++) {
            int e = s + duration - 1;
            WeekRange candidate = new WeekRange(s, e, 0);
            if (!isConflict(candidate, occupied)) {
                return candidate;
            }
        }

        // 2. 尝试单双周（当duration*2 <= deadline时）
        // 单双周可以将课程分散到更多时间段，提高利用率
        if (duration * 2 <= deadline) {
            // 尝试单周（从第1周开始，type=1）
            // duration周的单周课程实际跨度为：1 + (duration-1)*2
            // 例如：duration=2 -> 第1、3周，跨度为3周
            int endOdd = 1 + (duration - 1) * 2;
            if (endOdd <= deadline) {
                WeekRange candidate = new WeekRange(1, endOdd, 1);
                if (!isConflict(candidate, occupied)) {
                    return candidate;
                }
            }

            // 尝试双周（从第2周开始，type=2）
            int endEven = 2 + (duration - 1) * 2;
            if (endEven <= deadline) {
                WeekRange candidate = new WeekRange(2, endEven, 2);
                if (!isConflict(candidate, occupied)) {
                    return candidate;
                }
            }
        }

        return null;
    }

    /**
     * 检查候选周范围是否与已占用列表冲突
     *
     * @param candidate 候选周范围
     * @param occupied 已占用的周范围列表
     * @return true-存在冲突，false-无冲突
     */
    private boolean isConflict(WeekRange candidate, List<WeekRange> occupied) {
        if (occupied == null || occupied.isEmpty()) return false;
        for (WeekRange existing : occupied) {
            if (candidate.overlaps(existing)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 周范围内部类
     * 表示一个课程安排的周次范围（开始周、结束周、周类型）
     */
    private static class WeekRange {
        int start;  // 开始周
        int end;    // 结束周
        int type;   // 周类型：0=每周，1=单周，2=双周

        WeekRange(int start, int end, int type) {
            this.start = start;
            this.end = end;
            this.type = type;
        }

        /**
         * 检查两个周范围是否重叠
         * 重叠判断逻辑：
         * 1. 首先检查时间区间是否有交集
         * 2. 如果一个是单周一个是双周，一定不冲突
         * 3. 根据周类型判断具体是否有冲突
         *
         * @param other 另一个周范围
         * @return true-存在重叠，false-无重叠
         */
        boolean overlaps(WeekRange other) {
            // 计算两个周范围的时间交集
            int s = Math.max(this.start, other.start);
            int e = Math.min(this.end, other.end);

            // 时间区间无交集，一定不冲突
            if (s > e) {
                return false;
            }

            // 单周和双周一定不冲突（奇偶性不同）
            if ((this.type == 1 && other.type == 2) || (this.type == 2 && other.type == 1)) {
                return false;
            }

            // 确定有效的周类型进行判断
            int effectiveType;
            if (this.type == other.type) {
                effectiveType = this.type;  // 相同类型
            } else {
                // 一个是每周(0)，另一个是单双周(1或2)，以单双周为准
                effectiveType = (this.type == 0) ? other.type : this.type;
            }

            // 根据有效周类型判断冲突
            if (effectiveType == 1) {
                // 单周：检查交集区间是否包含奇数周
                if (s % 2 != 0) return true;  // 开始周是奇数，有冲突
                if (e >= s + 1) return true;  // 区间长度>=2，一定包含奇数
                return false;
            } else if (effectiveType == 2) {
                // 双周：检查交集区间是否包含偶数周
                if (s % 2 == 0) return true;  // 开始周是偶数，有冲突
                if (e >= s + 1) return true;  // 区间长度>=2，一定包含偶数
                return false;
            } else {
                // 每周上课，只要时间区间有交集就一定冲突
                return true;
            }
        }
    }

    /**
     * 生成占用记录的key
     * 格式：a#b#c（使用#作为分隔符）
     *
     * @param a 第一个维度（教师ID/班级ID/教室名）
     * @param b 第二个维度（星期）
     * @param c 第三个维度（时段ID）
     * @return 组合后的key字符串
     */
    private String key(Object a, Object b, Object c) {
        return a + "#" + b + "#" + c;
    }

    /**
     * 生成默认时间段列表
     * 当数据库中没有时间段数据时使用
     *
     * @return 默认的5个时间段
     */
    private List<TimeSlot> defaultTimeSlots() {
        List<TimeSlot> list = new ArrayList<>();
        list.add(build("上午第1节 08:00-08:45", "08:00", "08:45"));
        list.add(build("上午第2节 09:00-09:45", "09:00", "09:45"));
        list.add(build("上午第3节 10:00-10:45", "10:00", "10:45"));
        list.add(build("下午第1节 14:00-14:45", "14:00", "14:45"));
        list.add(build("下午第2节 15:00-15:45", "15:00", "15:45"));
        return list;
    }

    /**
     * 构建时间段对象
     *
     * @param name 时间段名称
     * @param start 开始时间
     * @param end 结束时间
     * @return 构建好的TimeSlot对象
     */
    private TimeSlot build(String name, String start, String end) {
        TimeSlot t = new TimeSlot();
        t.setName(name);
        t.setStartTime(start);
        t.setEndTime(end);
        return t;
    }

    /**
     * 排课任务内部类
     * 封装一个教学计划作为排课任务
     */
    private static class Task {
        final TimetableController.SchedulePlan plan;  // 教学计划

        Task(TimetableController.SchedulePlan p) {
            this.plan = p;
        }
    }

    /**
     * 使用Drools规则引擎检测排课冲突
     * 通过规则引擎验证候选课程安排是否与已存在的安排冲突
     *
     * @param candidate 候选课程安排
     * @param existing 已存在的课程安排列表
     * @return true-存在冲突，false-无冲突
     */
    public boolean checkConflictWithDrools(Timetable candidate, List<Timetable> existing) {
        // 创建KieSession（规则会话）
        KieSession kieSession = kieContainer.newKieSession();
        try {
            // 创建事实对象，封装候选安排和已有安排
            ScheduleFact fact = new ScheduleFact(candidate, existing);

            // 将事实插入规则引擎
            kieSession.insert(fact);

            // 触发所有规则进行冲突检测
            kieSession.fireAllRules();

            // 返回验证结果
            if (!fact.isValid()) {
                System.out.println("Drools规则检测到冲突: " + fact.getConflictReason());
            }
            return !fact.isValid();
        } finally {
            // 释放规则会话资源
            kieSession.dispose();
        }
    }

    /**
     * 验证排课方案（供外部调用）
     * 使用Drools规则引擎验证单个课程安排是否冲突
     *
     * @param timetable 待验证的课程安排
     * @return 验证结果Map，包含：
     *         - valid: 是否通过验证（boolean）
     *         - conflictReason: 冲突原因（如果有）
     *         - conflictType: 冲突类型（如果有）
     */
    public Map<String, Object> validateTimetable(Timetable timetable) {
        Map<String, Object> result = new HashMap<>();

        // 查询数据库中所有已存在的课表作为验证上下文
        List<Timetable> existing = timetableMapper.findAll();

        // 使用Drools检测冲突
        boolean hasConflict = checkConflictWithDrools(timetable, existing);

        result.put("valid", !hasConflict);
        if (hasConflict) {
            // 重新执行获取详细的冲突原因
            KieSession kieSession = kieContainer.newKieSession();
            try {
                ScheduleFact fact = new ScheduleFact(timetable, existing);
                kieSession.insert(fact);
                kieSession.fireAllRules();
                result.put("conflictReason", fact.getConflictReason());
                result.put("conflictType", fact.getConflictType());
            } finally {
                kieSession.dispose();
            }
        }

        return result;
    }
}
