package com.example.drools;

import com.example.entity.Timetable;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Drools规则引擎使用的事实对象（Fact）
 * 封装排课过程中的所有相关信息，用于规则匹配
 */
@Data
public class ScheduleFact {

    /**
     * 当前尝试安排的课程
     */
    private Timetable currentTimetable;

    /**
     * 已安排的课程列表（用于冲突检测）
     */
    private List<Timetable> existingTimetables;

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 教室名称
     */
    private String classroom;

    /**
     * 星期几（1-7）
     */
    private Integer weekday;

    /**
     * 时间段ID
     */
    private Long timeSlotId;

    /**
     * 开始周
     */
    private Integer startWeek;

    /**
     * 结束周
     */
    private Integer endWeek;

    /**
     * 周类型：0-每周，1-单周，2-双周
     */
    private Integer weekType;

    /**
     * 规则验证结果
     */
    private boolean valid = true;

    /**
     * 冲突原因描述
     */
    private String conflictReason;

    /**
     * 冲突类型：TEACHER-教师冲突，CLASS-班级冲突，CLASSROOM-教室冲突
     */
    private String conflictType;

    public ScheduleFact() {
        this.existingTimetables = new ArrayList<>();
    }

    public ScheduleFact(Timetable current, List<Timetable> existing) {
        this.currentTimetable = current;
        this.existingTimetables = existing != null ? existing : new ArrayList<>();
        
        if (current != null) {
            this.teacherId = current.getTeacherId();
            this.classId = current.getClassId();
            this.classroom = current.getClassroom();
            this.weekday = current.getWeekday();
            this.timeSlotId = current.getTimeSlotId();
            this.startWeek = current.getStartWeek();
            this.endWeek = current.getEndWeek();
            this.weekType = current.getWeekType();
        }
    }

    /**
     * 标记存在冲突
     */
    public void markConflict(String type, String reason) {
        this.valid = false;
        this.conflictType = type;
        this.conflictReason = reason;
    }

    /**
     * 检查是否与指定周范围重叠
     */
    public boolean isWeekOverlap(Integer otherStartWeek, Integer otherEndWeek, Integer otherWeekType) {
        // 检查时间区间是否重叠
        int start = Math.max(this.startWeek, otherStartWeek);
        int end = Math.min(this.endWeek, otherEndWeek);

        if (start > end) {
            return false;
        }

        // 如果一个单周一个双周，不冲突
        if ((this.weekType == 1 && otherWeekType == 2) || (this.weekType == 2 && otherWeekType == 1)) {
            return false;
        }

        return true;
    }
}
