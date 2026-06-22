package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.TeachingApplication;
import com.wms.entity.Task;
import com.wms.entity.Section;
import com.wms.entity.User;
import com.wms.entity.Role;
import com.wms.service.TeachingApplicationService;
import com.wms.service.TaskService;
import com.wms.service.SectionService;
import com.wms.service.UserService;
import com.wms.service.NotificationService;
import com.wms.service.ClassService;
import com.wms.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/teachingApplication")
public class TeachingApplicationController {

    private static final Logger logger = LoggerFactory.getLogger(TeachingApplicationController.class);

    @Autowired
    private TeachingApplicationService teachingApplicationService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ClassService classService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping("/initTable")
    public Map<String, Object> initTable() {
        logger.info("初始化授课申请表请求开始");
        try {
            String createTableSql = "CREATE TABLE IF NOT EXISTS `teaching_application` (" +
                    "`id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                    "`task_id` INT NOT NULL COMMENT '教学任务ID'," +
                    "`course_name` VARCHAR(200) NOT NULL COMMENT '课程名称'," +
                    "`major` VARCHAR(100) COMMENT '专业'," +
                    "`grade` VARCHAR(50) COMMENT '年级'," +
                    "`class_name` VARCHAR(100) COMMENT '班级'," +
                    "`teacher_id` INT NOT NULL COMMENT '教师ID'," +
                    "`teacher_name` VARCHAR(100) COMMENT '教师姓名'," +
                    "`semester_id` BIGINT COMMENT '学期ID'," +
                    "`weeks` VARCHAR(100) NOT NULL COMMENT '上课周次，如：1-16'," +
                    "`weekday` INT NOT NULL COMMENT '星期(1-7)'," +
                    "`section_id` INT NOT NULL COMMENT '节次ID'," +
                    "`expected_room_id` BIGINT COMMENT '期望实验室ID'," +
                    "`expected_room_name` VARCHAR(200) COMMENT '期望实验室名称'," +
                    "`remark` TEXT COMMENT '备注'," +
                    "`status` VARCHAR(50) DEFAULT 'pending' COMMENT '状态：pending-待审批，approved-已审批，rejected-已驳回，cancelled-已取消'," +
                    "`apply_date` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间'," +
                    "`approver_id` INT COMMENT '审批人ID'," +
                    "`approver_name` VARCHAR(100) COMMENT '审批人姓名'," +
                    "`approve_date` DATETIME COMMENT '审批时间'," +
                    "`approve_remark` TEXT COMMENT '审批意见'," +
                    "`schedule_id` BIGINT COMMENT '关联的排课记录ID（审批通过后填充）'," +
                    "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                    "INDEX `idx_task_id` (`task_id`)," +
                    "INDEX `idx_teacher_id` (`teacher_id`)," +
                    "INDEX `idx_semester_id` (`semester_id`)," +
                    "INDEX `idx_status` (`status`)," +
                    "INDEX `idx_apply_date` (`apply_date`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='授课申请表'";
            jdbcTemplate.execute(createTableSql);
            
            // 添加 semester_id 字段（如果不存在）
            try {
                jdbcTemplate.execute("ALTER TABLE teaching_application ADD COLUMN IF NOT EXISTS semester_id BIGINT COMMENT '学期ID'");
                jdbcTemplate.execute("ALTER TABLE teaching_application ADD INDEX IF NOT EXISTS idx_semester_id (semester_id)");
            } catch (Exception e) {
                logger.warn("添加semester_id字段失败（可能已存在）: {}", e.getMessage());
            }
            
            logger.info("初始化授课申请表成功");
            return Map.of("code", 200, "msg", "初始化授课申请表成功");
        } catch (Exception e) {
            logger.error("初始化授课申请表失败", e);
            return Map.of("code", 500, "msg", "初始化授课申请表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) Integer teacherId,
                                    @RequestParam(required = false) String status) {
        logger.info("获取授课申请列表请求开始，pageNum: {}, pageSize: {}, teacherId: {}, status: {}", pageNum, pageSize, teacherId, status);
        try {
            Page<TeachingApplication> page = new Page<>(pageNum, pageSize);
            QueryWrapper<TeachingApplication> queryWrapper = new QueryWrapper<>();
            if (teacherId != null) {
                queryWrapper.eq("teacher_id", teacherId);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("apply_date");
            IPage<TeachingApplication> result = teachingApplicationService.page(page, queryWrapper);

            List<TeachingApplication> records = result.getRecords();
            for (TeachingApplication app : records) {
                if (app.getSectionId() != null) {
                    Section section = sectionService.getById(app.getSectionId());
                    if (section != null) {
                        app.setSectionName(section.getName());
                    }
                }
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取授课申请列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/adminList")
    public Map<String, Object> adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) Integer roleId) {
        logger.info("管理员获取授课申请列表请求开始，pageNum: {}, pageSize: {}, status: {}", pageNum, pageSize, status);

        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        try {
            Page<TeachingApplication> page = new Page<>(pageNum, pageSize);
            QueryWrapper<TeachingApplication> queryWrapper = new QueryWrapper<>();
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("apply_date");
            IPage<TeachingApplication> result = teachingApplicationService.page(page, queryWrapper);

            List<TeachingApplication> records = result.getRecords();
            for (TeachingApplication app : records) {
                if (app.getSectionId() != null) {
                    Section section = sectionService.getById(app.getSectionId());
                    if (section != null) {
                        app.setSectionName(section.getName());
                    }
                }
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("管理员获取授课申请列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/getTasks")
    public Map<String, Object> getTasks(@RequestParam Integer userId, @RequestParam Integer roleId) {
        logger.info("获取教学任务列表请求开始，userId: {}, roleId: {}", userId, roleId);
        try {
            QueryWrapper<Task> queryWrapper = new QueryWrapper<>();
            // 如果不是管理员，只显示自己的教学任务
            if (roleId == null) {
                User user = userService.getById(userId);
                if (user != null && user.getName() != null) {
                    queryWrapper.eq("teacher", user.getName());
                }
            } else {
                Role role = roleService.getById(roleId);
                if (role == null || !"SuperAdmin".equals(role.getCode())) {
                    User user = userService.getById(userId);
                    if (user != null && user.getName() != null) {
                        queryWrapper.eq("teacher", user.getName());
                    }
                }
            }
            queryWrapper.orderByDesc("created_at");
            List<Task> tasks = taskService.list(queryWrapper);
            
            // 为每个任务关联查询班级信息
            List<Map<String, Object>> taskList = new ArrayList<>();
            for (Task task : tasks) {
                Map<String, Object> taskMap = new HashMap<>();
                taskMap.put("id", task.getId());
                taskMap.put("code", task.getCode());
                taskMap.put("semester", task.getSemester());
                taskMap.put("course", task.getCourse());
                taskMap.put("classField", task.getClassField());
                taskMap.put("teacher", task.getTeacher());
                taskMap.put("weeklyHours", task.getWeeklyHours());
                taskMap.put("startWeek", task.getStartWeek());
                taskMap.put("endWeek", task.getEndWeek());
                taskMap.put("assessmentMethod", task.getAssessmentMethod());
                taskMap.put("status", task.getStatus());
                taskMap.put("createdAt", task.getCreatedAt());
                taskMap.put("updatedAt", task.getUpdatedAt());
                
                // 尝试从班级表获取专业和年级信息
                if (task.getClassField() != null) {
                    QueryWrapper<com.wms.entity.Class> classQueryWrapper = new QueryWrapper<>();
                    classQueryWrapper.eq("name", task.getClassField()).or().eq("code", task.getClassField());
                    com.wms.entity.Class classObj = classService.getOne(classQueryWrapper);
                    if (classObj != null) {
                        taskMap.put("major", classObj.getMajor());
                        taskMap.put("grade", classObj.getGrade());
                        taskMap.put("className", classObj.getName());
                    }
                }
                
                taskList.add(taskMap);
            }
            
            logger.info("查询教学任务成功，数量：{}", taskList.size());
            return Map.of("code", 200, "data", taskList);
        } catch (Exception e) {
            logger.error("获取教学任务列表失败", e);
            return Map.of("code", 500, "msg", "获取教学任务列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody TeachingApplication application) {
        logger.info("新增授课申请请求开始，application: {}", application);
        try {
            application.setApplyDate(new Date());
            application.setStatus("pending");
            teachingApplicationService.save(application);

            // 发送通知（如果通知服务不可用不影响申请保存）
            try {
                notificationService.sendReservationNotification(
                        application.getTeacherId(),
                        "授课申请提交成功",
                        "您的授课申请已提交，等待管理员审批。课程：" + application.getCourseName(),
                        application.getId()
                );
            } catch (Exception e) {
                logger.warn("发送申请通知失败，但申请已保存成功: {}", e.getMessage());
            }

            logger.info("新增授课申请成功");
            return Map.of("code", 200, "msg", "申请提交成功，请等待管理员审批");
        } catch (Exception e) {
            logger.error("新增授课申请失败", e);
            return Map.of("code", 500, "msg", "申请提交失败", "error", e.getMessage());
        }
    }

    @PostMapping("/approve")
    public Map<String, Object> approve(@RequestBody Map<String, Object> params) {
        Long id = ((Number) params.get("id")).longValue();
        String status = (String) params.get("status");
        Integer approverId = (Integer) params.get("approverId");
        String approverName = (String) params.get("approverName");
        String approveRemark = (String) params.get("approveRemark");
        Integer roleId = (Integer) params.get("roleId");

        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可审批");
        }

        logger.info("审批授课申请请求开始，id: {}, status: {}", id, status);
        try {
            TeachingApplication existing = teachingApplicationService.getById(id);
            if (existing == null) {
                return Map.of("code", 404, "msg", "申请记录不存在");
            }

            if (!"pending".equals(existing.getStatus())) {
                return Map.of("code", 400, "msg", "只能审批待审批状态的申请，当前状态为: " + existing.getStatus());
            }

            existing.setStatus(status);
            existing.setApproverId(approverId);
            existing.setApproverName(approverName);
            existing.setApproveDate(new Date());
            existing.setApproveRemark(approveRemark);
            teachingApplicationService.updateById(existing);

            if ("approved".equals(status)) {
                try {
                    notificationService.sendReservationNotification(
                            existing.getTeacherId(),
                            "授课申请审批通过",
                            "您的授课申请已通过审批！课程：" + existing.getCourseName() +
                                    "，请等待管理员进行排课安排。",
                            existing.getId()
                    );
                } catch (Exception e) {
                    logger.warn("发送审批通过通知失败: {}", e.getMessage());
                }
            } else if ("rejected".equals(status)) {
                String content = "您的授课申请未通过审批。课程：" + existing.getCourseName();
                if (approveRemark != null && !approveRemark.isEmpty()) {
                    content += "，驳回原因：" + approveRemark;
                }
                try {
                    notificationService.sendReservationNotification(
                            existing.getTeacherId(),
                            "授课申请审批驳回",
                            content,
                            existing.getId()
                    );
                } catch (Exception e) {
                    logger.warn("发送审批驳回通知失败: {}", e.getMessage());
                }
            }

            logger.info("审批授课申请成功");
            return Map.of("code", 200, "msg", "审批成功");
        } catch (Exception e) {
            logger.error("审批授课申请失败", e);
            return Map.of("code", 500, "msg", "审批失败", "error", e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    public Map<String, Object> cancel(@PathVariable Long id) {
        logger.info("取消授课申请请求开始，id: {}", id);
        try {
            TeachingApplication application = teachingApplicationService.getById(id);
            if (application == null) {
                return Map.of("code", 404, "msg", "申请记录不存在");
            }
            if (!"pending".equals(application.getStatus())) {
                return Map.of("code", 400, "msg", "该状态下无法取消");
            }

            teachingApplicationService.removeById(id);

            // 发送通知（如果通知服务不可用不影响取消操作）
            try {
                notificationService.sendReservationNotification(
                        application.getTeacherId(),
                        "授课申请已取消",
                        "您的授课申请已取消。课程：" + application.getCourseName(),
                        application.getId()
                );
            } catch (Exception e) {
                logger.warn("发送取消通知失败，但取消操作已成功: {}", e.getMessage());
            }

            logger.info("取消授课申请成功");
            return Map.of("code", 200, "msg", "取消成功");
        } catch (Exception e) {
            logger.error("取消授课申请失败", e);
            return Map.of("code", 500, "msg", "取消失败", "error", e.getMessage());
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        logger.info("获取授课申请详情请求开始，id: {}", id);
        try {
            TeachingApplication application = teachingApplicationService.getById(id);
            if (application == null) {
                return Map.of("code", 404, "msg", "申请记录不存在");
            }

            if (application.getSectionId() != null) {
                Section section = sectionService.getById(application.getSectionId());
                if (section != null) {
                    application.setSectionName(section.getName());
                }
            }

            return Map.of("code", 200, "data", application);
        } catch (Exception e) {
            logger.error("获取授课申请详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    @PostMapping("/updateScheduleId")
    public Map<String, Object> updateScheduleId(@RequestBody Map<String, Object> params) {
        Long applicationId = ((Number) params.get("applicationId")).longValue();
        Long scheduleId = ((Number) params.get("scheduleId")).longValue();
        
        logger.info("更新授课申请的排课ID请求开始，applicationId: {}, scheduleId: {}", applicationId, scheduleId);
        try {
            TeachingApplication application = teachingApplicationService.getById(applicationId);
            if (application == null) {
                return Map.of("code", 404, "msg", "申请记录不存在");
            }

            application.setScheduleId(scheduleId);
            application.setStatus("scheduled");
            teachingApplicationService.updateById(application);

            logger.info("更新授课申请的排课ID成功");
            return Map.of("code", 200, "msg", "更新成功");
        } catch (Exception e) {
            logger.error("更新授课申请的排课ID失败", e);
            return Map.of("code", 500, "msg", "更新失败", "error", e.getMessage());
        }
    }

    private String getWeekdayLabel(Integer weekday) {
        String[] labels = {"日", "一", "二", "三", "四", "五", "六"};
        return labels[weekday - 1];
    }
}
