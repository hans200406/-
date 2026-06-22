-- 设备管理模块数据库表 - 自动执行
-- 此文件在Spring Boot启动时自动执行

USE `wms-project`;

-- 1. 创建或更新equipment表
CREATE TABLE IF NOT EXISTS equipment (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    asset_no VARCHAR(50) NOT NULL UNIQUE COMMENT '资产编号（唯一）',
    name VARCHAR(100) NOT NULL COMMENT '设备名称',
    model VARCHAR(100) NOT NULL COMMENT '型号',
    category VARCHAR(50) NOT NULL COMMENT '类别',
    unit VARCHAR(20) NOT NULL COMMENT '计量单位',
    purchase_date DATE COMMENT '购入日期',
    brand VARCHAR(50) COMMENT '品牌',
    serial_number VARCHAR(100) COMMENT '序列号',
    specification VARCHAR(100) COMMENT '规格',
    price DECIMAL(10,2) COMMENT '价格',
    fund_source VARCHAR(100) COMMENT '经费来源',
    service_life INT COMMENT '使用年限',
    supplier VARCHAR(100) COMMENT '供应商',
    warranty_period VARCHAR(50) COMMENT '保修期',
    location VARCHAR(100) COMMENT '存放位置',
    responsible_person VARCHAR(50) COMMENT '责任人',
    status INT NOT NULL DEFAULT 0 COMMENT '状态（0-在库可用，1-在库待维修，2-在库已预约，3-借出，4-送修，5-报废，6-丢失）',
    department VARCHAR(100) COMMENT '所属部门',
    is_important INT DEFAULT 0 COMMENT '是否重要设备（0-否，1-是）',
    tags VARCHAR(500) COMMENT '标签',
    attachments TEXT COMMENT '附件',
    description TEXT COMMENT '备注描述',
    is_deleted INT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_asset_no (asset_no),
    INDEX idx_name (name),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_department (department),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备主表';

-- 2. 添加新字段（如果不存在）
-- last_calibration_date
SET @dbname = DATABASE();
SET @tablename = 'equipment';
SET @columnname = 'last_calibration_date';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_schema = @dbname)
      AND (table_name = @tablename)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' DATE COMMENT ''上次检定日期''')
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- next_calibration_date
SET @columnname = 'next_calibration_date';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_schema = @dbname)
      AND (table_name = @tablename)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' DATE COMMENT ''下次检定日期''')
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- calibration_reminder
SET @columnname = 'calibration_reminder';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_schema = @dbname)
      AND (table_name = @tablename)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' VARCHAR(100) COMMENT ''检定提醒设置''')
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 创建 role_menu 关联表
CREATE TABLE IF NOT EXISTS role_menu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role_id INT NOT NULL COMMENT '角色ID',
    menu_id INT NOT NULL COMMENT '菜单ID',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 4. 补充缺失的菜单数据
