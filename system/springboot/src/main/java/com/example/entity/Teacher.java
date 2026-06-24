package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 教师实体类
 */
@Data
public class Teacher {
    /**
     * 教师ID
     */
    private Integer id;
    
    /**
     * 教师工号
     */
    private String teacherNo;
    
    /**
     * 教师姓名
     */
    private String name;
    
    /**
     * 职称
     */
    private String title;
    
    /**
     * 电话
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}