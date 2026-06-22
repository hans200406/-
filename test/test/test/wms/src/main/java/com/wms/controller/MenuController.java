package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.Result;
import com.wms.entity.Menu;
import com.wms.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @GetMapping("/list")
    public List<Menu> list(){
        LambdaQueryWrapper<Menu> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.orderByAsc(Menu::getSort);
        return menuService.list(lambdaQueryWrapper);
    }

    @PostMapping("/save")
    public Result save(@RequestBody Menu menu){
        return menuService.save(menu)?Result.suc():Result.fail();
    }

    @PostMapping("/update")
    public Result update(@RequestBody Menu menu){
        return menuService.updateById(menu)?Result.suc():Result.fail();
    }

    @GetMapping("/del")
    public Result del(@RequestParam String id){
        return menuService.removeById(id)?Result.suc():Result.fail();
    }
    
    /**
     * 获取菜单树结构，供角色分配菜单时使用
     */
    @GetMapping("/tree")
    public Result tree() {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getStatus, "Y")
               .eq(Menu::getIsShow, "Y")
               .orderByAsc(Menu::getSort);
        List<Menu> allMenus = menuService.list(wrapper);
        
        // 构建菜单树：按 path 前缀分组
        Map<String, List<Menu>> grouped = new HashMap<>();
        List<Menu> topLevel = new ArrayList<>();
        
        for (Menu menu : allMenus) {
            String path = menu.getPath();
            if (path == null) continue;
            
            // 判断是否为顶级菜单（path 中只有一个 /）
            int firstSlash = path.indexOf('/');
            int lastSlash = path.lastIndexOf('/');
            if (firstSlash == lastSlash) {
                // 只有一个 /，如 /IndexPage, /One, /Two 等 → 顶级菜单
                topLevel.add(menu);
            } else {
                // 有子路径，如 /IndexPage/user → 子菜单
                String parentPath = path.substring(0, lastSlash);
                grouped.computeIfAbsent(parentPath, k -> new ArrayList<>()).add(menu);
            }
        }
        
        // 构建树形结构
        List<Map<String, Object>> tree = new ArrayList<>();
        for (Menu parent : topLevel) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", parent.getId());
            node.put("label", parent.getName());
            node.put("code", parent.getCode());
            node.put("path", parent.getPath());
            
            List<Menu> children = grouped.get(parent.getPath());
            if (children != null && !children.isEmpty()) {
                List<Map<String, Object>> childNodes = new ArrayList<>();
                for (Menu child : children) {
                    Map<String, Object> childNode = new HashMap<>();
                    childNode.put("id", child.getId());
                    childNode.put("label", child.getName());
                    childNode.put("code", child.getCode());
                    childNode.put("path", child.getPath());
                    childNodes.add(childNode);
                }
                node.put("children", childNodes);
            }
            tree.add(node);
        }
        
        return Result.suc(tree);
    }
}
