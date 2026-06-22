package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.*;
import com.wms.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/experimentCourseQuality")
public class ExperimentCourseQualityController {

    private static final Logger logger = LoggerFactory.getLogger(ExperimentCourseQualityController.class);

    @Autowired
    private ExperimentCourseQualityService experimentCourseQualityService;
    
    @Autowired
    private ExperimentTaskService experimentTaskService;
    
    @Autowired
    private OrganizationService organizationService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ClassService classService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) Integer taskId,
                                   @RequestParam(required = false) Integer courseId,
                                   @RequestParam(required = false) Integer organizationId) {
        logger.info("获取实验课程教学质量列表请求开始");
        try {
            Page<ExperimentCourseQuality> page = new Page<>(pageNum, pageSize);
            QueryWrapper<ExperimentCourseQuality> queryWrapper = new QueryWrapper<>();
            
            if (taskId != null) {
                queryWrapper.eq("task_id", taskId);
            }
            if (courseId != null) {
                queryWrapper.eq("course_id", courseId);
            }
            if (organizationId != null) {
                queryWrapper.eq("organization_id", organizationId);
            }
            
            queryWrapper.orderByDesc("id");
            IPage<ExperimentCourseQuality> result = experimentCourseQualityService.page(page, queryWrapper);
            
            List<ExperimentCourseQuality> records = result.getRecords();
            for (ExperimentCourseQuality quality : records) {
                fillRelatedData(quality);
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取实验课程教学质量列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ExperimentCourseQuality quality) {
        logger.info("新增实验课程教学质量请求开始");
        try {
            experimentCourseQualityService.save(quality);
            logger.info("新增实验课程教学质量成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增实验课程教学质量失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody ExperimentCourseQuality quality) {
        logger.info("更新实验课程教学质量请求开始");
        try {
            boolean success = experimentCourseQualityService.updateById(quality);
            if (success) {
                logger.info("更新实验课程教学质量成功");
                return Map.of("code", 200, "msg", "更新成功");
            } else {
                return Map.of("code", 400, "msg", "更新失败：记录不存在");
            }
        } catch (Exception e) {
            logger.error("更新实验课程教学质量失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除实验课程教学质量请求开始，id: {}", id);
        try {
            experimentCourseQualityService.removeById(id);
            logger.info("删除实验课程教学质量成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除实验课程教学质量失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        logger.info("获取实验课程教学质量详情请求开始，id: {}", id);
        try {
            ExperimentCourseQuality quality = experimentCourseQualityService.getById(id);
            if (quality != null) {
                fillRelatedData(quality);
                return Map.of("code", 200, "data", quality);
            } else {
                return Map.of("code", 404, "msg", "记录不存在");
            }
        } catch (Exception e) {
            logger.error("获取实验课程教学质量详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    private void fillRelatedData(ExperimentCourseQuality quality) {
        if (quality.getTaskId() != null) {
            ExperimentTask task = experimentTaskService.getById(quality.getTaskId());
            if (task != null) {
                quality.setTaskName("任务ID: " + task.getId());
            }
        }
        if (quality.getOrganizationId() != null) {
            Organization organization = organizationService.getById(quality.getOrganizationId());
            if (organization != null) {
                quality.setOrganizationName(organization.getName());
            }
        }
        if (quality.getCourseId() != null) {
            Course course = courseService.getById(quality.getCourseId());
            if (course != null) {
                quality.setCourseName(course.getCourseName());
            }
        }
        if (quality.getTeacherId() != null) {
            User teacher = userService.getById(quality.getTeacherId());
            if (teacher != null) {
                quality.setTeacherName(teacher.getName());
            }
        }
        if (quality.getTechnicianId() != null) {
            User technician = userService.getById(quality.getTechnicianId());
            if (technician != null) {
                quality.setTechnicianName(technician.getName());
            }
        }
        if (quality.getClassId() != null) {
            com.wms.entity.Class classEntity = classService.getById(quality.getClassId());
            if (classEntity != null) {
                quality.setClassName(classEntity.getName());
            }
        }
    }
}