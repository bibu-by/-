package com.example.entity;

import lombok.Data;

/**
 * 班级实体类
 * 包含班级基本信息，如班级名称、年级等
 */
@Data
public class Clazz {
    private Integer id;
    private String className; // 如：初一1班
    private String grade;     // 年级
    
    // 添加所有必要的setter和getter方法以确保Lombok注解正确生成
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getClassName() {
        return className;
    }
    
    public void setClassName(String className) {
        this.className = className;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
}


