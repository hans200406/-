package com.wms.dbinit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class InitCourseActivityTables implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `course_checkin` (" +
                "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "`schedule_id` BIGINT NOT NULL COMMENT '课程排课ID'," +
                "`teacher_id` BIGINT NOT NULL COMMENT '发布教师ID'," +
                "`checkin_type` VARCHAR(20) NOT NULL COMMENT '签到类型: qrcode/photo/gesture/code'," +
                "`checkin_code` VARCHAR(10) COMMENT '签到码'," +
                "`title` VARCHAR(200) COMMENT '签到标题'," +
                "`gesture_pattern` VARCHAR(200) COMMENT '手势签到图案(如: 1258)'," +
                "`status` VARCHAR(20) DEFAULT 'active' COMMENT '状态'," +
                "`end_time` DATETIME COMMENT '签到结束时间'," +
                "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程签到表'"
            );
            System.out.println("course_checkin 表已就绪");

            // 兼容旧表：尝试添加 gesture_pattern 字段
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE `course_checkin` ADD COLUMN `gesture_pattern` VARCHAR(200) COMMENT '手势签到图案(如: 1258)'"
                );
                System.out.println("course_checkin.gesture_pattern 字段已添加");
            } catch (Exception e) {
                // 字段已存在则忽略
                if (e.getMessage() != null && e.getMessage().contains("Duplicate column")) {
                    System.out.println("course_checkin.gesture_pattern 字段已存在，跳过");
                } else {
                    System.err.println("添加 gesture_pattern 字段时出错: " + e.getMessage());
                }
            }

            // 兼容旧表：尝试添加 end_time 字段
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE `course_checkin` ADD COLUMN `end_time` DATETIME COMMENT '签到结束时间'"
                );
                System.out.println("course_checkin.end_time 字段已添加");
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("Duplicate column")) {
                    System.out.println("course_checkin.end_time 字段已存在，跳过");
                } else {
                    System.err.println("添加 end_time 字段时出错: " + e.getMessage());
                }
            }

            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `course_checkin_record` (" +
                "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "`checkin_id` BIGINT NOT NULL COMMENT '签到ID，关联course_checkin'," +
                "`student_id` BIGINT NOT NULL COMMENT '学生ID'," +
                "`photo_url` VARCHAR(500) COMMENT '拍照签到上传的照片URL'," +
                "`gesture_pattern` VARCHAR(200) COMMENT '手势签到的图案序列'," +
                "`checkin_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间'," +
                "`status` VARCHAR(20) DEFAULT 'present' COMMENT '签到状态: present=出勤, late=迟到, early_leave=早退, absent=旷课'," +
                "UNIQUE KEY `uk_checkin_student` (`checkin_id`, `student_id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表'"
            );
            System.out.println("course_checkin_record 表已就绪");

            // 兼容旧表：尝试添加 status 字段
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE `course_checkin_record` ADD COLUMN `status` VARCHAR(20) DEFAULT 'present' COMMENT '签到状态: present=出勤, late=迟到, early_leave=早退, absent=旷课'"
                );
                System.out.println("course_checkin_record.status 字段已添加");
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("Duplicate column")) {
                    System.out.println("course_checkin_record.status 字段已存在，跳过");
                } else {
                    System.err.println("添加 status 字段时出错: " + e.getMessage());
                }
            }

            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `course_homework` (" +
                "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "`schedule_id` BIGINT NOT NULL," +
                "`teacher_id` BIGINT NOT NULL," +
                "`title` VARCHAR(200) NOT NULL COMMENT '作业标题'," +
                "`content` TEXT COMMENT '作业内容'," +
                "`file_url` VARCHAR(500) COMMENT '附件URL'," +
                "`deadline` DATETIME COMMENT '截止时间'," +
                "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程作业表'"
            );
            // 兼容旧表：添加 file_url 字段
            try {
                jdbcTemplate.execute("ALTER TABLE `course_homework` ADD COLUMN `file_url` VARCHAR(500) COMMENT '附件URL'");
            } catch (Exception e) { /* 字段已存在 */ }
            // 添加 allow_late_submission 字段
            try {
                jdbcTemplate.execute("ALTER TABLE `course_homework` ADD COLUMN `allow_late_submission` TINYINT(1) DEFAULT 0 COMMENT '是否允许补交 0=不允许 1=允许'");
            } catch (Exception e) { /* 字段已存在 */ }
            System.out.println("course_homework 表已就绪");

            // 作业提交表
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `course_homework_submission` (" +
                "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "`homework_id` BIGINT NOT NULL," +
                "`student_id` BIGINT NOT NULL," +
                "`content` TEXT COMMENT '提交内容'," +
                "`file_url` VARCHAR(500) COMMENT '提交附件URL'," +
                "`submitted_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "`score` DECIMAL(5,2) COMMENT '教师评分'," +
                "`comment` TEXT COMMENT '教师评语'," +
                "UNIQUE KEY `uk_homework_student` (`homework_id`, `student_id`)," +
                "INDEX `idx_homework_id` (`homework_id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表'"
            );
            System.out.println("course_homework_submission 表已就绪");
            // 添加 status 字段
            try {
                jdbcTemplate.execute("ALTER TABLE `course_homework_submission` ADD COLUMN `status` VARCHAR(20) DEFAULT 'submitted' COMMENT '提交状态: submitted=已提交, returned=已打回, graded=已评分'");
            } catch (Exception e) { /* 字段已存在 */ }

            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `course_exam` (" +
                "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "`schedule_id` BIGINT NOT NULL," +
                "`teacher_id` BIGINT NOT NULL," +
                "`title` VARCHAR(200) NOT NULL," +
                "`content` TEXT COMMENT '考试说明'," +
                "`exam_date` DATETIME COMMENT '考试时间'," +
                "`duration` INT COMMENT '考试时长(分钟)'," +
                "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程考试表'"
            );
            System.out.println("course_exam 表已就绪");

            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `course_discussion` (" +
                "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "`schedule_id` BIGINT NOT NULL," +
                "`teacher_id` BIGINT NOT NULL," +
                "`title` VARCHAR(200) NOT NULL," +
                "`content` TEXT," +
                "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程讨论表'"
            );
            System.out.println("course_discussion 表已就绪");

        } catch (Exception e) {
            System.err.println("初始化课程活动表时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}