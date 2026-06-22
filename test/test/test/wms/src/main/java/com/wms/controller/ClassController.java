package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Class;
import com.wms.service.ClassService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/class")
public class ClassController {

    @Autowired
    private ClassService classService;

    // 获取班级列表
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum, 
                                   @RequestParam(defaultValue = "10") Integer pageSize, 
                                   @RequestParam(required = false) String code, 
                                   @RequestParam(required = false) String name, 
                                   @RequestParam(required = false) String organization, 
                                   @RequestParam(required = false) String department, 
                                   @RequestParam(required = false) String major, 
                                   @RequestParam(required = false) Integer status) {
        Page<Class> page = new Page<>(pageNum, pageSize);
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Class> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (code != null && !code.isEmpty()) {
            queryWrapper.like("code", code);
        }
        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }
        if (organization != null && !organization.isEmpty()) {
            queryWrapper.like("organization", organization);
        }
        if (department != null && !department.isEmpty()) {
            queryWrapper.like("department", department);
        }
        if (major != null && !major.isEmpty()) {
            queryWrapper.like("major", major);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        IPage<Class> result = classService.page(page, queryWrapper);
        return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
    }

    // 新增班级
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Class clazz) {
        classService.save(clazz);
        return Map.of("code", 200, "msg", "新增成功");
    }

    // 编辑班级
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Class clazz) {
        classService.updateById(clazz);
        return Map.of("code", 200, "msg", "编辑成功");
    }

    // 删除班级
    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        classService.removeById(id);
        return Map.of("code", 200, "msg", "删除成功");
    }

    // 禁用/启用班级
    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id) {
        Class clazz = classService.getById(id);
        clazz.setStatus(clazz.getStatus() == 1 ? 0 : 1);
        classService.updateById(clazz);
        return Map.of("code", 200, "msg", "操作成功");
    }
}