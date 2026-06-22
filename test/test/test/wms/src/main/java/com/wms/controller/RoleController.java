package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.QueryPageParam;
import com.wms.common.Result;
import com.wms.entity.Menu;
import com.wms.entity.Role;
import com.wms.entity.RoleMenu;
import com.wms.service.MenuService;
import com.wms.service.RoleMenuService;
import com.wms.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;
    
    @Autowired
    private RoleMenuService roleMenuService;
    
    @Autowired
    private MenuService menuService;

    @GetMapping("/list")
    public List<Role> list(){
        return roleService.list();
    }

    @PostMapping("/save")
    public Result save(@RequestBody Role role){
        return roleService.save(role)?Result.suc():Result.fail();
    }

    @PostMapping("/update")
    public Result update(@RequestBody Role role){
        return roleService.updateById(role)?Result.suc():Result.fail();
    }

    @GetMapping("/del")
    public Result del(@RequestParam String id){
        return roleService.removeById(id)?Result.suc():Result.fail();
    }

    @PostMapping("/listPageC1")
    public Result listPageC1(@RequestBody QueryPageParam query){
        HashMap param = query.getParam();
        String name = (String)param.get("name");
        String code = (String)param.get("code");
        String status = (String)param.get("status");

        Page<Role> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        LambdaQueryWrapper<Role> lambdaQueryWrapper = new LambdaQueryWrapper();
        if(StringUtils.isNotBlank(name) && !"null".equals(name)){
            lambdaQueryWrapper.like(Role::getName, name);
        }
        if(StringUtils.isNotBlank(code) && !"null".equals(code)){
            lambdaQueryWrapper.like(Role::getCode, code);
        }
        if(StringUtils.isNotBlank(status)){
            lambdaQueryWrapper.eq(Role::getStatus, status);
        }

        IPage result = roleService.page(page, lambdaQueryWrapper);

        System.out.println("total===" + result.getTotal());

        return Result.suc(result.getRecords(), result.getTotal());
    }
    
    /**
     * 获取角色已分配的菜单ID列表
     */
    @GetMapping("/{roleId}/menus")
    public Result getRoleMenus(@PathVariable Integer roleId) {
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, roleId);
        List<RoleMenu> list = roleMenuService.list(wrapper);
        List<Integer> menuIds = list.stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
        return Result.suc(menuIds);
    }
    
    /**
     * 保存角色的菜单分配
     * 用户勾选什么就存什么：勾选父菜单（全选）则展开为所有子菜单，勾选子菜单则只存子菜单
     * 父菜单不存入数据库，在查询时动态补全作为侧边栏容器
     */
    @PostMapping("/{roleId}/menus")
    public Result saveRoleMenus(@PathVariable Integer roleId, @RequestBody List<Integer> menuIds) {
        // 删除角色现有的菜单分配
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, roleId);
        roleMenuService.remove(wrapper);
        
        if (menuIds != null && !menuIds.isEmpty()) {
            // 查询所有菜单，用于判断父子关系
            List<Menu> allMenus = menuService.list();
            Map<Integer, Menu> idMenuMap = new HashMap<>();
            for (Menu m : allMenus) {
                if (m.getId() != null) {
                    idMenuMap.put(m.getId(), m);
                }
            }
            
            java.util.Set<Integer> finalIds = new java.util.HashSet<>();
            
            for (Integer menuId : menuIds) {
                Menu menu = idMenuMap.get(menuId);
                if (menu == null || menu.getPath() == null) {
                    finalIds.add(menuId);
                    continue;
                }
                
                String path = menu.getPath();
                int firstSlash = path.indexOf('/');
                int lastSlash = path.lastIndexOf('/');
                
                if (firstSlash == lastSlash) {
                    // 勾选的是父菜单（如 /Two）→ 展开为其下所有子菜单
                    for (Menu child : allMenus) {
                        String childPath = child.getPath();
                        if (childPath != null && childPath.startsWith(path + "/")) {
                            finalIds.add(child.getId());
                        }
                    }
                    // 不存父菜单本身，只存叶子
                } else {
                    // 勾选的是子菜单 → 直接存
                    finalIds.add(menuId);
                }
            }
            
            List<RoleMenu> roleMenus = new ArrayList<>();
            for (Integer menuId : finalIds) {
                RoleMenu rm = new RoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenus.add(rm);
            }
            roleMenuService.saveBatch(roleMenus);
        }
        
        return Result.suc();
    }
}
