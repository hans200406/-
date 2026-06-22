package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Course;
import com.wms.entity.ExperimentProject;
import com.wms.service.CourseService;
import com.wms.service.ExperimentProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/experimentProject")
public class ExperimentProjectController {

    private static final Logger logger = LoggerFactory.getLogger(ExperimentProjectController.class);

    @Autowired
    private ExperimentProjectService experimentProjectService;
    
    @Autowired
    private CourseService courseService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String projectName,
                                   @RequestParam(required = false) Integer courseId,
                                   @RequestParam(required = false) String experimentCategory,
                                   @RequestParam(required = false) String experimentRequirement) {
        logger.info("获取实验项目库列表请求开始");
        try {
            Page<ExperimentProject> page = new Page<>(pageNum, pageSize);
            QueryWrapper<ExperimentProject> queryWrapper = new QueryWrapper<>();
            
            if (courseId != null) {
                queryWrapper.eq("course_id", courseId);
            }
            if (experimentCategory != null && !experimentCategory.isEmpty()) {
                queryWrapper.eq("experiment_category", experimentCategory);
            }
            if (experimentRequirement != null && !experimentRequirement.isEmpty()) {
                queryWrapper.eq("experiment_requirement", experimentRequirement);
            }
            if (projectName != null && !projectName.isEmpty()) {
                queryWrapper.like("project_name", projectName);
            }
            
            queryWrapper.orderByDesc("id");
            IPage<ExperimentProject> result = experimentProjectService.page(page, queryWrapper);
            
            // 填充关联数据
            List<ExperimentProject> records = result.getRecords();
            for (ExperimentProject project : records) {
                fillRelatedData(project);
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取实验项目库列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ExperimentProject project) {
        logger.info("新增实验项目请求开始");
        try {
            experimentProjectService.save(project);
            logger.info("新增实验项目成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增实验项目失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody ExperimentProject project) {
        logger.info("更新实验项目请求开始");
        try {
            boolean success = experimentProjectService.updateById(project);
            if (success) {
                logger.info("更新实验项目成功");
                return Map.of("code", 200, "msg", "更新成功");
            } else {
                return Map.of("code", 400, "msg", "更新失败：记录不存在");
            }
        } catch (Exception e) {
            logger.error("更新实验项目失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除实验项目请求开始，id: {}", id);
        try {
            experimentProjectService.removeById(id);
            logger.info("删除实验项目成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除实验项目失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        logger.info("获取实验项目详情请求开始，id: {}", id);
        try {
            ExperimentProject project = experimentProjectService.getById(id);
            if (project != null) {
                fillRelatedData(project);
                return Map.of("code", 200, "data", project);
            } else {
                return Map.of("code", 404, "msg", "记录不存在");
            }
        } catch (Exception e) {
            logger.error("获取实验项目详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    private void fillRelatedData(ExperimentProject project) {
        if (project.getCourseId() != null) {
            Course course = courseService.getById(project.getCourseId());
            if (course != null) {
                project.setCourseCode(course.getCourseCode());
                project.setCourseName(course.getCourseName());
            }
        }
    }
}
