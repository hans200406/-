-- 教学管理模块菜单数据
USE `wms-project`;

-- 1. 添加教学管理模块的菜单
INSERT IGNORE INTO menu (id, name, code, type, path, sort, is_show, status) VALUES
(60, '教学管理', 'teachingManage', 'menu', '/Seven', 60, 'Y', 'Y'),
(61, '已开设课程管理', 'teachingCourseManagement', 'menu', '/Seven/teachingCourseManagement', 61, 'Y', 'Y'),
(62, '课程成绩导入', 'teachingGradeImport', 'menu', '/Seven/teachingGradeImport', 62, 'Y', 'Y'),
(63, '课程成绩查询', 'myGrade', 'menu', '/Seven/myGrade', 63, 'Y', 'Y'),
(64, '我的课程', 'myCourse', 'menu', '/Seven/myCourse', 64, 'Y', 'Y');

-- 2. 超级管理员(roleId=1)拥有所有新菜单
INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES
(1, 60), (1, 61), (1, 62), (1, 63), (1, 64);

-- 3. 教师角色(roleId=2)拥有教学管理菜单（教师需要查看自己的课程和导入成绩）
INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES
(2, 60), (2, 61), (2, 62), (2, 64);

-- 4. 学生角色(roleId=3)拥有我的成绩菜单
INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES
(3, 60), (3, 63), (3, 64);

SELECT '✅ 教学管理模块菜单已成功添加' AS message;
