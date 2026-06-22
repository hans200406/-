CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `user_id` INT COMMENT '用户ID',
    `title` VARCHAR(200) COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `type` VARCHAR(50) COMMENT '通知类型',
    `read_status` TINYINT DEFAULT 0 COMMENT '已读状态(0-未读,1-已读)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `related_id` BIGINT COMMENT '关联ID',
    `related_type` VARCHAR(50) COMMENT '关联类型'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';
