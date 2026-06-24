-- 教学排课管理系统数据库初始化脚本
-- 确保student表包含gender字段且class_id为VARCHAR类型

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `教学管理系统` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `教学管理系统`;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建班级表
CREATE TABLE IF NOT EXISTS `clazz` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `class_name` varchar(255) DEFAULT NULL,
  `grade` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建学生表（确保class_id为VARCHAR类型，且包含gender字段）
CREATE TABLE IF NOT EXISTS `student` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `class_id` varchar(128) DEFAULT NULL COMMENT '班级ID（支持中文）',
  `student_no` varchar(255) DEFAULT NULL,
  `gender` varchar(8) DEFAULT NULL COMMENT '性别：男/女/其他',
  PRIMARY KEY (`id`),
  KEY `idx_student_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建教师表
CREATE TABLE IF NOT EXISTS `teacher` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `teacher_no` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建课程表
CREATE TABLE IF NOT EXISTS `course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `teacher` varchar(255) DEFAULT NULL,
  `credit` int DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建时间段表
CREATE TABLE IF NOT EXISTS `time_slot` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `day_of_week` int DEFAULT NULL,
  `start_time` varchar(255) DEFAULT NULL,
  `end_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建课程表
CREATE TABLE IF NOT EXISTS `timetable` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint DEFAULT NULL,
  `class_id` varchar(128) DEFAULT NULL,
  `time_slot_id` bigint DEFAULT NULL,
  `teacher_id` bigint DEFAULT NULL,
  `location` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入默认管理员账户
INSERT INTO `user` (`name`, `username`, `password`, `role`) VALUES 
('系统管理员', 'admin', 'admin', 'ADMIN')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `password` = VALUES(`password`), `role` = VALUES(`role`);

-- 插入测试数据
-- 班级数据
INSERT INTO `clazz` (`class_name`, `grade`) VALUES 
('计算机科学与技术1班', '2023级'),
('软件工程2班', '2023级'),
('网络工程3班', '2023级')
ON DUPLICATE KEY UPDATE `grade` = VALUES(`grade`);

-- 学生数据
INSERT INTO `student` (`user_id`, `class_id`, `student_no`, `gender`) VALUES 
(null, '计算机科学与技术1班', '2023001', '男'),
(null, '软件工程2班', '2023002', '女'),
(null, '网络工程3班', '2023003', '男')
ON DUPLICATE KEY UPDATE `class_id` = VALUES(`class_id`), `gender` = VALUES(`gender`);

-- 查询表结构，验证student表是否正确
SELECT '数据库初始化完成！' AS message;
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = '教学管理系统' AND TABLE_NAME = 'student';