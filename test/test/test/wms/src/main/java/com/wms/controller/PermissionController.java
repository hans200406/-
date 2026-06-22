package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.Result;
import com.wms.entity.Permission;
import com.wms.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @GetMapping("/list")
    public Result list() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Permission::getSort);
        List<Permission> list = permissionService.list(wrapper);
        return Result.suc(list);
    }

    @GetMapping("/tree")
    public Result tree() {
        List<Permission> tree = permissionService.listTree();
        return Result.suc(tree);
    }

    @PostMapping("/save")
    public Result save(@RequestBody Permission permission) {
        return permissionService.save(permission) ? Result.suc() : Result.fail();
    }

    @PostMapping("/update")
    public Result update(@RequestBody Permission permission) {
        return permissionService.updateById(permission) ? Result.suc() : Result.fail();
    }

    @GetMapping("/del")
    public Result del(@RequestParam Integer id) {
        return permissionService.removeById(id) ? Result.suc() : Result.fail();
    }
}
