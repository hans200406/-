-- 学生课程菜单数据
USE `wms-project`;

-- 1. 添加"我的课程"菜单
INSERT IGNORE INTO menu (id, name, code, type, path, sort, is_show, status) VALUES
(63, '我的课程', 'myCourse', 'menu', '/Seven/myCourse', 63, 'Y', 'Y');

-- 2. 学生角色(roleId=3)拥有教学管理菜单和我的课程
INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES
(3, 60), (3, 63);

SELECT '✅ 学生课程菜单已成功添加' AS message;