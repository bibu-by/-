package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 教室申请实体类
 */
@Data
public class ClassroomApplication {
    private Long id;
    private Long studentId;
    private Integer classroomId;
    private LocalDateTime applicationDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose;
    private String status;
    private LocalDateTime createTime;
    
    private String studentName;
    private String classroomName;
}
