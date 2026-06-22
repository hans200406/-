package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.Menu;
import com.wms.entity.RoleMenu;
import com.wms.entity.User;
import com.wms.mapper.MenuMapper;
import com.wms.mapper.RoleMenuMapper;
import com.wms.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired(required = false)
    private MenuMapper menuMapper;

    @Autowired(required = false)
    private RoleMenuMapper roleMenuMapper;

    // ==================== 登录相关 ====================

    /**
     * 登录接口（PC端和小程序共用）
     * PC端期望: { code: 200, data: { user: {...}, menus: [...] } }
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String no = params.get("no");
            String password = params.get("password");

            if (no == null || no.isEmpty() || password == null || password.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "请输入账号和密码");
                return result;
            }

            var wrapper = Wrappers.<User>lambdaQuery()
                    .eq(User::getNo, no)
                    .eq(User::getPassword, password);
            User user = userMapper.selectOne(wrapper);

            if (user == null) {
                result.put("code", 401);
                result.put("msg", "账号或密码错误");
                return result;
            }

            if (!"Y".equals(user.getIsValid()) && !"1".equals(user.getIsValid())) {
                result.put("code", 403);
                result.put("msg", "账号已被禁用");
                return result;
            }

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("name", user.getName());
            userInfo.put("no", user.getNo());
            userInfo.put("roleId", user.getRoleId());
            userInfo.put("phone", user.getPhone());

            int roleId = user.getRoleId();
            String roleName;
            switch (roleId) {
                case 1: roleName = "超级管理员"; break;
                case 2: roleName = "教师"; break;
                case 3: roleName = "学生"; break;
                default: roleName = "用户"; break;
            }
            userInfo.put("roleName", roleName);

            // 查询菜单列表（PC端需要）
            List<Map<String, Object>> menus = new ArrayList<>();
            try {
                if (roleMenuMapper != null && menuMapper != null) {
                    var rmWrapper = new LambdaQueryWrapper<RoleMenu>()
                            .eq(RoleMenu::getRoleId, roleId);
                    List<RoleMenu> roleMenus = roleMenuMapper.selectList(rmWrapper);
                    if (!roleMenus.isEmpty()) {
                        List<Integer> menuIds = roleMenus.stream()
                                .map(RoleMenu::getMenuId).collect(Collectors.toList());
                        var menuWrapper = new LambdaQueryWrapper<Menu>()
                                .in(Menu::getId, menuIds).orderByAsc(Menu::getSort);
                        for (Menu m : menuMapper.selectList(menuWrapper)) {
                            Map<String, Object> mi = new HashMap<>();
                            mi.put("id", m.getId());
                            mi.put("name", m.getName());
                            mi.put("path", m.getPath());
                            mi.put("code", m.getCode());
                            menus.add(mi);
                        }
                    }
                }
            } catch (Exception ignored) {}

            Map<String, Object> data = new HashMap<>();
            data.put("user", userInfo);
            data.put("menus", menus);

            result.put("code", 200);
            result.put("msg", "登录成功");
            result.put("data", data);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "登录失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    // ==================== 退出登录 ====================

    /**
     * 退出登录（PC端）
     */
    @PostMapping("/logout")
    public Result logout() {
        return Result.suc();
    }

    // ==================== PC端用户管理接口 ====================

    /**
     * 根据学号查询用户是否存在（PC端新增用户时校验重复）
     */
    @GetMapping("/findByNo")
    public Result findByNo(@RequestParam String no) {
        var wrapper = Wrappers.<User>lambdaQuery().eq(User::getNo, no);
        User user = userMapper.selectOne(wrapper);
        if (user != null) {
            return Result.suc(user); // code=200 表示已存在
        }
        return Result.fail("用户不存在"); // code=400 表示不存在
    }

    /**
     * 删除用户（PC端）
     */
    @GetMapping("/del")
    public Result del(@RequestParam Long id) {
        int rows = userMapper.deleteById(id);
        return rows > 0 ? Result.suc() : Result.fail("删除失败");
    }

    /**
     * 新增用户（PC端）
     */
    @PostMapping("/save")
    public Result save(@RequestBody User user) {
        // 设置默认值
        if (user.getIsValid() == null) user.setIsValid("Y");
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("123456"); // 默认密码
        }
        boolean ok = userMapper.insert(user) > 0;
        return ok ? Result.suc() : Result.fail("新增失败");
    }

    /**
     * 更新用户（PC端）
     */
    @PostMapping("/update")
    public Result update(@RequestBody User user) {
        boolean ok = userMapper.updateById(user) > 0;
        return ok ? Result.suc() : Result.fail("更新失败");
    }

    /**
     * 分页查询用户列表（PC端）
     */
    @PostMapping("/listPageC1")
    public Result listPageC1(@RequestBody QueryPageParam query) {
        try {
            HashMap param = query.getParam();
            String name = param != null ? (String) param.get("name") : null;
            String sex = param != null ? (String) param.get("sex") : null;
            String isValid = param != null ? (String) param.get("isValid") : null;
            Object roleIdObj = param != null ? param.get("roleId") : null;

            Page<User> page = new Page<>();
            page.setCurrent(query.getPageNum());
            page.setSize(query.getPageSize());

            var wrapper = Wrappers.<User>lambdaQuery();
            if (name != null && !name.isEmpty() && !"null".equals(name)) wrapper.like(User::getName, name);
            if (sex != null && !sex.isEmpty() && !"null".equals(sex)) wrapper.eq(User::getSex, sex);
            if (isValid != null && !isValid.isEmpty() && !"null".equals(isValid)) wrapper.eq(User::getIsValid, isValid);
            if (roleIdObj != null && !roleIdObj.toString().isEmpty() && !"null".equals(roleIdObj.toString())) {
                wrapper.eq(User::getRoleId, Integer.valueOf(roleIdObj.toString()));
            }

            IPage<User> result = userMapper.selectPage(page, wrapper);

            return Result.suc(result.getRecords(), result.getTotal());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ==================== 小程序接口 ====================

    /**
     * 获取用户列表（小程序用）
     */
    @GetMapping("/list")
    public List<User> list(@RequestParam(defaultValue = "3") Integer roleId) {
        var wrapper = Wrappers.<User>lambdaQuery()
                .eq(User::getRoleId, roleId)
                .eq(User::getIsValid, "Y")
                .orderByAsc(User::getId);
        return userMapper.selectList(wrapper);
    }

    /**
     * 搜索用户（小程序用，支持学号/姓名模糊搜索）
     */
    @GetMapping("/search")
    public Map<String, Object> search(
            @RequestParam(required = false) String no,
            @RequestParam(required = false) Integer roleId) {

        Map<String, Object> result = new HashMap<>();
        try {
            var wrapper = Wrappers.<User>lambdaQuery();

            if (no != null && !no.isEmpty()) {
                wrapper.and(w -> w.like(User::getNo, no).or().like(User::getName, no));
            }
            if (roleId != null) {
                wrapper.eq(User::getRoleId, roleId);
            }

            List<User> users = userMapper.selectList(wrapper);

            List<Map<String, Object>> list = users.stream().map(user -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", user.getId());
                item.put("name", user.getName());
                item.put("no", user.getNo());
                item.put("roleId", user.getRoleId());
                return item;
            }).collect(Collectors.toList());

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", Map.of("list", list, "total", list.size()));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "搜索失败: " + e.getMessage());
        }
        return result;
    }
}
