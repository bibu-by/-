package com.example.controller;

import com.example.common.Result;
import com.example.entity.Clazz;
import com.example.entity.Teacher;
import com.example.entity.TimeSlot;
import com.example.entity.Timetable;
import com.example.mapper.ClazzMapper;
import com.example.mapper.TeacherMapper;
import com.example.mapper.TimeSlotMapper;
import com.example.mapper.TimetableMapper;
import com.example.service.SchedulingService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程表控制器
 * 提供课程表的增删改查接口
 */
@RestController
@RequestMapping("/timetable")
public class TimetableController {

    @Resource
    private TimetableMapper timetableMapper;
    @Resource
    private SchedulingService schedulingService;
    @Resource
    private ClazzMapper clazzMapper;
    @Resource
    private TeacherMapper teacherMapper;
    @Resource
    private TimeSlotMapper timeSlotMapper;

    /**
     * 新增课程表
     */
    @PostMapping
    public Result add(@RequestBody Timetable timetable) {
        timetableMapper.insert(timetable);
        return Result.success("课程表添加成功");
    }

    /**
     * 修改课程表
     */
    @PutMapping
    public Result update(@RequestBody Timetable timetable) {
        timetableMapper.update(timetable);
        return Result.success("课程表更新成功");
    }

    /**
     * 删除课程表
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        timetableMapper.deleteById(id);
        return Result.success("课程表删除成功");
    }

    /**
     * 根据ID查询课程表
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        Timetable timetable = timetableMapper.findById(id);
        if (timetable == null) {
            return Result.error("课程表不存在");
        }
        return Result.success(timetable);
    }

    /**
     * 查询所有课程表
     */
    @GetMapping
    public Result findAll() {
        List<Timetable> list = timetableMapper.findAll();
        return Result.success(list);
    }

    /**
     * 自动排课请求对象
     */
    public static class AutoScheduleRequest {
        private String semester;
        private List<Integer> classroomIds;
        private List<SchedulePlan> plans;

        public String getSemester() {
            return semester;
        }

        public void setSemester(String semester) {
            this.semester = semester;
        }

        public List<Integer> getClassroomIds() {
            return classroomIds;
        }

        public void setClassroomIds(List<Integer> classroomIds) {
            this.classroomIds = classroomIds;
        }

        public List<SchedulePlan> getPlans() {
            return plans;
        }

        public void setPlans(List<SchedulePlan> plans) {
            this.plans = plans;
        }
    }

    public static class SchedulePlan {
        private Integer classId;
        private String courseName;
        private Integer textbookId;
        private Integer teacherId;
        private Integer weeklyHours;
        private Integer totalHours;
        @Deprecated
        private Integer maxWeeks;
        private Integer endWeek;

        public Integer getTotalHours() { return totalHours; }
        public void setTotalHours(Integer totalHours) { this.totalHours = totalHours; }
        
        @Deprecated
        public Integer getMaxWeeks() { return maxWeeks; }
        @Deprecated
        public void setMaxWeeks(Integer maxWeeks) { this.maxWeeks = maxWeeks; }

        public Integer getEndWeek() {
            return endWeek != null ? endWeek : maxWeeks;
        }

        public void setEndWeek(Integer endWeek) {
            this.endWeek = endWeek;
        }

        public Integer getClassId() { return classId; }
        public void setClassId(Integer classId) { this.classId = classId; }
        public String getCourseName() { return courseName; }
        public void setCourseName(String courseName) { this.courseName = courseName; }
        public Integer getTextbookId() { return textbookId; }
        public void setTextbookId(Integer textbookId) { this.textbookId = textbookId; }
        public Integer getTeacherId() { return teacherId; }
        public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
        public Integer getWeeklyHours() { return weeklyHours; }
        public void setWeeklyHours(Integer weeklyHours) { this.weeklyHours = weeklyHours; }
    }

    /**
     * 自动排课
     */
    @PostMapping("/auto")
    public Result auto(@RequestBody AutoScheduleRequest request) {
        if (request == null || request.getPlans() == null || request.getPlans().isEmpty()) {
            return Result.error("未提交排课计划");
        }
        Map<String, Object> r = schedulingService.autoSchedule(request);
        return Result.success(r);
    }

    /**
     * 清空课表
     */
    @DeleteMapping
    public Result clearAll() {
        timetableMapper.deleteAll();
        return Result.success("已清空课表");
    }

    /**
     * 根据班级ID查询课程表
     */
    @GetMapping("/class/{classId}")
    public Result findByClassId(@PathVariable Long classId) {
        List<Timetable> list = timetableMapper.findAll();
        // 简单过滤（实际应该由数据库查询实现）
        List<Timetable> result = list.stream()
                .filter(timetable -> timetable.getClassId() != null && timetable.getClassId().equals(classId))
                .toList();
        return Result.success(result);
    }

