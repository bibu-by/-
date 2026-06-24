package com.example.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseUpdater implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseUpdater.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Checking database schema...");
        updateStudentTable();
        updateTimetableTable();
    }

    private void updateTimetableTable() {
        try {
            // Check if 'start_week' column exists
            Integer startWeekExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'timetable' AND COLUMN_NAME = 'start_week'",
                Integer.class
            );

            if (startWeekExists != null && startWeekExists == 0) {
                logger.info("Adding 'start_week' column to timetable table...");
                jdbcTemplate.execute("ALTER TABLE timetable ADD COLUMN start_week int(11) DEFAULT 1 COMMENT '开始周'");
                logger.info("'start_week' column added successfully.");
            }

            // Check if 'end_week' column exists
            Integer endWeekExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'timetable' AND COLUMN_NAME = 'end_week'",
                Integer.class
            );

            if (endWeekExists != null && endWeekExists == 0) {
                logger.info("Adding 'end_week' column to timetable table...");
                jdbcTemplate.execute("ALTER TABLE timetable ADD COLUMN end_week int(11) DEFAULT 18 COMMENT '结束周'");
                logger.info("'end_week' column added successfully.");
            }

            // Check if 'week_type' column exists
            Integer weekTypeExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'timetable' AND COLUMN_NAME = 'week_type'",
                Integer.class
            );

            if (weekTypeExists != null && weekTypeExists == 0) {
                logger.info("Adding 'week_type' column to timetable table...");
                jdbcTemplate.execute("ALTER TABLE timetable ADD COLUMN week_type int(11) DEFAULT 0 COMMENT '周类型: 0-普通, 1-单周, 2-双周'");
                logger.info("'week_type' column added successfully.");
            }

        } catch (Exception e) {
            logger.error("Error updating timetable schema: ", e);
        }
    }

    private void updateStudentTable() {
        try {
            // Check if 'major' column exists
            Integer majorExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'student' AND COLUMN_NAME = 'major'",
                Integer.class
            );

            if (majorExists != null && majorExists == 0) {
                logger.info("Adding 'major' column to student table...");
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN major varchar(50) DEFAULT NULL COMMENT '专业'");
                logger.info("'major' column added successfully.");
            }

            // Check if 'class_id' column exists
            Integer classIdExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'student' AND COLUMN_NAME = 'class_id'",
                Integer.class
            );

            if (classIdExists != null && classIdExists == 0) {
                logger.info("Adding 'class_id' column to student table...");
                jdbcTemplate.execute("ALTER TABLE student ADD COLUMN class_id int(11) DEFAULT NULL COMMENT '班级ID'");
                logger.info("'class_id' column added successfully.");
            }

        } catch (Exception e) {
            logger.error("Error updating database schema: ", e);
        }
    }
}
