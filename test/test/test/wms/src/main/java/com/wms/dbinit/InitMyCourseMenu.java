package com.wms.dbinit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class InitMyCourseMenu implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            // 检查"我的课程"菜单是否已存在
            String checkMenuSql = "SELECT COUNT(*) FROM menu WHERE id = 63";
            Integer menuCount = jdbcTemplate.queryForObject(checkMenuSql, Integer.class);

            if (menuCount == null || menuCount == 0) {
                System.out.println("添加[我的课程]菜单...");
                jdbcTemplate.update(
                    "INSERT IGNORE INTO menu (id, name, code, type, path, sort, is_show, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    63, "我的课程", "myCourse", "menu", "/Seven/myCourse", 63, "Y", "Y"
                );
                System.out.println("✅ [我的课程]菜单已添加");
            } else {
                System.out.println("[我的课程]菜单已存在，无需添加");
            }

            // 检查学生角色(roleId=3)是否有教学管理菜单权限(menu_id=60)
            String checkRoleMenu60Sql = "SELECT COUNT(*) FROM role_menu WHERE role_id = 3 AND menu_id = 60";
            Integer roleMenu60Count = jdbcTemplate.queryForObject(checkRoleMenu60Sql, Integer.class);
            if (roleMenu60Count == null || roleMenu60Count == 0) {
                jdbcTemplate.update(
                    "INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES (?, ?)", 3, 60
                );
                System.out.println("✅ 学生角色已获得教学管理菜单权限");
            }

            // 检查学生角色是否有"我的课程"菜单权限(menu_id=63)
            String checkRoleMenu63Sql = "SELECT COUNT(*) FROM role_menu WHERE role_id = 3 AND menu_id = 63";
            Integer roleMenu63Count = jdbcTemplate.queryForObject(checkRoleMenu63Sql, Integer.class);
            if (roleMenu63Count == null || roleMenu63Count == 0) {
                jdbcTemplate.update(
                    "INSERT IGNORE INTO role_menu (role_id, menu_id) VALUES (?, ?)", 3, 63
                );
                System.out.println("✅ 学生角色已获得[我的课程]菜单权限");
            }

        } catch (Exception e) {
            System.err.println("初始化[我的课程]菜单时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}