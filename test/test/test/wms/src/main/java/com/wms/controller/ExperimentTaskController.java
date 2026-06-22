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
@RequestMapping("/experimentTask")
public class ExperimentTaskController {

    private static final Logger logger = LoggerFactory.getLogger(ExperimentTaskController.class);

    @Autowired
    private ExperimentTaskService experimentTaskService;
    
    @Autowired
    private SemesterService semesterService;
    
    @Autowired
    private MajorService majorService;
    
    @Autowired
    private ClassService classService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DepartmentService departmentService;
    
    @Autowired
    private OrganizationService organizationService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String courseName,
                                   @RequestParam(required = false) Integer semesterId,
                                   @RequestParam(required = false) Integer majorId,
                                   @RequestParam(required = false) Integer classId) {
        logger.info("获取实验教学任务列表请求开始");
        try {
            Page<ExperimentTask> page = new Page<>(pageNum, pageSize);
            QueryWrapper<ExperimentTask> queryWrapper = new QueryWrapper<>();
            
            if (semesterId != null) {
                queryWrapper.eq("semester_id", semesterId);
            }
            if (majorId != null) {
                queryWrapper.eq("major_id", majorId);
            }
            if (classId != null) {
                queryWrapper.eq("class_id", classId);
            }
            
            queryWrapper.orderByDesc("id");
            IPage<ExperimentTask> result = experimentTaskService.page(page, queryWrapper);
            
            // 填充关联数据
            List<ExperimentTask> records = result.getRecords();
            for (ExperimentTask task : records) {
                fillRelatedData(task);
            }
            
            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取实验教学任务列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ExperimentTask task) {
        logger.info("新增实验教学任务请求开始");
        try {
            experimentTaskService.save(task);
            logger.info("新增实验教学任务成功");
            return Map.of("code", 200, "msg", "新增成功");
        } catch (Exception e) {
            logger.error("新增实验教学任务失败", e);
            return Map.of("code", 500, "msg", "新增失败", "error", e.getMessage());
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody ExperimentTask task) {
        logger.info("更新实验教学任务请求开始");
        try {
            boolean success = experimentTaskService.updateById(task);
            if (success) {
                logger.info("更新实验教学任务成功");
                return Map.of("code", 200, "msg", "更新成功");
            } else {
                return Map.of("code", 400, "msg", "更新失败：记录不存在");
            }
        } catch (Exception e) {
            logger.error("更新实验教学任务失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        logger.info("删除实验教学任务请求开始，id: {}", id);
        try {
            experimentTaskService.removeById(id);
            logger.info("删除实验教学任务成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除实验教学任务失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        logger.info("获取实验教学任务详情请求开始，id: {}", id);
        try {
            ExperimentTask task = experimentTaskService.getById(id);
            if (task != null) {
                fillRelatedData(task);
                return Map.of("code", 200, "data", task);
            } else {
                return Map.of("code", 404, "msg", "记录不存在");
            }
        } catch (Exception e) {
            logger.error("获取实验教学任务详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    private void fillRelatedData(ExperimentTask task) {
        if (task.getSemesterId() != null) {
            Semester semester = semesterService.getById(task.getSemesterId());
            if (semester != null) {
                task.setSemesterName(semester.getSemesterName());
            }
        }
        if (task.getMajorId() != null) {
            Major major = majorService.getById(task.getMajorId());
            if (major != null) {
                task.setMajorName(major.getName());
            }
        }
        if (task.getClassId() != null) {
            com.wms.entity.Class classEntity = classService.getById(task.getClassId());
            if (classEntity != null) {
                task.setClassName(classEntity.getName());
            }
        }
        if (task.getCourseId() != null) {
            Course course = courseService.getById(task.getCourseId());
            if (course != null) {
                task.setCourseName(course.getCourseName());
            }
        }
        if (task.getTeacherId() != null) {
            User teacher = userService.getById(task.getTeacherId());
            if (teacher != null) {
                task.setTeacherName(teacher.getName());
            }
        }
        if (task.getTechnicianId() != null) {
            User technician = userService.getById(task.getTechnicianId());
            if (technician != null) {
                task.setTechnicianName(technician.getName());
            }
        }
        if (task.getOrganizationId() != null) {
            Organization organization = organizationService.getById(task.getOrganizationId());
            if (organization != null) {
                task.setOrganizationName(organization.getName());
            }
        }
        if (task.getDepartmentId() != null) {
            Department department = departmentService.getById(task.getDepartmentId());
            if (department != null) {
                task.setDepartmentName(department.getName());
            }
        }
    }
}
