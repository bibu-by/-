package com.example.entity;

import lombok.Data;

/**
 * 课程表实体类
 * 包含排课信息，如班级、课程、教师、时间、教室等
 */
@Data
public class Timetable {
    private Long id;
    private Long classId;
    /**
     * 课程名称
     */
    private String courseName;
    private Long teacherId;
    private Integer weekday;  // 1-7 (周一到周日)
    private Long timeSlotId;  // 对应 time_slot.id
    private String classroom; // 教室名称 (保留以兼容旧代码)
    private Integer classroomId; // 教室ID (新加)
    
    private Integer startWeek; // 开始周
    private Integer endWeek; // 结束周
    
    private Integer weekType; // 周类型: 0-普通, 1-单周, 2-双周

    // 添加所有必要的setter和getter方法以确保Lombok注解正确生成
    /**
     * 教材ID
     */
    private Long textbookId;

    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getClassId() {
        return classId;
    }
    
    public void setClassId(Long classId) {
        this.classId = classId;
    }
    
    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public Long getTeacherId() {
        return teacherId;
    }
    
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
    
    public Integer getWeekday() {
        return weekday;
    }
    
    public void setWeekday(Integer weekday) {
        this.weekday = weekday;
    }
    
    public Long getTimeSlotId() {
        return timeSlotId;
    }
    
    public void setTimeSlotId(Long timeSlotId) {
        this.timeSlotId = timeSlotId;
    }
    
    public String getClassroom() {
        return classroom;
    }
    
    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Integer classroomId) {
        this.classroomId = classroomId;
    }

    public Integer getStartWeek() {
        return startWeek;
    }

    public void setStartWeek(Integer startWeek) {
        this.startWeek = startWeek;
    }

    public Integer getEndWeek() {
        return endWeek;
    }

    public void setEndWeek(Integer endWeek) {
        this.endWeek = endWeek;
    }

    public Integer getWeekType() {
        return weekType;
    }

    public void setWeekType(Integer weekType) {
        this.weekType = weekType;
    }
}


