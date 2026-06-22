-- 成绩管理模块数据库表
USE `wms-project`;

-- 成绩权重配置表
CREATE TABLE IF NOT EXISTS grade_config (
    id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL COMMENT '排课ID',
    regular_weight DECIMAL(5,2) DEFAULT 33.33 COMMENT '平时成绩权重(%)',
    exam_weight DECIMAL(5,2) DEFAULT 33.33 COMMENT '期末成绩权重(%)',
    experiment_weight DECIMAL(5,2) DEFAULT 33.34 COMMENT '实验成绩权重(%)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_schedule_id (schedule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩权重配置表';

-- 学生成绩表
CREATE TABLE IF NOT EXISTS grade (
    id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL COMMENT '排课ID',
    student_id INT NOT NULL COMMENT '学生ID',
    regular_score DECIMAL(5,2) COMMENT '平时成绩',
    exam_score DECIMAL(5,2) COMMENT '期末成绩',
    experiment_score DECIMAL(5,2) COMMENT '实验成绩',
    total_score DECIMAL(5,2) COMMENT '总评成绩（加权计算）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_schedule_student (schedule_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生成绩表';