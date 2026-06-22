package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Major;
import com.wms.service.MajorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/major")
public class MajorController {

    @Autowired
    private MajorService majorService;

    // 获取专业列表
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum, 
                                   @RequestParam(defaultValue = "10") Integer pageSize, 
                                   @RequestParam(required = false) String code, 
                                   @RequestParam(required = false) String name, 
                                   @RequestParam(required = false) String department, 
                                   @RequestParam(required = false) Integer status) {
        Page<Major> page = new Page<>(pageNum, pageSize);
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Major> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (code != null && !code.isEmpty()) {
            queryWrapper.like("code", code);
        }
        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }
        if (department != null && !department.isEmpty()) {
            queryWrapper.like("department", department);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        IPage<Major> result = majorService.page(page, queryWrapper);
        return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
    }

    // 新增专业
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Major major) {
        majorService.save(major);
        return Map.of("code", 200, "msg", "新增成功");
    }

    // 编辑专业
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Major major) {
        majorService.updateById(major);
        return Map.of("code", 200, "msg", "编辑成功");
    }

    // 删除专业
    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        majorService.removeById(id);
        return Map.of("code", 200, "msg", "删除成功");
    }

    // 禁用/启用专业
    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id) {
        Major major = majorService.getById(id);
        major.setStatus(major.getStatus() == 1 ? 0 : 1);
        majorService.updateById(major);
        return Map.of("code", 200, "msg", "操作成功");
    }
}