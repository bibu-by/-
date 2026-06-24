package com.example.entity;

import lombok.Data;

/**
 * 教室实体类
 */
@Data
public class Classroom {
    /**
     * ID
     */
    private Integer id;
    
    /**
     * 教室名称
     */
    private String roomName;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 位置
     */
    private String location;
}
