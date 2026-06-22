package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.FloorPlan;
import com.wms.entity.Building;
import com.wms.service.FloorPlanService;
import com.wms.service.BuildingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/floorplan")
public class FloorPlanController {

    private static final Logger logger = LoggerFactory.getLogger(FloorPlanController.class);

    @Autowired
    private FloorPlanService floorPlanService;

    @Autowired
    private BuildingService buildingService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) Integer buildingId,
                                   @RequestParam(required = false) Integer floor,
                                   @RequestParam(required = false) String status) {
        logger.info("获取楼层平面图列表请求开始，pageNum: {}, pageSize: {}, buildingId: {}, floor: {}, status: {}", pageNum, pageSize, buildingId, floor, status);
        try {
            Page<FloorPlan> page = new Page<>(pageNum, pageSize);
            QueryWrapper<FloorPlan> queryWrapper = new QueryWrapper<>();
            if (buildingId != null) {
                queryWrapper.eq("building_id", buildingId);
            }
            if (floor != null) {
                queryWrapper.eq("floor", floor);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("id");
            logger.info("构建查询条件完成");
            IPage<FloorPlan> result = floorPlanService.page(page, queryWrapper);

            // 填充楼宇名称
            List<FloorPlan> records = result.getRecords();
            for (FloorPlan floorPlan : records) {
                Building building = buildingService.getById(floorPlan.getBuildingId());
                if (building != null) {
                    floorPlan.setBuildingName(building.getBuildingName());
                }
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取楼层平面图列表失败", e);
            return Map.of("code", 500, "msg", "获取楼层平面图列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/buildingList")
    public Map<String, Object> buildingList() {
        logger.info("获取楼宇列表请求开始");
        try {
            List<Building> buildingList = buildingService.list(new QueryWrapper<Building>().eq("status", 1));
            logger.info("获取楼宇列表成功，数量：{}", buildingList.size());
            return Map.of("code", 200, "data", buildingList);
        } catch (Exception e) {
            logger.error("获取楼宇列表失败", e);
            return Map.of("code", 500, "msg", "获取楼宇列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/floorList")
    public Map<String, Object> floorList(@RequestParam(required = false) Integer buildingId) {
        logger.info("获取楼层列表请求开始，buildingId: {}", buildingId);
        try {
            QueryWrapper<FloorPlan> queryWrapper = new QueryWrapper<>();
            if (buildingId != null) {
                queryWrapper.eq("building_id", buildingId);
            }
            queryWrapper.select("floor").groupBy("floor").orderByAsc("floor");
            List<Map<String, Object>> floorMaps = floorPlanService.listMaps(queryWrapper);

            List<Map<String, Object>> result = new ArrayList<>();
            for (Map<String, Object> floorMap : floorMaps) {
                Integer floor = (Integer) floorMap.get("floor");
                QueryWrapper<FloorPlan> countWrapper = new QueryWrapper<>();
                countWrapper.eq("building_id", buildingId);
                countWrapper.eq("floor", floor);
                List<FloorPlan> rooms = floorPlanService.list(countWrapper);

                int roomCount = rooms.size();
                int idleCount = 0;
                int inUseCount = 0;
                int fullCount = 0;

                for (FloorPlan room : rooms) {
                    if ("空闲".equals(room.getStatus())) {
                        idleCount++;
                    } else if ("使用中".equals(room.getStatus())) {
                        inUseCount++;
                    } else if ("已满".equals(room.getStatus())) {
                        fullCount++;
                    }
                }

                Map<String, Object> item = new HashMap<>();
                item.put("floor", floor);
                item.put("roomCount", roomCount);
                item.put("idleCount", idleCount);
                item.put("inUseCount", inUseCount);
                item.put("fullCount", fullCount);
                result.add(item);
            }

            logger.info("获取楼层列表成功，数量：{}", result.size());
            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取楼层列表失败", e);
            return Map.of("code", 500, "msg", "获取楼层列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/listByFloor")
    public Map<String, Object> listByFloor(@RequestParam Integer buildingId, @RequestParam Integer floor) {
        logger.info("获取楼层房间列表请求开始，buildingId: {}, floor: {}", buildingId, floor);
        try {
            QueryWrapper<FloorPlan> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("building_id", buildingId);
            queryWrapper.eq("floor", floor);
            queryWrapper.orderByAsc("id");
            List<FloorPlan> list = floorPlanService.list(queryWrapper);

            // 填充楼宇名称
            Building building = buildingService.getById(buildingId);
            for (FloorPlan floorPlan : list) {
                if (building != null) {
                    floorPlan.setBuildingName(building.getBuildingName());
                }
            }

            logger.info("获取楼层房间列表成功，数量：{}", list.size());
            return Map.of("code", 200, "data", list);
        } catch (Exception e) {
            logger.error("获取楼层房间列表失败", e);
            return Map.of("code", 500, "msg", "获取楼层房间列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/addFloor")
    public Map<String, Object> addFloor(@RequestBody Map<String, Object> params) {
        logger.info("新增楼层请求开始，params: {}", params);
        try {
            Integer buildingId = (Integer) params.get("buildingId");
            Integer floor = (Integer) params.get("floor");
            String floorArea = (String) params.get("floorArea");

            // 创建楼层下的第一个房间作为占位
            FloorPlan floorPlan = new FloorPlan();
            floorPlan.setBuildingId(buildingId);
            floorPlan.setFloor(floor);
            floorPlan.setRoomCode(floor + "楼公共区域");
            floorPlan.setType("公共区域");
            floorPlan.setSeatCount(0);
            floorPlan.setStatus("空闲");
            floorPlan.setFloorArea(floorArea);

            // 设置默认布局
            Map<String, Object> layout = new HashMap<>();
            layout.put("x", 50);
            layout.put("y", 50);
            layout.put("width", 700);
            layout.put("height", 500);
            floorPlan.setLayout(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(layout));

            floorPlanService.save(floorPlan);
            logger.info("新增楼层成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增楼层失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody FloorPlan floorPlan) {
        logger.info("新增楼层平面图请求开始，floorPlan: {}", floorPlan);
        try {
            floorPlanService.save(floorPlan);
            logger.info("新增楼层平面图成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增楼层平面图失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody FloorPlan floorPlan) {
        logger.info("更新楼层平面图请求开始，floorPlan: {}", floorPlan);
        try {
            floorPlanService.updateById(floorPlan);
            logger.info("更新楼层平面图成功");
            return Map.of("code", 200, "msg", "更新成功");
        } catch (Exception e) {
            logger.error("更新楼层平面图失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/updateLayout")
    public Map<String, Object> updateLayout(@RequestBody Map<String, Object> params) {
        logger.info("更新房间布局请求开始，params: {}", params);
        try {
            Integer id = (Integer) params.get("id");
            String layout = (String) params.get("layout");

            FloorPlan floorPlan = floorPlanService.getById(id);
            if (floorPlan == null) {
                return Map.of("code", 500, "msg", "房间不存在");
            }

            floorPlan.setLayout(layout);
            floorPlanService.updateById(floorPlan);
            logger.info("更新房间布局成功");
            return Map.of("code", 200, "msg", "更新成功");
        } catch (Exception e) {
            logger.error("更新房间布局失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除楼层平面图请求开始，id: {}", id);
        try {
            floorPlanService.removeById(id);
            logger.info("删除楼层平面图成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除楼层平面图失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id, @RequestBody Map<String, String> statusMap) {
        logger.info("修改楼层平面图状态请求开始，id: {}, status: {}", id, statusMap.get("status"));
        try {
            FloorPlan floorPlan = floorPlanService.getById(id);
            floorPlan.setStatus(statusMap.get("status"));
            floorPlanService.updateById(floorPlan);
            logger.info("修改楼层平面图状态成功");
            return Map.of("code", 200, "msg", "操作成功");
        } catch (Exception e) {
            logger.error("修改楼层平面图状态失败", e);
            return Map.of("code", 500, "msg", "操作失败", "error", e.getMessage());
        }
    }
}