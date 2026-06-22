-- 删除旧表（如果存在）
DROP TABLE IF EXISTS `equipment_management`;

-- 重新创建表
CREATE TABLE `equipment_management` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `equipment_id` int NOT NULL COMMENT '关联设备主表ID',
  `status` int DEFAULT '0' COMMENT '状态：0-在库-可用，1-在库-待维修，2-在库-已预约，3-借出，4-送修，5-报废，6-丢失',
  `location` varchar(200) DEFAULT NULL COMMENT '位置',
  `responsible_person` varchar(100) DEFAULT NULL COMMENT '责任人',
  `attachments` text COMMENT '附件',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_equipment_id` (`equipment_id`),
  KEY `idx_equipment_id` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备管理表';
