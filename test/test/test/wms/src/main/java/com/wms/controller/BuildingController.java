package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Building;
import com.wms.entity.Campus;
import com.wms.service.BuildingService;
import com.wms.service.CampusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/building")
public class BuildingController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingController.class);

    @Autowired
    private BuildingService buildingService;
    
    @Autowired
    private CampusService campusService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String buildingName,
                                   @RequestParam(required = false) Integer campusId,
                                   @RequestParam(required = false) Integer status) {
        logger.info("获取楼宇列表请求开始，pageNum: {}, pageSize: {}, buildingName: {}, campusId: {}, status: {}", pageNum, pageSize, buildingName, campusId, status);
        try {
            Page<Building> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Building> queryWrapper = new QueryWrapper<>();
            if (buildingName != null && !buildingName.isEmpty()) {
                queryWrapper.like("building_name", buildingName);
            }
            if (campusId != null) {
                queryWrapper.eq("campus_id", campusId);
            }
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("id");
            logger.info("构建查询条件完成");
            IPage<Building> result = buildingService.page(page, queryWrapper);
            
            // 填充校区名称
            List<Building> records = result.getRecords();
            for (Building building : records) {
                Campus campus = campusService.getById(building.getCampusId());
                if (campus != null) {
                    building.setCampusName(campus.getCampusName());
                }
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取楼宇列表失败", e);
            return Map.of("code", 500, "msg", "获取楼宇列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/campusList")
    public Map<String, Object> campusList() {
        logger.info("获取校区列表请求开始");
        try {
            List<Campus> campusList = campusService.list(new QueryWrapper<Campus>().eq("status", 1));
            logger.info("获取校区列表成功，数量：{}", campusList.size());
            return Map.of("code", 200, "data", campusList);
        } catch (Exception e) {
            logger.error("获取校区列表失败", e);
            return Map.of("code", 500, "msg", "获取校区列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Building building) {
        logger.info("新增楼宇请求开始，building: {}", building);
        try {
            buildingService.save(building);
            logger.info("新增楼宇成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增楼宇失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Building building) {
        logger.info("更新楼宇请求开始，building: {}", building);
        logger.info("totalArea类型: {}, 值: {}", building.getTotalArea() != null ? building.getTotalArea().getClass() : "null", building.getTotalArea());
        try {
            boolean success = buildingService.updateById(building);
            if (success) {
                logger.info("更新楼宇成功");
                return Map.of("code", 200, "msg", "更新成功");
            } else {
                logger.info("更新楼宇失败：记录不存在或无变化");
                return Map.of("code", 400, "msg", "更新失败：记录不存在或无变化");
            }
        } catch (Exception e) {
            logger.error("更新楼宇失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除楼宇请求开始，id: {}", id);
        try {
            buildingService.removeById(id);
            logger.info("删除楼宇成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除楼宇失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id) {
        logger.info("修改楼宇状态请求开始，id: {}", id);
        try {
            Building building = buildingService.getById(id);
            building.setStatus(building.getStatus() == 1 ? 0 : 1);
            buildingService.updateById(building);
            logger.info("修改楼宇状态成功");
            return Map.of("code", 200, "msg", "操作成功");
        } catch (Exception e) {
            logger.error("修改楼宇状态失败", e);
            return Map.of("code", 500, "msg", "操作失败", "error", e.getMessage());
        }
    }
}
