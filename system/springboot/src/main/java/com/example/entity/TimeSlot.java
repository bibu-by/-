package com.example.entity;

import lombok.Data;

/**
 * 时间段实体类
 * 包含课程时间段信息，如时间段名称、开始时间、结束时间
 */
@Data
public class TimeSlot {
    private Long id;
    private String name;       // 如：上午第1节 8:00-8:45
    private String startTime;  // HH:mm
    private String endTime;    // HH:mm
    
    // 添加所有必要的setter和getter方法以确保Lombok注解正确生成
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}


