package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Building;
import com.wms.entity.ExperimentProject;
import com.wms.entity.ExperimentProjectOffering;
import com.wms.entity.ExperimentTask;
import com.wms.entity.Room;
import com.wms.service.BuildingService;
import com.wms.service.ExperimentProjectOfferingService;
import com.wms.service.ExperimentProjectService;
import com.wms.service.ExperimentTaskService;
import com.wms.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/experimentProjectOffering")
public class ExperimentProjectOfferingController {

    private static final Logger logger = LoggerFactory.getLogger(ExperimentProjectOfferingController.class);

    @Autowired
    private ExperimentProjectOfferingService experimentProjectOfferingService;
    
    @Autowired
    private ExperimentTaskService experimentTaskService;
    
    @Autowired
    private ExperimentProjectService experimentProjectService;
    
    @Autowired
    private BuildingService buildingService;
    
    @Autowired
    private RoomService roomService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) Integer taskId,
                                   @RequestParam(required = false) Integer projectId,
                                   @RequestParam(required = false) Integer isOffered) {
        logger.info("获取实验项目开出列表请求开始");
        try {
            Page<ExperimentProjectOffering> page = new Page<>(pageNum, pageSize);
            QueryWrapper<ExperimentProjectOffering> queryWrapper = new QueryWrapper<>();
            
            if (taskId != null) {
                queryWrapper.eq("task_id", taskId);
            }
            if (projectId != null) {
                queryWrapper.eq("project_id", projectId);
            }
            if (isOffered != null) {
                queryWrapper.eq("is_offered", isOffered);
            }
            
            queryWrapper.orderByDesc("id");
            IPage<ExperimentProjectOffering> result = experimentProjectOfferingService.page(page, queryWrapper);
            
            // 填充关联数据
            List<ExperimentProjectOffering> records = result.getRecords();
            for (ExperimentProjectOffering offering : records) {
                fillRelatedData(offering);
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取实验项目开出列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ExperimentProjectOffering offering) {
        logger.info("新增实验项目开出请求开始");
        try {
            experimentProjectOfferingService.save(offering);
            logger.info("新增实验项目开出成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增实验项目开出失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody ExperimentProjectOffering offering) {
        logger.info("更新实验项目开出请求开始");
        try {
            boolean success = experimentProjectOfferingService.updateById(offering);
            if (success) {
                logger.info("更新实验项目开出成功");
                return Map.of("code", 200, "msg", "更新成功");
            } else {
                return Map.of("code", 400, "msg", "更新失败：记录不存在");
            }
        } catch (Exception e) {
            logger.error("更新实验项目开出失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除实验项目开出请求开始，id: {}", id);
        try {
            experimentProjectOfferingService.removeById(id);
            logger.info("删除实验项目开出成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除实验项目开出失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        logger.info("获取实验项目开出详情请求开始，id: {}", id);
        try {
            ExperimentProjectOffering offering = experimentProjectOfferingService.getById(id);
            if (offering != null) {
                fillRelatedData(offering);
                return Map.of("code", 200, "data", offering);
            } else {
                return Map.of("code", 404, "msg", "记录不存在");
            }
        } catch (Exception e) {
            logger.error("获取实验项目开出详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    private void fillRelatedData(ExperimentProjectOffering offering) {
        // 填充任务信息
        if (offering.getTaskId() != null) {
            ExperimentTask task = experimentTaskService.getById(offering.getTaskId());
            if (task != null) {
                offering.setTaskName("任务ID: " + task.getId());
            }
        }
        // 填充项目信息
        if (offering.getProjectId() != null) {
            ExperimentProject project = experimentProjectService.getById(offering.getProjectId());
            if (project != null) {
                offering.setProjectName(project.getProjectName());
            }
        }
        // 填充楼房信息
        if (offering.getBuildingId() != null) {
            Building building = buildingService.getById(offering.getBuildingId());
            if (building != null) {
                offering.setBuildingName(building.getBuildingName());
            }
        }
        // 填充房间信息
        if (offering.getRoomId() != null) {
            Room room = roomService.getById(offering.getRoomId());
            if (room != null) {
                offering.setRoomNumber(room.getRoomNumber());
            }
        }
    }
}
