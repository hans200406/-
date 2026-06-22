package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Room;
import com.wms.entity.Building;
import com.wms.service.RoomService;
import com.wms.service.BuildingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/room")
public class RoomController {

    private static final Logger logger = LoggerFactory.getLogger(RoomController.class);

    @Autowired
    private RoomService roomService;
    
    @Autowired
    private BuildingService buildingService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String roomName,
                                   @RequestParam(required = false) Integer buildingId,
                                   @RequestParam(required = false) Integer floor,
                                   @RequestParam(required = false) Integer available,
                                   @RequestParam(required = false) Integer status) {
        logger.info("获取房间列表请求开始，pageNum: {}, pageSize: {}, roomName: {}, buildingId: {}, floor: {}, available: {}, status: {}", pageNum, pageSize, roomName, buildingId, floor, available, status);
        try {
            Page<Room> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
            if (roomName != null && !roomName.isEmpty()) {
                queryWrapper.like("room_name", roomName);
            }
            if (buildingId != null) {
                queryWrapper.eq("building_id", buildingId);
            }
            if (floor != null) {
                queryWrapper.eq("floor", floor);
            }
            if (available != null) {
                queryWrapper.eq("available", available);
            }
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("id");
            logger.info("构建查询条件完成");
            IPage<Room> result = roomService.page(page, queryWrapper);
            
            // 填充楼宇名称
            List<Room> records = result.getRecords();
            for (Room room : records) {
                Building building = buildingService.getById(room.getBuildingId());
                if (building != null) {
                    room.setBuildingName(building.getBuildingName());
                }
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取房间列表失败", e);
            return Map.of("code", 500, "msg", "获取房间列表失败", "error", e.getMessage());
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

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Room room) {
        logger.info("新增房间请求开始，room: {}", room);
        try {
            roomService.save(room);
            logger.info("新增房间成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增房间失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Room room) {
        logger.info("更新房间请求开始，room: {}", room);
        try {
            roomService.updateById(room);
            logger.info("更新房间成功");
            return Map.of("code", 200, "msg", "更新成功");
        } catch (Exception e) {
            logger.error("更新房间失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除房间请求开始，id: {}", id);
        try {
            roomService.removeById(id);
            logger.info("删除房间成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除房间失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @PostMapping("/status/{id}")
    public Map<String, Object> status(@PathVariable Integer id) {
        logger.info("修改房间状态请求开始，id: {}", id);
        try {
            Room room = roomService.getById(id);
            room.setStatus(room.getStatus() == 1 ? 0 : 1);
            roomService.updateById(room);
            logger.info("修改房间状态成功");
            return Map.of("code", 200, "msg", "操作成功");
        } catch (Exception e) {
            logger.error("修改房间状态失败", e);
            return Map.of("code", 500, "msg", "操作失败", "error", e.getMessage());
        }
    }

    @PostMapping("/available/{id}")
    public Map<String, Object> available(@PathVariable Integer id, @RequestBody(required = false) Room room) {
        logger.info("修改房间可用状态请求开始，id: {}", id);
        try {
            Room existingRoom = roomService.getById(id);
            if (room != null && room.getAvailable() != null) {
                existingRoom.setAvailable(room.getAvailable());
            } else {
                // 循环切换状态：可用(1) -> 使用中(2) -> 不可用(0) -> 可用(1)
                Integer current = existingRoom.getAvailable();
                if (current == 1) {
                    existingRoom.setAvailable(2);
                } else if (current == 2) {
                    existingRoom.setAvailable(0);
                } else {
                    existingRoom.setAvailable(1);
                }
            }
            roomService.updateById(existingRoom);
            logger.info("修改房间可用状态成功");
            return Map.of("code", 200, "msg", "操作成功");
        } catch (Exception e) {
            logger.error("修改房间可用状态失败", e);
            return Map.of("code", 500, "msg", "操作失败", "error", e.getMessage());
        }
    }
}