INSERT IGNORE INTO menu (id, name, code, type, path, sort, is_show, status) VALUES
(10, '教学信息管理', 'teaching', 'menu', '/One', 10, 'Y', 'Y'),
(11, '课程管理', 'course', 'menu', '/One/course', 11, 'Y', 'Y'),
(12, '学期管理', 'semester', 'menu', '/One/semester', 12, 'Y', 'Y'),
(13, '校历管理', 'calendar', 'menu', '/One/calendar', 13, 'Y', 'Y'),
(14, '专业管理', 'major', 'menu', '/One/major', 14, 'Y', 'Y'),
(15, '班级管理', 'class', 'menu', '/One/class', 15, 'Y', 'Y'),
(16, '教学任务', 'task', 'menu', '/One/task', 16, 'Y', 'Y'),
(17, '教学节次', 'section', 'menu', '/One/section', 17, 'Y', 'Y'),
(18, '场馆信息管理', 'venue', 'menu', '/Two', 18, 'Y', 'Y'),
(19, '校区管理', 'campus', 'menu', '/Two/campus', 19, 'Y', 'Y'),
(20, '楼栋管理', 'building', 'menu', '/Two/building', 20, 'Y', 'Y'),
(21, '房间管理', 'room', 'menu', '/Two/room', 21, 'Y', 'Y'),
(22, '楼层平面图', 'floorplan', 'menu', '/Two/floorplan', 22, 'Y', 'Y'),
(23, '实验教学信息', 'experiment', 'menu', '/Three', 23, 'Y', 'Y'),
(24, '实验任务', 'experimentTask', 'menu', '/Three/experimentTask', 24, 'Y', 'Y'),
(25, '实验项目', 'experimentProject', 'menu', '/Three/experimentProject', 25, 'Y', 'Y'),
(26, '实验项目开设', 'experimentProjectOffering', 'menu', '/Three/experimentProjectOffering', 26, 'Y', 'Y'),
(27, '实验课程质量', 'experimentCourseQuality', 'menu', '/Three/experimentCourseQuality', 27, 'Y', 'Y'),
(28, '培养方案', 'trainingPlan', 'menu', '/Three/trainingPlan', 28, 'Y', 'Y'),
(29, '培养方案审批', 'trainingPlanApproval', 'menu', '/Three/trainingPlanApproval', 29, 'Y', 'Y'),
(30, '数据导出', 'export', 'menu', '/Three/export', 30, 'Y', 'Y'),
(31, '排课预约', 'schedule', 'menu', '/Four', 31, 'Y', 'Y'),
(32, '排课查询', 'scheduleSearch', 'menu', '/Four/scheduleSearch', 32, 'Y', 'Y'),
(33, '集中排课', 'centralizedSchedule', 'menu', '/Four/centralizedSchedule', 33, 'Y', 'Y'),
(34, '实验室预约', 'labReservation', 'menu', '/Four/labReservation', 34, 'Y', 'Y'),
(35, '预约管理', 'reservationManagement', 'menu', '/Four/reservationManagement', 35, 'Y', 'Y'),
(36, '教学申请', 'teachingApplication', 'menu', '/Four/teachingApplication', 36, 'Y', 'Y'),
(37, '教学申请管理', 'teachingApplicationManagement', 'menu', '/Four/teachingApplicationManagement', 37, 'Y', 'Y'),
(38, '使用记录', 'usageRecord', 'menu', '/Four/usageRecord', 38, 'Y', 'Y'),
(39, '使用统计', 'usageStatistics', 'menu', '/Four/statistics', 39, 'Y', 'Y'),
(40, '耗材管理', 'consumable', 'menu', '/Five', 40, 'Y', 'Y'),
(41, '耗材管理', 'consumableManage', 'menu', '/Five/consumable', 41, 'Y', 'Y'),
(42, '领用申请', 'consumableApply', 'menu', '/Five/consumableApply', 42, 'Y', 'Y'),
(43, '入库登记', 'consumableRecord', 'menu', '/Five/consumableRecord', 43, 'Y', 'Y'),
(44, '审批管理', 'consumableApproval', 'menu', '/Five/consumableApproval', 44, 'Y', 'Y'),
(45, '耗材统计', 'consumableStatistics', 'menu', '/Five/consumableStatistics', 45, 'Y', 'Y'),
(46, '实验室设备管理', 'equipment', 'menu', '/Six', 46, 'Y', 'Y'),
(47, '设备登记', 'equipmentRegister', 'menu', '/Six/equipment', 47, 'Y', 'Y'),
(48, '设备管理', 'equipmentManagement', 'menu', '/Six/equipmentManagement', 48, 'Y', 'Y'),
(49, '设备借用', 'equipmentBorrow', 'menu', '/Six/equipmentBorrow', 49, 'Y', 'Y'),
(50, '导师审批', 'equipmentBorrowAdvisor', 'menu', '/Six/equipmentBorrowAdvisor', 50, 'Y', 'Y'),
(51, '借用管理', 'equipmentBorrowManagement', 'menu', '/Six/equipmentBorrowManagement', 51, 'Y', 'Y'),
(52, '设备查询', 'equipmentQuery', 'menu', '/Six/equipmentQuery', 52, 'Y', 'Y'),
(53, '设备统计', 'equipmentStatistics', 'menu', '/Six/equipmentStatistics', 53, 'Y', 'Y'),
(60, '教学管理', 'teachingManage', 'menu', '/Seven', 60, 'Y', 'Y'),
(61, '已开设课程管理', 'teachingCourseManagement', 'menu', '/Seven/teachingCourseManagement', 61, 'Y', 'Y'),
(62, '课程成绩导入', 'teachingGradeImport', 'menu', '/Seven/teachingGradeImport', 62, 'Y', 'Y'),
(63, '我的课程', 'myCourse', 'menu', '/Seven/myCourse', 63, 'Y', 'Y');

-- 5. 初始化默认数据：超级管理员(roleId=1, code=SuperAdmin)拥有所有菜单
INSERT IGNORE INTO role_menu (role_id, menu_id)
SELECT 1, id FROM menu
WHERE id IS NOT NULL;

-- 6. 初始化教师(roleId=2)默认菜单
INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES
(2, 10), (2, 11), (2, 12), (2, 13), (2, 14), (2, 15), (2, 16), (2, 17),
(2, 18), (2, 19), (2, 20), (2, 21), (2, 22),
(2, 23), (2, 24), (2, 25), (2, 26), (2, 27), (2, 28), (2, 30),
(2, 31), (2, 32), (2, 33), (2, 34), (2, 35), (2, 36), (2, 38), (2, 39),
(2, 40), (2, 41), (2, 42), (2, 45),
(2, 46), (2, 47), (2, 48), (2, 49), (2, 52), (2, 53),
(2, 60), (2, 61), (2, 62);

-- 7. 初始化学生(roleId=3)默认菜单
INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES
(3, 31), (3, 32), (3, 34), (3, 36), (3, 38),
(3, 40), (3, 42),
(3, 46), (3, 49), (3, 52),
(3, 60), (3, 63);

-- 8. 修复teaching_application表缺少semester_id列
ALTER TABLE teaching_application ADD COLUMN IF NOT EXISTS semester_id BIGINT NULL AFTER teacher_name;

SELECT '✅ database schema initialized/updated successfully' AS message;
