package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Campus;
import com.wms.service.CampusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/campus")
public class CampusController {

    private static final Logger logger = LoggerFactory.getLogger(CampusController.class);

    @Autowired
    private CampusService campusService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String campusName,
                                   @RequestParam(required = false) Integer status) {
        logger.info("获取校区列表请求开始，pageNum: {}, pageSize: {}, campusName: {}, status: {}", pageNum, pageSize, campusName, status);
        try {
            Page<Campus> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Campus> queryWrapper = new QueryWrapper<>();
            if (campusName != null && !campusName.isEmpty()) {
                queryWrapper.like("campus_name", campusName);
            }
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("id");
            logger.info("构建查询条件完成");
            IPage<Campus> result = campusService.page(page, queryWrapper);
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取校区列表失败", e);
            return Map.of("code", 500, "msg", "获取校区列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Campus campus) {
        logger.info("新增校区请求开始，campus: {}", campus);
        try {
            campusService.save(campus);
            logger.info("新增校区成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增校区失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Campus campus) {
        logger.info("更新校区请求开始，campus: {}", campus);
        try {
            campusService.updateById(campus);
            logger.info("更新校区成功");
            return Map.of("code", 200, "msg", "更新成功");
        } catch (Exception e) {
            logger.error("更新校区失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除校区请求开始，id: {}", id);
        try {
            campusService.removeById(id);
            logger.info("删除校区成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除校区失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id) {
        logger.info("修改校区状态请求开始，id: {}", id);
        try {
            Campus campus = campusService.getById(id);
            campus.setStatus(campus.getStatus() == 1 ? 0 : 1);
            campusService.updateById(campus);
            logger.info("修改校区状态成功");
            return Map.of("code", 200, "msg", "操作成功");
        } catch (Exception e) {
            logger.error("修改校区状态失败", e);
            return Map.of("code", 500, "msg", "操作失败", "error", e.getMessage());
        }
    }
}
