package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class TeacherTableInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            // 检查teacher表是否存在
            Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'teacher'",
                Integer.class
            );
            
            if (tableCount != null && tableCount > 0) {
                // 检查name和title字段是否存在
                Integer columnCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'teacher' AND column_name IN ('name', 'title')",
                    Integer.class
                );
                
                // 如果字段不存在或数量不足，则添加字段
                if (columnCount == null || columnCount < 2) {
                    System.out.println("正在更新teacher表结构...");
                    
                    try {
                        jdbcTemplate.execute("ALTER TABLE teacher ADD COLUMN IF NOT EXISTS name varchar(50) NOT NULL COMMENT '教师姓名'");
                        jdbcTemplate.execute("ALTER TABLE teacher ADD COLUMN IF NOT EXISTS title varchar(50) DEFAULT NULL COMMENT '职称'");
                        jdbcTemplate.execute("ALTER TABLE teacher ADD COLUMN IF NOT EXISTS phone varchar(20) DEFAULT NULL COMMENT '电话'");
                        jdbcTemplate.execute("ALTER TABLE teacher ADD COLUMN IF NOT EXISTS email varchar(100) DEFAULT NULL COMMENT '邮箱'");
                        System.out.println("teacher表字段更新完成");
                    } catch (Exception e) {
                        System.out.println("添加字段失败，可能是字段已存在: " + e.getMessage());
                    }
                }
                
                // 检查是否有数据
                Integer dataCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM teacher WHERE name IS NOT NULL",
                    Integer.class
                );
                
                // 如果没有有效数据，则插入示例数据
                if (dataCount == null || dataCount == 0) {
                    System.out.println("正在插入教师示例数据...");
                    jdbcTemplate.execute("INSERT INTO teacher (name, title, phone, email) VALUES ('张老师', '教授', '13800138001', 'zhang@example.com'), ('李老师', '副教授', '13800138002', 'li@example.com'), ('王老师', '讲师', '13800138003', 'wang@example.com'), ('赵老师', '教授', '13800138004', 'zhao@example.com'), ('陈老师', '副教授', '13800138005', 'chen@example.com')");
                    System.out.println("教师示例数据插入完成");
                }
            } else {
                // 如果表不存在，则创建表
                System.out.println("正在创建teacher表...");
                jdbcTemplate.execute("CREATE TABLE teacher (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(50) NOT NULL COMMENT '教师姓名', title VARCHAR(50) COMMENT '职称', phone VARCHAR(20) COMMENT '电话', email VARCHAR(100) COMMENT '邮箱', create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
                
                // 插入示例数据
                System.out.println("正在插入教师示例数据...");
                jdbcTemplate.execute("INSERT INTO teacher (name, title, phone, email) VALUES ('张老师', '教授', '13800138001', 'zhang@example.com'), ('李老师', '副教授', '13800138002', 'li@example.com'), ('王老师', '讲师', '13800138003', 'wang@example.com'), ('赵老师', '教授', '13800138004', 'zhao@example.com'), ('陈老师', '副教授', '13800138005', 'chen@example.com')");
                System.out.println("教师表和示例数据创建完成");
            }
        } catch (Exception e) {
            System.out.println("初始化教师表时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}