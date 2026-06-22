CREATE TABLE IF NOT EXISTS `permission` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `name` varchar(100) NOT NULL COMMENT '权限名称',
  `code` varchar(50) NOT NULL COMMENT '权限代码',
  `parent_id` int(11) DEFAULT NULL COMMENT '父权限ID',
  `type` varchar(20) DEFAULT NULL COMMENT '权限类型',
  `api_path` varchar(255) DEFAULT NULL COMMENT 'API路径',
  `http_method` varchar(10) DEFAULT NULL COMMENT 'HTTP请求方法',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` int(1) DEFAULT 1 COMMENT '状态',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';