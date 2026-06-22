package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.ApprovalRecord;
import com.wms.entity.LabReservation;
import com.wms.entity.Room;
import com.wms.entity.Building;
import com.wms.entity.Schedule;
import com.wms.entity.Semester;
import com.wms.entity.Section;
import com.wms.entity.User;
import com.wms.entity.Role;
import com.wms.service.LabReservationService;
import com.wms.service.RoomService;
import com.wms.service.BuildingService;
import com.wms.service.SemesterService;
import com.wms.service.SectionService;
import com.wms.service.UserService;
import com.wms.service.RoleService;
import com.wms.service.NotificationService;
import com.wms.mapper.ScheduleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/labReservation")
public class LabReservationController {

    private static final Logger logger = LoggerFactory.getLogger(LabReservationController.class);

    @Autowired
    private LabReservationService labReservationService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private SemesterService semesterService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private com.wms.service.ApprovalRecordService approvalRecordService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) Integer applicantId,
                                    @RequestParam(required = false) String status) {
        logger.info("获取实验室预约列表请求开始，pageNum: {}, pageSize: {}, applicantId: {}, status: {}", pageNum, pageSize, applicantId, status);
        try {
            Page<LabReservation> page = new Page<>(pageNum, pageSize);
            QueryWrapper<LabReservation> queryWrapper = new QueryWrapper<>();
            if (applicantId != null) {
                queryWrapper.eq("applicant_id", applicantId);
            }
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            queryWrapper.orderByDesc("apply_date");
            IPage<LabReservation> result = labReservationService.page(page, queryWrapper);

            List<LabReservation> records = result.getRecords();
            for (LabReservation reservation : records) {
                if (reservation.getSectionId() != null) {
                    Section section = sectionService.getById(reservation.getSectionId());
                    if (section != null) {
                        reservation.setSectionName(section.getName());
                    }
                }
                if (reservation.getSemesterId() != null) {
                    Semester semester = semesterService.getById(reservation.getSemesterId());
                    if (semester != null) {
                        reservation.setSemesterName(semester.getSemesterName());
                    }
                }
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("获取实验室预约列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/adminList")
    public Map<String, Object> adminList(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) Long roomId,
                                         @RequestParam(required = false) Integer roleId) {
        logger.info("管理员获取实验室预约列表请求开始，pageNum: {}, pageSize: {}, status: {}, roomId: {}", pageNum, pageSize, status, roomId);

        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        try {
            Page<LabReservation> page = new Page<>(pageNum, pageSize);
            QueryWrapper<LabReservation> queryWrapper = new QueryWrapper<>();
            if (status != null && !status.isEmpty()) {
                queryWrapper.eq("status", status);
            }
            if (roomId != null) {
                queryWrapper.eq("room_id", roomId);
            }
            queryWrapper.orderByDesc("apply_date");
            IPage<LabReservation> result = labReservationService.page(page, queryWrapper);

            List<LabReservation> records = result.getRecords();
            for (LabReservation reservation : records) {
                if (reservation.getSectionId() != null) {
                    Section section = sectionService.getById(reservation.getSectionId());
                    if (section != null) {
                        reservation.setSectionName(section.getName());
                    }
                }
                if (reservation.getSemesterId() != null) {
                    Semester semester = semesterService.getById(reservation.getSemesterId());
                    if (semester != null) {
                        reservation.setSemesterName(semester.getSemesterName());
                    }
                }
                if (reservation.getApplicantId() != null) {
                    User user = userService.getById(reservation.getApplicantId());
                    if (user != null) {
                        reservation.setApplicantPhone(user.getPhone());
                    }
                }
            }

            logger.info("查询结果：total: {}", result.getTotal());
            return Map.of("code", 200, "data", result.getRecords(), "total", result.getTotal());
        } catch (Exception e) {
            logger.error("管理员获取实验室预约列表失败", e);
            return Map.of("code", 500, "msg", "获取列表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/roomSchedule")
    public Map<String, Object> getRoomSchedule(@RequestParam Long roomId, @RequestParam Long semesterId) {
        logger.info("获取实验室排课情况请求开始，roomId: {}, semesterId: {}", roomId, semesterId);
        try {
            QueryWrapper<Schedule> scheduleQuery = new QueryWrapper<>();
            scheduleQuery.eq("room_id", roomId);
            scheduleQuery.eq("semester_id", semesterId);
            List<Schedule> schedules = scheduleMapper.selectList(scheduleQuery);

            QueryWrapper<LabReservation> reservationQuery = new QueryWrapper<>();
            reservationQuery.eq("room_id", roomId);
            reservationQuery.eq("semester_id", semesterId);
            reservationQuery.in("status", Arrays.asList("pending", "approved"));
            List<LabReservation> reservations = labReservationService.list(reservationQuery);

            Map<String, Object> result = new HashMap<>();
            result.put("schedules", schedules);
            result.put("reservations", reservations);

            logger.info("查询排课情况成功");
            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取实验室排课情况失败", e);
            return Map.of("code", 500, "msg", "获取排课情况失败", "error", e.getMessage());
        }
    }

    @GetMapping("/initApprovalTable")
    public Map<String, Object> initApprovalTable() {
        logger.info("初始化审批记录表请求开始");
        try {
            String createTableSql = "CREATE TABLE IF NOT EXISTS `lab_reservation_approval` (" +
                    "`id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                    "`reservation_id` BIGINT NOT NULL COMMENT '预约ID'," +
                    "`approver_id` INT COMMENT '审批人ID'," +
                    "`approver_name` VARCHAR(100) COMMENT '审批人姓名'," +
                    "`approval_status` VARCHAR(50) NOT NULL COMMENT '审批状态(approved/rejected)'," +
                    "`approval_remark` TEXT COMMENT '审批意见'," +
                    "`approval_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间'," +
                    "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "INDEX `idx_reservation_id` (`reservation_id`)," +
                    "INDEX `idx_approver_id` (`approver_id`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约审批记录表'";
            jdbcTemplate.execute(createTableSql);
            logger.info("初始化审批记录表成功");
            return Map.of("code", 200, "msg", "初始化审批记录表成功");
        } catch (Exception e) {
            logger.error("初始化审批记录表失败", e);
            return Map.of("code", 500, "msg", "初始化审批记录表失败", "error", e.getMessage());
        }
    }

    @GetMapping("/getCurrentSemester")
    public Map<String, Object> getCurrentSemester() {
        logger.info("获取当前学期请求开始");
        try {
            QueryWrapper<Semester> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("current_semester", "1");
            queryWrapper.last("LIMIT 1");
            Semester semester = semesterService.getOne(queryWrapper);
            logger.info("获取当前学期成功");
            return Map.of("code", 200, "data", semester);
        } catch (Exception e) {
            logger.error("获取当前学期失败", e);
            return Map.of("code", 500, "msg", "获取当前学期失败", "error", e.getMessage());
        }
    }

    @GetMapping("/getSections")
    public Map<String, Object> getSections() {
        logger.info("获取节次列表请求开始");
        try {
            List<Section> sections = sectionService.list();
            logger.info("获取节次列表成功，数量：{}", sections.size());
            return Map.of("code", 200, "data", sections);
        } catch (Exception e) {
            logger.error("获取节次列表失败", e);
            return Map.of("code", 500, "msg", "获取节次列表失败", "error", e.getMessage());
        }
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody LabReservation reservation) {
        logger.info("新增实验室预约请求开始，reservation: {}", reservation);
        try {
            boolean conflict = checkConflict(reservation);
            if (conflict) {
                return Map.of("code", 400, "msg", "所选时间段已被占用，请选择其他时间");
            }

            boolean duplicate = checkDuplicateReservation(reservation);
            if (duplicate) {
                return Map.of("code", 400, "msg", "您在该时段已预约其他实验室，请选择其他时间");
            }

            reservation.setApplyDate(new Date());
            reservation.setStatus("pending");
            labReservationService.save(reservation);

            // 发送通知（如果通知服务不可用不影响预约保存）
            try {
                notificationService.sendReservationNotification(
                        reservation.getApplicantId(),
                        "预约提交成功",
                        "您的实验室预约申请已提交，等待管理员审批。项目名称：" + reservation.getProjectName(),
                        reservation.getId()
                );
            } catch (Exception e) {
                logger.warn("发送预约通知失败，但预约已保存成功: {}", e.getMessage());
            }

            logger.info("新增实验室预约成功");
            return Map.of("code", 200, "msg", "申请提交成功，请等待管理员审批");
        } catch (Exception e) {
            logger.error("新增实验室预约失败", e);
            return Map.of("code", 500, "msg", "申请提交失败", "error", e.getMessage());
        }
    }

    private boolean checkConflict(LabReservation reservation) {
        QueryWrapper<Schedule> scheduleQuery = new QueryWrapper<>();
        scheduleQuery.eq("room_id", reservation.getRoomId());
        scheduleQuery.eq("semester_id", reservation.getSemesterId());
        scheduleQuery.eq("weekday", reservation.getWeekday());
        scheduleQuery.eq("section_id", reservation.getSectionId());
        if (reservation.getWeek() != null) {
            scheduleQuery.and(wrapper -> {
                wrapper.like("week_range", "," + reservation.getWeek() + ",")
                        .or()
                        .likeRight("week_range", reservation.getWeek() + ",")
                        .or()
                        .likeLeft("week_range", "," + reservation.getWeek())
                        .or()
                        .eq("week_range", String.valueOf(reservation.getWeek()));
            });
        }
        if (scheduleMapper.selectCount(scheduleQuery) > 0) {
            return true;
        }

        QueryWrapper<LabReservation> reservationQuery = new QueryWrapper<>();
        reservationQuery.eq("room_id", reservation.getRoomId());
        reservationQuery.eq("semester_id", reservation.getSemesterId());
        reservationQuery.eq("weekday", reservation.getWeekday());
        reservationQuery.eq("section_id", reservation.getSectionId());
        reservationQuery.eq("week", reservation.getWeek());
        reservationQuery.in("status", Arrays.asList("pending", "approved"));
        if (reservation.getId() != null) {
            reservationQuery.ne("id", reservation.getId());
        }
        return labReservationService.count(reservationQuery) > 0;
    }

    private boolean checkDuplicateReservation(LabReservation reservation) {
        QueryWrapper<LabReservation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("applicant_id", reservation.getApplicantId());
        queryWrapper.eq("semester_id", reservation.getSemesterId());
        queryWrapper.eq("weekday", reservation.getWeekday());
        queryWrapper.eq("section_id", reservation.getSectionId());
        queryWrapper.eq("week", reservation.getWeek());
        queryWrapper.in("status", Arrays.asList("pending", "approved"));
        if (reservation.getId() != null) {
            queryWrapper.ne("id", reservation.getId());
        }
        return labReservationService.count(queryWrapper) > 0;
    }

    @PostMapping("/approve")
    public Map<String, Object> approve(@RequestBody Map<String, Object> params) {
        Long id = ((Number) params.get("id")).longValue();
        String status = (String) params.get("status");
        Integer approverId = (Integer) params.get("approverId");
        String approverName = (String) params.get("approverName");
        String approveRemark = (String) params.get("approveRemark");
        Integer roleId = (Integer) params.get("roleId");

        // 兼容小程序：如果没传roleId但传了approverId，自动查询用户角色
        if (roleId == null && approverId != null) {
            com.wms.entity.User user = userService.getById(approverId);
            if (user != null) {
                roleId = user.getRoleId();
            }
        }

        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null) {
            return Map.of("code", 403, "msg", "角色不存在");
        }
        // 教师和管理员都有审批权限
        String roleCode = role.getCode();
        if (!"SuperAdmin".equals(roleCode) && !"Teacher".equals(roleCode)) {
            return Map.of("code", 403, "msg", "无权限访问，仅教师或管理员可审批");
        }

        logger.info("审批实验室预约请求开始，id: {}, status: {}", id, status);
        try {
            LabReservation existing = labReservationService.getById(id);
            if (existing == null) {
                return Map.of("code", 404, "msg", "预约记录不存在");
            }

            logger.info("预约记录状态: {}", existing.getStatus());

            if (!"pending".equals(existing.getStatus())) {
                return Map.of("code", 400, "msg", "只能审批待审批状态的预约，当前状态为: " + existing.getStatus());
            }

            existing.setStatus(status);
            existing.setApproverId(approverId);
            existing.setApproverName(approverName);
            existing.setApproveDate(new Date());
            existing.setApproveRemark(approveRemark);
            labReservationService.updateById(existing);

            ApprovalRecord approvalRecord = new ApprovalRecord();
            approvalRecord.setReservationId(id);
            approvalRecord.setApproverId(approverId);
            approvalRecord.setApproverName(approverName);
            approvalRecord.setApprovalStatus(status);
            approvalRecord.setApprovalRemark(approveRemark);
            approvalRecord.setApprovalTime(new Date());
            approvalRecordService.save(approvalRecord);

            if ("approved".equals(status)) {
                try {
                    notificationService.sendReservationNotification(
                            existing.getApplicantId(),
                            "预约审批通过",
                            "您的实验室预约申请已通过审批！项目名称：" + existing.getProjectName() +
                                    "，使用时间：第" + existing.getWeek() + "周周" + getWeekdayLabel(existing.getWeekday()),
                            existing.getId()
                    );
                } catch (Exception e) {
                    logger.warn("发送审批通过通知失败: {}", e.getMessage());
                }
            } else if ("rejected".equals(status)) {
                String content = "您的实验室预约申请未通过审批。项目名称：" + existing.getProjectName();
                if (approveRemark != null && !approveRemark.isEmpty()) {
                    content += "，驳回原因：" + approveRemark;
                }
                try {
                    notificationService.sendReservationNotification(
                            existing.getApplicantId(),
                            "预约审批驳回",
                            content,
                            existing.getId()
                    );
                } catch (Exception e) {
                    logger.warn("发送审批驳回通知失败: {}", e.getMessage());
                }
            }

            logger.info("审批实验室预约成功");
            return Map.of("code", 200, "msg", "审批成功");
        } catch (Exception e) {
            logger.error("审批实验室预约失败", e);
            return Map.of("code", 500, "msg", "审批失败", "error", e.getMessage());
        }
    }

    private String getWeekdayLabel(Integer weekday) {
        String[] labels = {"日", "一", "二", "三", "四", "五", "六"};
        return labels[weekday - 1];
    }

    @PostMapping("/cancel/{id}")
    public Map<String, Object> cancel(@PathVariable Long id) {
        logger.info("取消实验室预约请求开始，id: {}", id);
        try {
            LabReservation reservation = labReservationService.getById(id);
            if (reservation == null) {
                return Map.of("code", 404, "msg", "预约记录不存在");
            }
            if (!Arrays.asList("pending", "approved").contains(reservation.getStatus())) {
                return Map.of("code", 400, "msg", "该状态下无法取消");
            }

            labReservationService.removeById(id);

            // 发送通知（如果通知服务不可用不影响取消操作）
            try {
                notificationService.sendReservationNotification(
                        reservation.getApplicantId(),
                        "预约已取消",
                        "您的实验室预约已取消。项目名称：" + reservation.getProjectName(),
                        reservation.getId()
                );
            } catch (Exception e) {
                logger.warn("发送取消通知失败，但取消操作已成功: {}", e.getMessage());
            }

            logger.info("取消并删除实验室预约成功");
            return Map.of("code", 200, "msg", "取消成功");
        } catch (Exception e) {
            logger.error("取消实验室预约失败", e);
            return Map.of("code", 500, "msg", "取消失败", "error", e.getMessage());
        }
    }

    @PostMapping("/adminCancel/{id}")
    public Map<String, Object> adminCancel(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        String cancelReason = (String) params.get("cancelReason");
        Integer operatorId = (Integer) params.get("operatorId");
        String operatorName = (String) params.get("operatorName");

        logger.info("管理员取消实验室预约请求开始，id: {}, operator: {}", id, operatorName);
        try {
            LabReservation reservation = labReservationService.getById(id);
            if (reservation == null) {
                return Map.of("code", 404, "msg", "预约记录不存在");
            }

            // 将状态更新为已取消，而不是删除记录
            reservation.setStatus("cancelled");
            reservation.setApproveRemark(cancelReason);
            reservation.setApproverId(operatorId);
            reservation.setApproverName(operatorName);
            reservation.setApproveDate(new Date());
            labReservationService.updateById(reservation);

            // 发送通知（如果通知服务不可用不影响取消操作）
            try {
                String content = "您的实验室预约已被管理员取消。项目名称：" + reservation.getProjectName();
                if (cancelReason != null && !cancelReason.isEmpty()) {
                    content += "，取消原因：" + cancelReason;
                }
                notificationService.sendReservationNotification(
                        reservation.getApplicantId(),
                        "预约被管理员取消",
                        content,
                        reservation.getId()
                );
            } catch (Exception e) {
                logger.warn("发送取消通知失败，但取消操作已成功: {}", e.getMessage());
            }

            logger.info("管理员取消实验室预约成功");
            return Map.of("code", 200, "msg", "取消成功");
        } catch (Exception e) {
            logger.error("管理员取消实验室预约失败", e);
            return Map.of("code", 500, "msg", "取消失败", "error", e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        logger.info("删除实验室预约请求开始，id: {}", id);
        try {
            labReservationService.removeById(id);
            logger.info("删除实验室预约成功");
            return Map.of("code", 200, "msg", "删除成功");
        } catch (Exception e) {
            logger.error("删除实验室预约失败", e);
            return Map.of("code", 500, "msg", "删除失败", "error", e.getMessage());
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        logger.info("获取预约详情请求开始，id: {}", id);
        try {
            LabReservation reservation = labReservationService.getById(id);
            if (reservation == null) {
                return Map.of("code", 404, "msg", "预约记录不存在");
            }

            if (reservation.getSectionId() != null) {
                Section section = sectionService.getById(reservation.getSectionId());
                if (section != null) {
                    reservation.setSectionName(section.getName());
                }
            }
            if (reservation.getSemesterId() != null) {
                Semester semester = semesterService.getById(reservation.getSemesterId());
                if (semester != null) {
                    reservation.setSemesterName(semester.getSemesterName());
                }
            }

            return Map.of("code", 200, "data", reservation);
        } catch (Exception e) {
            logger.error("获取预约详情失败", e);
            return Map.of("code", 500, "msg", "获取详情失败", "error", e.getMessage());
        }
    }
}