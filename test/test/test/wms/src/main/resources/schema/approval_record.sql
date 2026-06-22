CREATE TABLE IF NOT EXISTS `lab_reservation_approval` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reservation_id` BIGINT NOT NULL COMMENT '预约ID',
    `approver_id` INT COMMENT '审批人ID',
    `approver_name` VARCHAR(100) COMMENT '审批人姓名',
    `approval_status` VARCHAR(50) NOT NULL COMMENT '审批状态(approved/rejected)',
    `approval_remark` TEXT COMMENT '审批意见',
    `approval_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_reservation_id` (`reservation_id`),
    INDEX `idx_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约审批记录表';
