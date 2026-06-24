package com.example.entity;

import lombok.Data;

/**
 * 教材教师关联实体类
 */
@Data
public class TextbookTeacher {
    /**
     * ID
     */
    private Long id;
    
    /**
     * 教材ID
     */
    private Long textbookId;
    
    /**
     * 教师ID
     */
    private Integer teacherId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTextbookId() {
        return textbookId;
    }

    public void setTextbookId(Long textbookId) {
        this.textbookId = textbookId;
    }

    public Integer getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Integer teacherId) {
        this.teacherId = teacherId;
    }
}
