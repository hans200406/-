package com.wms.controller;

import com.wms.common.Result;
import com.wms.entity.Department;
import com.wms.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/list")
    public Result list(@RequestParam(value = "code", required = false) String code, 
                      @RequestParam(value = "name", required = false) String name, 
                      @RequestParam(value = "organization", required = false) String organization,
                      @RequestParam(value = "status", required = false) String status,
                      @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                      @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        List<Department> list = departmentService.list();
        // 简单的前端过滤，实际项目中应该在数据库层面进行查询
        if (code != null && !code.isEmpty()) {
            list = list.stream().filter(dept -> dept.getCode().contains(code)).collect(java.util.stream.Collectors.toList());
        }
        if (name != null && !name.isEmpty()) {
            list = list.stream().filter(dept -> dept.getName().contains(name)).collect(java.util.stream.Collectors.toList());
        }
        if (organization != null && !organization.isEmpty()) {
            list = list.stream().filter(dept -> dept.getOrganization().contains(organization)).collect(java.util.stream.Collectors.toList());
        }
        if (status != null && !status.isEmpty()) {
            // 处理状态查询，支持输入"正常"或"禁用"或"Y"或"N"
            if ("正常".equals(status)) {
                list = list.stream().filter(dept -> "Y".equals(dept.getStatus())).collect(java.util.stream.Collectors.toList());
            } else if ("禁用".equals(status)) {
                list = list.stream().filter(dept -> "N".equals(dept.getStatus())).collect(java.util.stream.Collectors.toList());
            } else if ("Y".equals(status) || "N".equals(status)) {
                list = list.stream().filter(dept -> status.equals(dept.getStatus())).collect(java.util.stream.Collectors.toList());
            }
        }
        
        // 简单的分页处理，实际项目中应该在数据库层面进行分页
        int total = list.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        if (start < total) {
            list = list.subList(start, end);
        } else {
            list = new java.util.ArrayList<>();
        }
        
        // 构建分页响应
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", list);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.suc(result);
    }

    @PostMapping("/save")
    public Result save(@RequestBody Department department) {
        return departmentService.save(department) ? Result.suc() : Result.fail();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Department department) {
        return departmentService.updateById(department) ? Result.suc() : Result.fail();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        return departmentService.removeById(id) ? Result.suc() : Result.fail();
    }
}