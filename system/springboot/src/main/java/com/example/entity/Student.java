package com.example.entity;

import lombok.Data;
import java.util.Date;

/**
 * 学生实体类
 * 包含学生基本信息
 */
@Data
public class Student {
    private Long id;
    private Long userId;
    private String studentNo;
    private String name;
    private String gender;
    private String grade;
    private String phone;
    private String major;
    private Integer classId;
    private Date createTime;

    // 无参构造方法
    public Student() {
    }

    // 带参构造方法
    public Student(String studentNo, String name, String gender, String grade, String phone) {
        this.studentNo = studentNo;
        this.name = name;
        this.gender = gender;
        this.grade = grade;
        this.phone = phone;
        this.createTime = new Date();
    }

    // 添加所有必要的setter和getter方法以确保Lombok注解正确生成
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }
}