    /**
     * 根据教师ID查询课程表
     */
    @GetMapping("/teacher/{teacherId}")
    public Result findByTeacherId(@PathVariable Long teacherId) {
        List<Timetable> list = timetableMapper.findAll();
        // 简单过滤（实际应该由数据库查询实现）
        List<Timetable> result = list.stream()
                .filter(timetable -> timetable.getTeacherId() != null && timetable.getTeacherId().equals(teacherId))
                .toList();
        return Result.success(result);
    }

    /**
     * 导出课程表
     */
    @GetMapping("/export")
    public void exportTimetable(HttpServletResponse response, @RequestParam(required = false) Long classId) {
        try {
            // 1. 获取数据
            List<TimeSlot> timeSlots = timeSlotMapper.findAll();
            // 按开始时间排序
            timeSlots.sort((a, b) -> {
                if (a.getStartTime() != null && b.getStartTime() != null) {
                    return a.getStartTime().compareTo(b.getStartTime());
                }
                return Long.compare(a.getId(), b.getId());
            });

            List<Timetable> timetables = timetableMapper.findAll();
            if (classId != null) {
                timetables = timetables.stream()
                        .filter(t -> t.getClassId() != null && t.getClassId().equals(classId))
                        .collect(Collectors.toList());
            }

            // 获取映射关系
            Map<Long, String> teacherMap = teacherMapper.findAll().stream()
                    .collect(Collectors.toMap(t -> Long.valueOf(t.getId()), Teacher::getName));
            Map<Long, String> classMap = clazzMapper.findAll().stream()
                    .collect(Collectors.toMap(c -> Long.valueOf(c.getId()), Clazz::getClassName));

            // 2. 创建Excel
            try (XSSFWorkbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("课程表");

                // 样式
                CellStyle headerStyle = workbook.createCellStyle();
                headerStyle.setAlignment(HorizontalAlignment.CENTER);
                headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);

                CellStyle cellStyle = workbook.createCellStyle();
                cellStyle.setAlignment(HorizontalAlignment.CENTER);
                cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
                cellStyle.setWrapText(true);

                // 3. 表头
                Row headerRow = sheet.createRow(0);
                String[] headers = {"时间段", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                    sheet.setColumnWidth(i, 20 * 256);
                }

                // 4. 数据行
                int rowNum = 1;
                for (TimeSlot slot : timeSlots) {
                    Row row = sheet.createRow(rowNum++);
                    row.setHeightInPoints(60);

                    // 时间段列
                    Cell slotCell = row.createCell(0);
                    String timeStr = (slot.getStartTime() != null ? slot.getStartTime() : "") +
                            "-" + (slot.getEndTime() != null ? slot.getEndTime() : "");
                    slotCell.setCellValue(slot.getName() + "\n" + timeStr);
                    slotCell.setCellStyle(cellStyle);

                    // 周一到周日
                    for (int day = 1; day <= 7; day++) {
                        Cell cell = row.createCell(day);
                        cell.setCellStyle(cellStyle);

                        int currentDay = day;
                        List<Timetable> entries = timetables.stream()
                                .filter(t -> t.getTimeSlotId() != null && t.getTimeSlotId().equals(slot.getId())
                                        && t.getWeekday() != null && t.getWeekday() == currentDay)
                                .collect(Collectors.toList());

                        if (!entries.isEmpty()) {
                            StringBuilder sb = new StringBuilder();
                            for (Timetable t : entries) {
                                if (sb.length() > 0) sb.append("\n----------------\n");
                                String course = t.getCourseName();
                                String teacher = teacherMap.getOrDefault(t.getTeacherId(), "");
                                if (t.getStartWeek() != null && t.getEndWeek() != null) {
                                    String suffix = "";
                                    if (t.getWeekType() != null) {
                                        if (t.getWeekType() == 1) {
                                            suffix = "/单";
                                        } else if (t.getWeekType() == 2) {
                                            suffix = "/双";
                                        }
                                    }
                                    teacher += " [" + t.getStartWeek() + "-" + t.getEndWeek() + "周" + suffix + "]";
                                }
                                String room = t.getClassroom() != null ? t.getClassroom() : "";
                                
                                if (classId == null) {
                                    String className = classMap.getOrDefault(t.getClassId(), "");
                                    sb.append(className).append("\n");
                                }
                                sb.append(course).append("\n").append(teacher).append("\n").append(room);
                            }
                            cell.setCellValue(sb.toString());
                        }
                    }
                }

                // 5. 输出
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setCharacterEncoding("utf-8");
                String fileName = URLEncoder.encode("课程表", "UTF-8").replaceAll("\\+", "%20");
                response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

                workbook.write(response.getOutputStream());
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
        }
    }
}
