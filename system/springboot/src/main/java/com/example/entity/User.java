package com.example.entity;

import lombok.Data;

/**
 * 用户实体类
 * 包含用户基本信息，支持教师和管理员角色
 */
@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String role; // TEACHER / ADMIN / STUDENT
    private String name;
    
    // 添加所有必要的setter和getter方法以确保Lombok注解正确生成
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}


