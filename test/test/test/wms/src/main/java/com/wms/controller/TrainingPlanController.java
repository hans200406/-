package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Course;
import com.wms.entity.TrainingPlan;
import com.wms.service.CourseService;
import com.wms.service.TrainingPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/trainingPlan")
public class TrainingPlanController {

    private static final Logger logger = LoggerFactory.getLogger(TrainingPlanController.class);

    @Autowired
    private TrainingPlanService trainingPlanService;
    
    @Autowired
    private CourseService courseService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) Integer courseId,
                                   @RequestParam(required = false) String organizationType) {
        logger.info("获取实训教学计划列表请求开始");
        try {
            Page<TrainingPlan> page = new Page<>(pageNum, pageSize);
            QueryWrapper<TrainingPlan> queryWrapper = new QueryWrapper<>();
            
            if (courseId != null) {
                queryWrapper.eq("course_id", courseId);
            }
            if (organizationType != null && !organizationType.isEmpty()) {
                queryWrapper.eq("organization_type", organizationType);
            }
            
            queryWrapper.orderByDesc("id");
            IPage<TrainingPlan> result = trainingPlanService.page(page, queryWrapper);
            
            List<TrainingPlan> records = result.getRecords();
            for (TrainingPlan plan : records) {
                fillRelatedData(plan);
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取实训教学计划列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody TrainingPlan plan) {
        logger.info("新增实训教学计划请求开始");
        try {
            trainingPlanService.save(plan);
            logger.info("新增实训教学计划成功，ID: {}", plan.getId());
            return Map.of("code", 200, "msg", "新增成功", "data", plan);
        } catch (Exception e) {
            logger.error("新增实训教学计划失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody TrainingPlan plan) {
        logger.info("更新实训教学计划请求开始，ID: {}", plan.getId());
        try {
            trainingPlanService.updateById(plan);
            logger.info("更新实训教学计划成功，ID: {}", plan.getId());
            return Map.of("code", 200, "msg", "更新成功", "data", plan);
        } catch (Exception e) {
            logger.error("更新实训教学计划失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除实训教学计划请求开始，ID: {}", id);
        try {
            trainingPlanService.removeById(id);
            logger.info("删除实训教学计划成功，ID: {}", id);
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除实训教学计划失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> get(@PathVariable Integer id) {
        logger.info("获取实训教学计划详情请求开始，ID: {}", id);
        try {
            TrainingPlan plan = trainingPlanService.getById(id);
            if (plan != null) {
                fillRelatedData(plan);
                logger.info("获取实训教学计划详情成功，ID: {}", id);
                return Map.of("code", 200, "data", plan);
            } else {
                logger.warn("实训教学计划不存在，ID: {}", id);
                return Map.of("code", 404, "msg", "实训教学计划不存在");
            }
        } catch (Exception e) {
            logger.error("获取实训教学计划详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    private void fillRelatedData(TrainingPlan plan) {
        if (plan.getCourseId() != null) {
            Course course = courseService.getById(plan.getCourseId());
            if (course != null) {
                plan.setCourseCode(course.getCourseCode());
                plan.setCourseName(course.getCourseName());
            }
        }
    }
}
