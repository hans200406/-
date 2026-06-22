package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.UsageRecord;
import com.wms.entity.Schedule;
import com.wms.entity.LabReservation;
import com.wms.entity.Room;
import com.wms.entity.User;
import com.wms.entity.Task;
import com.wms.entity.Class;
import com.wms.entity.TeachingApplication;
import com.wms.entity.Role;
import com.wms.service.UsageRecordService;
import com.wms.service.ScheduleService;
import com.wms.service.LabReservationService;
import com.wms.service.RoomService;
import com.wms.service.UserService;
import com.wms.service.TaskService;
import com.wms.service.ClassService;
import com.wms.service.NotificationService;
import com.wms.service.TeachingApplicationService;
import com.wms.service.BuildingService;
import com.wms.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/usageRecord")
public class UsageRecordController {

    private static final Logger logger = LoggerFactory.getLogger(UsageRecordController.class);

    @Autowired
    private UsageRecordService usageRecordService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private LabReservationService labReservationService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private UserService userService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ClassService classService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private TeachingApplicationService teachingApplicationService;

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping("/initTable")
    public Map<String, Object> initTable() {
        logger.info("初始化使用登记表请求开始");
        try {
            String createTableSql = "CREATE TABLE IF NOT EXISTS `usage_record` (" +
                    "`id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                    "`source_type` VARCHAR(50) NOT NULL COMMENT '来源类型：schedule-排课，reservation-预约'," +
                    "`source_id` BIGINT NOT NULL COMMENT '来源记录ID（排课ID或预约ID）'," +
                    "`department` VARCHAR(100) COMMENT '所在部门'," +
                    "`fill_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '填写时间'," +
                    "`room_name` VARCHAR(200) NOT NULL COMMENT '实验室名称'," +
                    "`building_name` VARCHAR(100) NOT NULL COMMENT '楼名'," +
                    "`room_number` VARCHAR(50) NOT NULL COMMENT '房间号'," +
                    "`use_date` DATE NOT NULL COMMENT '使用日期'," +
                    "`course_or_project_name` VARCHAR(200) NOT NULL COMMENT '课程名称/项目名称'," +
                    "`experiment_name` VARCHAR(200) COMMENT '实验项目名称'," +
                    "`experiment_type` VARCHAR(50) COMMENT '实验项目类型：基础/综合/设计/其他'," +
                    "`planned_hours` DECIMAL(5,2) COMMENT '计划学时'," +
                    "`actual_hours` DECIMAL(5,2) NOT NULL COMMENT '实际使用时长（小时）'," +
                    "`class_name` VARCHAR(100) COMMENT '班级'," +
                    "`expected_students` INT COMMENT '应到人数'," +
                    "`actual_students` INT NOT NULL COMMENT '实到人数'," +
                    "`attendance_record` TEXT COMMENT '学生考勤记录'," +
                    "`teaching_record` VARCHAR(200) DEFAULT '正常' COMMENT '教学情况记录'," +
                    "`equipment_record` VARCHAR(200) DEFAULT '正常' COMMENT '仪器设备情况记录'," +
                    "`filler_id` INT NOT NULL COMMENT '填报人ID'," +
                    "`filler_name` VARCHAR(100) COMMENT '填报人姓名'," +
                    "`status` VARCHAR(50) DEFAULT 'pending' COMMENT '状态：pending-待登记，completed-已登记，overdue-逾期未登记'," +
                    "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                    "INDEX `idx_source_type` (`source_type`)," +
                    "INDEX `idx_source_id` (`source_id`)," +
                    "INDEX `idx_filler_id` (`filler_id`)," +
                    "INDEX `idx_status` (`status`)," +
                    "INDEX `idx_use_date` (`use_date`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用登记表'";
            jdbcTemplate.execute(createTableSql);
            logger.info("初始化使用登记表成功");
            return Map.of("code", 200, "msg", "初始化使用登记表成功");
        } catch (Exception e) {
            logger.error("初始化使用登记表失败", e);
            return Map.of("code", 500, "msg", "初始化使用登记表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) Integer fillerId,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(required = false) String sourceType) {
        logger.info("获取使用登记列表请求开始，pageNum: {}, pageSize: {}, fillerId: {}, status: {}, sourceType: {}",
                pageNum, pageSize, fillerId, status, sourceType);
        try {
            Page<UsageRecord> page = new Page<>(pageNum, pageSize);
            QueryWrapper<UsageRecord> queryWrapper = new QueryWrapper<>();
            if (fillerId != null) {
                queryWrapper.eq("filler_id", fillerId);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            if (sourceType != null && !sourceType.isEmpty()) {
                queryWrapper.eq("source_type", sourceType);
            }
            queryWrapper.orderByDesc("created_at");
            IPage<UsageRecord> result = usageRecordService.page(page, queryWrapper);

            List<UsageRecord> records = result.getRecords();
            for (UsageRecord record : records) {
                record.setSourceTypeName("schedule".equals(record.getSourceType()) ? "排课" : "预约");
                record.setStatusLabel(getStatusLabel(record.getStatus()));
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取使用登记列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/adminList")
    public Map<String, Object> adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String sourceType,
                                         @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("管理员获取使用登记列表请求开始，pageNum: {}, pageSize: {}, status: {}, sourceType: {}",
                pageNum, pageSize, status, sourceType);
        try {
            Page<UsageRecord> page = new Page<>(pageNum, pageSize);
            QueryWrapper<UsageRecord> queryWrapper = new QueryWrapper<>();
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            if (sourceType != null && !sourceType.isEmpty()) {
                queryWrapper.eq("source_type", sourceType);
            }
            queryWrapper.orderByDesc("created_at");
            IPage<UsageRecord> result = usageRecordService.page(page, queryWrapper);

            List<UsageRecord> records = result.getRecords();
            for (UsageRecord record : records) {
                record.setSourceTypeName("schedule".equals(record.getSourceType()) ? "排课" : "预约");
                record.setStatusLabel(getStatusLabel(record.getStatus()));
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("管理员获取使用登记列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/getPendingRecords")
    public Map<String, Object> getPendingRecords(@RequestParam Integer userId) {
        logger.info("获取待登记记录请求开始，userId: {}", userId);
        try {
            List<Map<String, Object>> pendingRecords = new ArrayList<>();

            // 1. 查询预约记录中需要登记的
            logger.info("开始查询预约记录，userId: {}", userId);
            QueryWrapper<LabReservation> reservationQuery = new QueryWrapper<>();
            reservationQuery.eq("applicant_id", userId);
            reservationQuery.eq("status", "approved");
            reservationQuery.orderByDesc("apply_date");
            List<LabReservation> reservations = labReservationService.list(reservationQuery);
            logger.info("查询到预约记录数量: {}", reservations.size());
            
            for (LabReservation reservation : reservations) {
                QueryWrapper<UsageRecord> usageQuery = new QueryWrapper<>();
                usageQuery.eq("source_type", "reservation");
                usageQuery.eq("source_id", reservation.getId());
                UsageRecord existing = usageRecordService.getOne(usageQuery);
                
                if (existing == null) {
                    Map<String, Object> record = new HashMap<>();
                    record.put("id", reservation.getId());
                    record.put("sourceType", "reservation");
                    record.put("roomId", reservation.getRoomId());
                    
                    String roomName = reservation.getRoomName();
                    String buildingName = reservation.getBuildingName();
                    String roomNumber = reservation.getRoomNumber();
                    
                    // 如果房间ID存在，尝试从room表获取更完整的信息
                    if (reservation.getRoomId() != null) {
                        Room room = roomService.getById(reservation.getRoomId());
                        if (room != null) {
                            roomName = room.getRoomName() != null ? room.getRoomName() : roomName;
                            roomNumber = room.getRoomNumber() != null ? room.getRoomNumber() : roomNumber;
                            
                            // 获取楼宇名称
                            if (room.getBuildingId() != null) {
                                com.wms.entity.Building building = buildingService.getById(room.getBuildingId());
                                if (building != null) {
                                    buildingName = building.getBuildingName();
                                }
                            }
                        }
                    }
                    
                    // 如果字段为空，设置默认值
                    if (roomName == null || roomName.isEmpty()) {
                        roomName = "未分配";
                    }
                    if (buildingName == null || buildingName.isEmpty()) {
                        buildingName = "未分配";
                    }
                    if (roomNumber == null || roomNumber.isEmpty()) {
                        roomNumber = "未分配";
                    }
                    
                    record.put("roomName", roomName);
                    record.put("buildingName", buildingName);
                    record.put("roomNumber", roomNumber);
                    
                    record.put("useDate", reservation.getUsageDate());
                    record.put("courseOrProjectName", reservation.getProjectName());
                    record.put("className", reservation.getParticipantClass());
                    record.put("expectedStudents", reservation.getParticipantCount());
                    record.put("plannedHours", reservation.getEstimatedDuration());
                    
                    record.put("status", "pending");
                    pendingRecords.add(record);
                }
            }

            // 2. 查询授课申请记录中需要登记的
            logger.info("开始查询授课申请记录，userId: {}", userId);
            QueryWrapper<TeachingApplication> teachingQuery = new QueryWrapper<>();
            teachingQuery.eq("teacher_id", userId);
            teachingQuery.eq("status", "approved");
            teachingQuery.orderByDesc("apply_date");
            List<TeachingApplication> teachingApplications = teachingApplicationService.list(teachingQuery);
            logger.info("查询到授课申请记录数量: {}", teachingApplications.size());
            
            for (TeachingApplication application : teachingApplications) {
                QueryWrapper<UsageRecord> usageQuery = new QueryWrapper<>();
                usageQuery.eq("source_type", "teaching");
                usageQuery.eq("source_id", application.getId());
                UsageRecord existing = usageRecordService.getOne(usageQuery);
                
                if (existing == null) {
                    Map<String, Object> record = new HashMap<>();
                    record.put("id", application.getId());
                    record.put("sourceType", "teaching");
                    record.put("roomId", application.getExpectedRoomId());
                    
                    String roomName = application.getExpectedRoomName();
                    String buildingName = "未分配";
                    String roomNumber = "";
                    
                    // 如果房间ID存在，尝试从room表获取更完整的信息
                    if (application.getExpectedRoomId() != null) {
                        Room room = roomService.getById(application.getExpectedRoomId());
                        if (room != null) {
                            roomName = room.getRoomName() != null ? room.getRoomName() : roomName;
                            roomNumber = room.getRoomNumber() != null ? room.getRoomNumber() : roomNumber;
                            
                            // 获取楼宇名称
                            if (room.getBuildingId() != null) {
                                com.wms.entity.Building building = buildingService.getById(room.getBuildingId());
                                if (building != null) {
                                    buildingName = building.getBuildingName();
                                }
                            }
                        }
                    }
                    
                    // 如果字段为空，设置默认值
                    if (roomName == null || roomName.isEmpty()) {
                        roomName = "未分配";
                    }
                    if (roomNumber == null || roomNumber.isEmpty()) {
                        roomNumber = "未分配";
                    }
                    
                    record.put("roomName", roomName);
                    record.put("buildingName", buildingName);
                    record.put("roomNumber", roomNumber);
                    
                    // 使用申请日期作为使用日期
                    record.put("useDate", application.getApplyDate());
                    record.put("courseOrProjectName", application.getCourseName());
                    record.put("className", application.getClassName());
                    record.put("expectedStudents", null);
                    record.put("plannedHours", null);
                    
                    record.put("status", "pending");
                    pendingRecords.add(record);
                }
            }

            logger.info("查询待登记记录成功，数量：{}", pendingRecords.size());
            return Map.of("code", 200, "data", pendingRecords);
        } catch (Exception e) {
            logger.error("获取待登记记录失败", e);
            return Map.of("code", 500, "msg", "获取待登记记录失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody UsageRecord record) {
        logger.info("新增使用登记请求开始，record: {}", record);
        try {
            record.setStatus("completed");
            record.setFillTime(new Date());
            usageRecordService.save(record);

            // 发送通知（如果通知服务不可用不影响登记操作）
            try {
                notificationService.sendReservationNotification(
                        record.getFillerId(),
                        "使用登记提交成功",
                        "您的使用登记已提交。课程/项目：" + record.getCourseOrProjectName(),
                        record.getId()
                );
            } catch (Exception e) {
                logger.warn("发送登记通知失败，但登记已保存成功: {}", e.getMessage());
            }

            logger.info("新增使用登记成功");
            return Map.of("code", 200, "msg", "登记成功");
        } catch (Exception e) {
            logger.error("新增使用登记失败", e);
            return Map.of("code", 500, "msg", "登记失败", "error", e.getMessage());
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        logger.info("获取使用登记详情请求开始，id: {}", id);
        try {
            UsageRecord record = usageRecordService.getById(id);
            if (record == null) {
                return Map.of("code", 404, "msg", "登记记录不存在");
            }
            
            record.setSourceTypeName("schedule".equals(record.getSourceType()) ? "排课" : "预约");
            record.setStatusLabel(getStatusLabel(record.getStatus()));

            return Map.of("code", 200, "data", record);
        } catch (Exception e) {
            logger.error("获取使用登记详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }

    private String getStatusLabel(String status) {
        Map<String, String> labels = new HashMap<>();
        labels.put("pending", "待登记");
        labels.put("completed", "已登记");
        labels.put("overdue", "逾期未登记");
        return labels.getOrDefault(status, status);
    }
}
