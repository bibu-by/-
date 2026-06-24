-- 1. 教室表
CREATE TABLE IF NOT EXISTS `classroom` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `room_name` varchar(50) NOT NULL COMMENT '教室名称',
  `capacity` int(11) DEFAULT '50' COMMENT '容纳人数',
  `location` varchar(100) DEFAULT NULL COMMENT '位置',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教室信息表';

-- 2. 教学计划表 (排课需求)
CREATE TABLE IF NOT EXISTS `course_plan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `class_id` int(11) NOT NULL COMMENT '班级ID',
  `course_id` int(11) NOT NULL COMMENT '课程ID',
  `teacher_id` int(11) NOT NULL COMMENT '教师ID',
  `weekly_hours` int(11) DEFAULT '1' COMMENT '每周节数',
  `semester` varchar(20) DEFAULT NULL COMMENT '学期',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学计划表';

-- 3. 课程表 (更新: 确保有 classroom_id)
-- 注意：如果 timetable 表已经存在且没有 classroom_id，需要手动执行 ALTER TABLE
-- ALTER TABLE `timetable` ADD COLUMN `classroom_id` int(11) DEFAULT NULL COMMENT '教室ID';
