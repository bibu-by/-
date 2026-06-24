package com.example.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

/**
 * 数据库初始化工具类
 * 用于创建数据库表结构和插入初始数据
 */
@Component
public class DatabaseInit implements ApplicationRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            Connection conn = dataSource.getConnection();
            Statement stmt = conn.createStatement();

            // 创建所有核心表
            createTables(stmt);

            stmt.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("数据库初始化失败: " + e.getMessage());
        }
    }

    private void createTables(Statement stmt) throws Exception {
        // 创建用户表
        String createUserTable = "CREATE TABLE IF NOT EXISTS `user` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`username` VARCHAR(64) NOT NULL UNIQUE COMMENT '登录账号'," +
                "`password` VARCHAR(128) NOT NULL COMMENT '密码（加密存储）'," +
                "`role` VARCHAR(16) NOT NULL COMMENT '角色：TEACHER/ADMIN'," +
                "`name` VARCHAR(64) COMMENT '姓名'," +
                "`phone` VARCHAR(32) COMMENT '联系方式'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表'";
        stmt.executeUpdate(createUserTable);

        // 创建老师表
        String createTeacherTable = "CREATE TABLE IF NOT EXISTS `teacher` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`user_id` BIGINT NOT NULL COMMENT '关联user.id'," +
                "`subject` VARCHAR(64) COMMENT '所教学科'," +
                "`title` VARCHAR(64) COMMENT '职称'," +
                "INDEX idx_teacher_user(user_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='老师表'";
        stmt.executeUpdate(createTeacherTable);

        // 创建班级表
        String createClassTable = "CREATE TABLE IF NOT EXISTS `class` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`class_name` VARCHAR(64) NOT NULL COMMENT '班级名称：如初一1班'," +
                "`grade` VARCHAR(32) COMMENT '年级'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表'";
        stmt.executeUpdate(createClassTable);

        // 创建时间槽表
        String createTimeSlotTable = "CREATE TABLE IF NOT EXISTS `time_slot` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`name` VARCHAR(64) NOT NULL COMMENT '时间段名称：如上午1节 8:00-8:45'," +
                "`start_time` VARCHAR(8) NOT NULL COMMENT '开始时间HH:mm'," +
                "`end_time` VARCHAR(8) NOT NULL COMMENT '结束时间HH:mm'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时间槽表'";
        stmt.executeUpdate(createTimeSlotTable);

        // 创建课表信息表
        String createTimetableTable = "CREATE TABLE IF NOT EXISTS `timetable` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`class_id` BIGINT NOT NULL COMMENT '班级ID'," +
                "`course_name` VARCHAR(255) NOT NULL COMMENT '课程名称'," +
                "`teacher_id` BIGINT NOT NULL COMMENT '老师ID'," +
                "`weekday` TINYINT NOT NULL COMMENT '星期：1-7'," +
                "`time_slot_id` BIGINT NOT NULL COMMENT '时间槽ID'," +
                "`classroom` VARCHAR(64) COMMENT '教室'," +
                "`textbook_id` BIGINT DEFAULT NULL COMMENT '教材ID'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课表信息表'";
        stmt.executeUpdate(createTimetableTable);

        // 创建教材表
        String createTextbookTable = "CREATE TABLE IF NOT EXISTS `textbook` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`name` VARCHAR(128) NOT NULL COMMENT '教材名称'," +
                "`author` VARCHAR(64) COMMENT '作者'," +
                "`publisher` VARCHAR(128) COMMENT '出版社'," +
                "`price` DECIMAL(10,2) COMMENT '价格'," +
                "`publish_date` VARCHAR(32) COMMENT '出版日期'," +
                "`department` VARCHAR(64) COMMENT '院系/专业'," +
                "`create_time` DATETIME COMMENT '创建时间'," +
                "`update_time` DATETIME COMMENT '更新时间'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教材表'";
        stmt.executeUpdate(createTextbookTable);

        // 创建教材教师关联表
        String createTextbookTeacherTable = "CREATE TABLE IF NOT EXISTS `textbook_teacher` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                "`textbook_id` BIGINT NOT NULL COMMENT '教材ID'," +
                "`teacher_id` BIGINT NOT NULL COMMENT '教师ID'," +
                "INDEX idx_textbook_teacher_textbook(textbook_id)," +
                "INDEX idx_textbook_teacher_teacher(teacher_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教材教师关联表'";
        stmt.executeUpdate(createTextbookTeacherTable);

        // 创建admin表（保持兼容）
        String createAdminTable = "CREATE TABLE IF NOT EXISTS `admin` (" +
                "`id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID'," +
                "`username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号'," +
                "`password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '密码'," +
                "`name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称'," +
                "`avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像'," +
                "`role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色'," +
                "PRIMARY KEY (`id`) USING BTREE," +
                "UNIQUE INDEX `username`(`username`) USING BTREE" +
                ") ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员信息' ROW_FORMAT = DYNAMIC";
        stmt.executeUpdate(createAdminTable);

        // 插入管理员数据
        try {
            String insertAdminSQL = "INSERT IGNORE INTO `admin` VALUES (1, 'admin', 'admin', '管理员', 'http://localhost:9090/files/download/avatar.png', 'ADMIN')";
            int result = stmt.executeUpdate(insertAdminSQL);
            if (result > 0) {
                System.out.println("数据库表创建完成！");
                System.out.println("管理员账号: admin");
                System.out.println("管理员密码: admin");
            }
        } catch (Exception e) {
            System.out.println("管理员数据插入失败");
        }

        // 插入教材示例数据 (计算机科学相关)
        try {
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM `textbook` ");
            if (rs.next() && rs.getInt(1) == 0) {
                String now = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(java.time.LocalDateTime.now());
                stmt.executeUpdate("INSERT INTO `textbook` (name, author, publisher, price, publish_date, department, create_time, update_time) VALUES " +
                        "('算法导论', 'Thomas H. Cormen', '机械工业出版社', 128.00, '2013-01', '信息技术与工程', '" + now + "', '" + now + "')," +
                        "('计算机网络：自顶向下方法', 'James F. Kurose', '机械工业出版社', 89.00, '2019-06', '信息技术与工程', '" + now + "', '" + now + "')," +
                        "('操作系统概念', 'Abraham Silberschatz', '高等教育出版社', 75.00, '2021-03', '信息技术与工程', '" + now + "', '" + now + "')," +
                        "('深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', 139.00, '2016-11', '信息技术与工程', '" + now + "', '" + now + "')");
                System.out.println("计算机科学相关教材示例数据插入成功！");
            }
            rs.close();
        } catch (Exception e) {
            System.out.println("教材示例数据插入失败: " + e.getMessage());
        }
    }
}