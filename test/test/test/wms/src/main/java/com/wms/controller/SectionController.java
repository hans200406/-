package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Section;
import com.wms.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@RestController
@RequestMapping("/section")
public class SectionController {

    private static final Logger logger = LoggerFactory.getLogger(SectionController.class);

    @Autowired
    private SectionService sectionService;

    // 获取节次列表
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum, 
                                   @RequestParam(defaultValue = "10") Integer pageSize, 
                                   @RequestParam(required = false) String name, 
                                   @RequestParam(required = false) Integer status) {
        logger.info("获取节次列表请求开始，pageNum: {}, pageSize: {}, name: {}, status: {}", pageNum, pageSize, name, status);
        try {
            Page<Section> page = new Page<>(pageNum, pageSize);
            // 构建查询条件
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Section> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            if (name != null && !name.isEmpty()) {
                queryWrapper.like("name", name);
            }
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByAsc("sort");
            logger.info("构建查询条件完成");
            IPage<Section> result = sectionService.page(page, queryWrapper);
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取节次列表失败", e);
            return Map.of("code", 500, "msg", "获取节次列表失败", "error", e.getMessage(), "stack", e.getStackTrace()[0].toString());
        }
    }

    // 新增节次
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Section section) {
        sectionService.save(section);
        return Map.of("code", 200, "msg", "新增成功");
    }

    // 编辑节次
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Section section) {
        sectionService.updateById(section);
        return Map.of("code", 200, "msg", "编辑成功");
    }

    // 删除节次
    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        sectionService.removeById(id);
        return Map.of("code", 200, "msg", "删除成功");
    }

    // 禁用/启用节次
    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id) {
        Section section = sectionService.getById(id);
        section.setStatus(section.getStatus() == 1 ? 0 : 1);
        sectionService.updateById(section);
        return Map.of("code", 200, "msg", "操作成功");
    }
}