package com.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wms.entity.Schedule;
import com.wms.entity.LabReservation;
import com.wms.entity.Room;
import com.wms.entity.TeachingApplication;
import com.wms.entity.UsageRecord;
import com.wms.entity.Role;
import com.wms.entity.User;
import com.wms.mapper.ScheduleMapper;
import com.wms.mapper.LabReservationMapper;
import com.wms.mapper.RoomMapper;
import com.wms.mapper.TeachingApplicationMapper;
import com.wms.mapper.UsageRecordMapper;
import com.wms.service.ScheduleService;
import com.wms.service.LabReservationService;
import com.wms.service.RoomService;
import com.wms.service.TeachingApplicationService;
import com.wms.service.UsageRecordService;
import com.wms.service.UserService;
import com.wms.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsController.class);

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private LabReservationMapper labReservationMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private TeachingApplicationMapper teachingApplicationMapper;

    @Autowired
    private UsageRecordMapper usageRecordMapper;

    @Autowired
    private RoomService roomService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RoleService roleService;

    @GetMapping("/weeklyRoomUsage")
    public Map<String, Object> getWeeklyRoomUsage(
            @RequestParam(required = false) Integer week,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取每周课室使用汇总请求开始");
        try {
            if (week == null) {
                Calendar cal = Calendar.getInstance();
                week = cal.get(Calendar.WEEK_OF_YEAR);
            }

            String sql = "SELECT r.id as room_id, r.room_name, b.building_name, " +
                         "r.room_number, COUNT(s.id) as scheduled_count, " +
                         "COALESCE(r.seat_count, 40) as total_slots " +
                         "FROM room r " +
                         "LEFT JOIN building b ON r.building_id = b.id " +
                         "LEFT JOIN edu_schedule s ON r.id = s.room_id " +
                         "WHERE 1=1 ";

            List<Object> params = new ArrayList<>();
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                sql += "AND s.created_at BETWEEN ? AND ? ";
                params.add(startDate + " 00:00:00");
                params.add(endDate + " 23:59:59");
            }

            sql += "GROUP BY r.id, r.room_name, b.building_name, r.room_number, r.seat_count";

            List<Map<String, Object>> rawResult = jdbcTemplate.queryForList(sql, params.toArray());
            List<Map<String, Object>> result = new ArrayList<>();

            for (Map<String, Object> row : rawResult) {
                Map<String, Object> roomStats = new HashMap<>();
                roomStats.put("roomId", row.get("room_id"));
                roomStats.put("roomName", row.get("room_name") != null ? row.get("room_name") : "");
                roomStats.put("buildingName", row.get("building_name") != null ? row.get("building_name") : "");
                roomStats.put("roomNumber", row.get("room_number") != null ? row.get("room_number") : "");
                roomStats.put("week", week);

                int scheduledCount = ((Number) row.get("scheduled_count")).intValue();
                int totalSlots = ((Number) row.get("total_slots")).intValue();

                roomStats.put("scheduledCount", scheduledCount);
                roomStats.put("freeCount", totalSlots - scheduledCount);

                double usageRate = totalSlots > 0 ? (double) scheduledCount / totalSlots * 100 : 0;
                roomStats.put("usageRate", Math.round(usageRate * 100.0) / 100.0);

                result.add(roomStats);
            }

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取每周课室使用汇总失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/roomUsageByBuilding")
    public Map<String, Object> getRoomUsageByBuilding(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取实验室使用人次统计请求开始");
        try {
            String sql = "SELECT b.building_name, r.id as room_id, r.room_name, " +
                         "r.room_number, " +
                         "(SELECT COUNT(*) FROM edu_schedule s WHERE s.room_id = r.id) as schedule_count, " +
                         "(SELECT COUNT(*) FROM lab_reservation lr WHERE lr.room_id = r.id AND lr.status = 'approved') as reservation_count " +
                         "FROM room r " +
                         "LEFT JOIN building b ON r.building_id = b.id";

            List<Map<String, Object>> rawResult = jdbcTemplate.queryForList(sql);
            Map<String, List<Map<String, Object>>> result = new HashMap<>();

            for (Map<String, Object> row : rawResult) {
                String building = row.get("building_name") != null ? row.get("building_name").toString() : "未分类";

                Map<String, Object> roomStats = new HashMap<>();
                roomStats.put("roomId", row.get("room_id"));
                roomStats.put("roomName", row.get("room_name") != null ? row.get("room_name") : "");
                roomStats.put("roomNumber", row.get("room_number") != null ? row.get("room_number") : "");
                roomStats.put("scheduleCount", ((Number) row.get("schedule_count")).intValue());
                roomStats.put("reservationCount", ((Number) row.get("reservation_count")).intValue());
                roomStats.put("totalUsage",
                    ((Number) row.get("schedule_count")).intValue() +
                    ((Number) row.get("reservation_count")).intValue());

                result.computeIfAbsent(building, k -> new ArrayList<>()).add(roomStats);
            }

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取实验室使用人次统计失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/usageByMajor")
    public Map<String, Object> getUsageByMajor(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取分专业统计请求开始");
        try {
            String sql = "SELECT m.name as major_name, COUNT(*) as count " +
                         "FROM edu_schedule s " +
                         "LEFT JOIN major m ON s.major_id = m.id " +
                         "WHERE 1=1 ";
            List<Object> params = new ArrayList<>();
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                sql += "AND s.created_at BETWEEN ? AND ? ";
                params.add(startDate + " 00:00:00");
                params.add(endDate + " 23:59:59");
            }
            sql += "GROUP BY m.name";

            List<Map<String, Object>> rawResult = jdbcTemplate.queryForList(sql, params.toArray());
            List<Map<String, Object>> result = new ArrayList<>();

            for (Map<String, Object> row : rawResult) {
                Map<String, Object> item = new HashMap<>();
                item.put("major", row.get("major_name") != null ? row.get("major_name") : "未知专业");
                item.put("hours", ((Number) row.get("count")).intValue());
                result.add(item);
            }

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取分专业统计失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/usageByCourse")
    public Map<String, Object> getUsageByCourse(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取分课程统计请求开始");
        try {
            String sql = "SELECT c.course_name, COUNT(*) as count " +
                         "FROM edu_schedule s " +
                         "LEFT JOIN course c ON s.course_id = c.id " +
                         "WHERE 1=1 ";
            List<Object> params = new ArrayList<>();
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                sql += "AND s.created_at BETWEEN ? AND ? ";
                params.add(startDate + " 00:00:00");
                params.add(endDate + " 23:59:59");
            }
            sql += "GROUP BY c.course_name";

            List<Map<String, Object>> rawResult = jdbcTemplate.queryForList(sql, params.toArray());
            List<Map<String, Object>> result = new ArrayList<>();

            for (Map<String, Object> row : rawResult) {
                Map<String, Object> item = new HashMap<>();
                item.put("course", row.get("course_name") != null ? row.get("course_name") : "未知课程");
                item.put("hours", ((Number) row.get("count")).intValue());
                result.add(item);
            }

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取分课程统计失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/reservationStatistics")
    public Map<String, Object> getReservationStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取预约使用统计请求开始");
        try {
            QueryWrapper<LabReservation> query = new QueryWrapper<>();
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                query.between("apply_date", startDate + " 00:00:00", endDate + " 23:59:59");
            }
            List<LabReservation> reservations = labReservationMapper.selectList(query);

            Map<String, Map<String, Object>> categoryStats = new HashMap<>();
            for (LabReservation reservation : reservations) {
                String category = reservation.getProjectCategory() != null ? reservation.getProjectCategory() : "其他";

                categoryStats.computeIfAbsent(category, k -> {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("count", 0);
                    stats.put("totalDuration", 0);
                    return stats;
                });

                Map<String, Object> stats = categoryStats.get(category);
                stats.put("count", (Integer) stats.get("count") + 1);
                Integer duration = reservation.getEstimatedDuration() != null ? reservation.getEstimatedDuration() : 0;
                stats.put("totalDuration", (Integer) stats.get("totalDuration") + duration);
            }

            return Map.of("code", 200, "data", categoryStats);
        } catch (Exception e) {
            logger.error("获取预约使用统计失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/usageRecordCompletionRate")
    public Map<String, Object> getUsageRecordCompletionRate(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取使用登记完成率请求开始");
        try {
            QueryWrapper<UsageRecord> completedQuery = new QueryWrapper<>();
            completedQuery.eq("status", "completed");
            QueryWrapper<UsageRecord> pendingQuery = new QueryWrapper<>();
            pendingQuery.eq("status", "pending");
            QueryWrapper<UsageRecord> overdueQuery = new QueryWrapper<>();
            overdueQuery.eq("status", "overdue");

            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                completedQuery.between("use_date", startDate, endDate);
                pendingQuery.between("use_date", startDate, endDate);
                overdueQuery.between("use_date", startDate, endDate);
            }

            long completedCountLong = usageRecordMapper.selectCount(completedQuery);
            int completedCount = (int) completedCountLong;
            long pendingCountLong = usageRecordMapper.selectCount(pendingQuery);
            int pendingCount = (int) pendingCountLong;
            long overdueCountLong = usageRecordMapper.selectCount(overdueQuery);
            int overdueCount = (int) overdueCountLong;

            int total = completedCount + pendingCount + overdueCount;
            double completionRate = total > 0 ? (double) completedCount / total * 100 : 0;

            Map<String, Object> result = new HashMap<>();
            result.put("completedCount", completedCount);
            result.put("pendingCount", pendingCount);
            result.put("overdueCount", overdueCount);
            result.put("total", total);
            result.put("completionRate", Math.round(completionRate * 100.0) / 100.0);

            QueryWrapper<UsageRecord> allQuery = new QueryWrapper<>();
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                allQuery.between("use_date", startDate, endDate);
            }
            List<UsageRecord> records = usageRecordMapper.selectList(allQuery);
            Map<String, Map<String, Integer>> deptStats = new HashMap<>();

            for (UsageRecord record : records) {
                String dept = record.getDepartment() != null ? record.getDepartment() : "未指定";
                deptStats.computeIfAbsent(dept, k -> {
                    Map<String, Integer> stats = new HashMap<>();
                    stats.put("completed", 0);
                    stats.put("pending", 0);
                    stats.put("overdue", 0);
                    return stats;
                });

                Map<String, Integer> stats = deptStats.get(dept);
                if ("completed".equals(record.getStatus())) {
                    stats.put("completed", stats.get("completed") + 1);
                } else if ("pending".equals(record.getStatus())) {
                    stats.put("pending", stats.get("pending") + 1);
                } else if ("overdue".equals(record.getStatus())) {
                    stats.put("overdue", stats.get("overdue") + 1);
                }
            }
            result.put("byDepartment", deptStats);

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取使用登记完成率失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/realTimeOccupancy")
    public Map<String, Object> getRealTimeOccupancy(@RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取实时占用状态请求开始");
        try {
            Calendar now = Calendar.getInstance();
            int weekday = now.get(Calendar.DAY_OF_WEEK) - 1;
            if (weekday == 0) weekday = 7;

            String sql = "SELECT r.id as room_id, r.room_name, b.building_name, " +
                         "r.room_number, " +
                         "CASE WHEN s.id IS NOT NULL THEN true ELSE false END as occupied, " +
                         "COALESCE(u.name, '') as occupant, " +
                         "COALESCE(c.course_name, '') as course " +
                         "FROM room r " +
                         "LEFT JOIN building b ON r.building_id = b.id " +
                         "LEFT JOIN edu_schedule s ON r.id = s.room_id AND s.weekday = ? " +
                         "LEFT JOIN user u ON s.teacher_id = u.id " +
                         "LEFT JOIN course c ON s.course_id = c.id";

            List<Map<String, Object>> rawResult = jdbcTemplate.queryForList(sql, weekday);
            List<Map<String, Object>> result = new ArrayList<>();

            for (Map<String, Object> row : rawResult) {
                Map<String, Object> roomStatus = new HashMap<>();
                roomStatus.put("roomId", row.get("room_id"));
                roomStatus.put("roomName", row.get("room_name") != null ? row.get("room_name") : "");
                roomStatus.put("buildingName", row.get("building_name") != null ? row.get("building_name") : "");
                roomStatus.put("roomNumber", row.get("room_number") != null ? row.get("room_number") : "");
                roomStatus.put("occupied", row.get("occupied"));
                roomStatus.put("occupant", row.get("occupant"));
                roomStatus.put("course", row.get("course"));
                result.add(roomStatus);
            }

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取实时占用状态失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/categoryRatio")
    public Map<String, Object> getCategoryRatio(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取分类占比请求开始");
        try {
            long scheduleCountLong = scheduleMapper.selectCount(null);
            int scheduleCount = (int) scheduleCountLong;

            QueryWrapper<LabReservation> reservationQuery = new QueryWrapper<>();
            reservationQuery.eq("status", "approved");
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                reservationQuery.between("apply_date", startDate + " 00:00:00", endDate + " 23:59:59");
            }
            long reservationCountLong = labReservationMapper.selectCount(reservationQuery);
            int reservationCount = (int) reservationCountLong;

            QueryWrapper<TeachingApplication> teachingQuery = new QueryWrapper<>();
            teachingQuery.eq("status", "approved");
            if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                teachingQuery.between("apply_date", startDate + " 00:00:00", endDate + " 23:59:59");
            }
            long teachingCountLong = teachingApplicationMapper.selectCount(teachingQuery);
            int teachingCount = (int) teachingCountLong;

            int total = scheduleCount + reservationCount + teachingCount;

            List<Map<String, Object>> result = new ArrayList<>();
            result.add(Map.of("name", "集中排课", "value", scheduleCount, "ratio", total > 0 ? Math.round((double) scheduleCount / total * 10000.0) / 100.0 : 0));
            result.add(Map.of("name", "预约", "value", reservationCount, "ratio", total > 0 ? Math.round((double) reservationCount / total * 10000.0) / 100.0 : 0));
            result.add(Map.of("name", "授课申请", "value", teachingCount, "ratio", total > 0 ? Math.round((double) teachingCount / total * 10000.0) / 100.0 : 0));

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取分类占比失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/weeklyUsageTrend")
    public Map<String, Object> getWeeklyUsageTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取使用率趋势请求开始");
        try {
            List<Map<String, Object>> result = new ArrayList<>();

            Calendar cal = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            for (int i = 6; i >= 0; i--) {
                Calendar weekEnd = (Calendar) cal.clone();
                weekEnd.add(Calendar.DATE, -i * 7);
                Calendar weekStart = (Calendar) weekEnd.clone();
                weekStart.add(Calendar.DATE, -6);

                int weekOfYear = weekStart.get(Calendar.WEEK_OF_YEAR);
                int year = weekStart.get(Calendar.YEAR);

                String monday = sdf.format(weekStart.getTime());
                String sunday = sdf.format(weekEnd.getTime());

                String sql = "SELECT COUNT(DISTINCT s.room_id) as used_rooms, " +
                             "(SELECT COUNT(*) FROM room) as total_rooms " +
                             "FROM edu_schedule s " +
                             "WHERE s.created_at BETWEEN ? AND ?";
                List<Object> sqlParams = new ArrayList<>();
                sqlParams.add(monday + " 00:00:00");
                sqlParams.add(sunday + " 23:59:59");

                List<Map<String, Object>> weekResult = jdbcTemplate.queryForList(sql, sqlParams.toArray());

                Map<String, Object> weekData = new HashMap<>();
                weekData.put("week", year + "-W" + String.format("%02d", weekOfYear));

                if (!weekResult.isEmpty() && weekResult.get(0).get("total_rooms") != null) {
                    Map<String, Object> row = weekResult.get(0);
                    int usedRooms = row.get("used_rooms") != null ? ((Number) row.get("used_rooms")).intValue() : 0;
                    int totalRooms = ((Number) row.get("total_rooms")).intValue();
                    int usageRate = totalRooms > 0 ? (int) Math.round((double) usedRooms / totalRooms * 100) : 0;
                    weekData.put("usageCount", usedRooms);
                    weekData.put("usageRate", usageRate);
                } else {
                    weekData.put("usageCount", 0);
                    weekData.put("usageRate", 0);
                }

                result.add(weekData);
            }

            return Map.of("code", 200, "data", result);
        } catch (Exception e) {
            logger.error("获取使用率趋势失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/abnormalAlerts")
    public Map<String, Object> getAbnormalAlerts(@RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取异常提醒请求开始");
        try {
            List<Map<String, Object>> alerts = new ArrayList<>();

            QueryWrapper<UsageRecord> overdueQuery = new QueryWrapper<>();
            overdueQuery.eq("status", "overdue");
            List<UsageRecord> overdueRecords = usageRecordMapper.selectList(overdueQuery);

            for (UsageRecord record : overdueRecords) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("type", "overdue");
                alert.put("title", "逾期未登记");
                alert.put("content", record.getRoomName() + " - " + record.getCourseOrProjectName());
                alert.put("filler", record.getFillerName());
                alerts.add(alert);
            }

            return Map.of("code", 200, "data", alerts);
        } catch (Exception e) {
            logger.error("获取异常提醒失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }

    @GetMapping("/dailyScheduleOverview")
    public Map<String, Object> getDailyScheduleOverview(@RequestParam(required = false) Integer roleId) {
        if (roleId == null) {
            return Map.of("code", 403, "msg", "未登录");
        }
        Role role = roleService.getById(roleId);
        if (role == null || !"SuperAdmin".equals(role.getCode())) {
            return Map.of("code", 403, "msg", "无权限访问，仅管理员可用");
        }

        logger.info("获取当日排课概览请求开始");
        try {
            Calendar now = Calendar.getInstance();
            int weekday = now.get(Calendar.DAY_OF_WEEK) - 1;
            if (weekday == 0) weekday = 7;

            String sql = "SELECT b.building_name, " +
                         "COUNT(DISTINCT r.id) as total_rooms, " +
                         "COUNT(DISTINCT CASE WHEN s.id IS NOT NULL THEN r.id END) as used_rooms " +
                         "FROM room r " +
                         "LEFT JOIN building b ON r.building_id = b.id " +
                         "LEFT JOIN edu_schedule s ON r.id = s.room_id AND s.weekday = ? " +
                         "GROUP BY b.building_name";

            List<Map<String, Object>> rawResult = jdbcTemplate.queryForList(sql, weekday);
            Map<String, Map<String, Object>> buildingData = new HashMap<>();

            for (Map<String, Object> row : rawResult) {
                String building = row.get("building_name") != null ? row.get("building_name").toString() : "未分类";

                int totalRooms = ((Number) row.get("total_rooms")).intValue();
                int usedRooms = row.get("used_rooms") != null ? ((Number) row.get("used_rooms")).intValue() : 0;
                double usageRate = totalRooms > 0 ? Math.round((double) usedRooms / totalRooms * 10000.0) / 100.0 : 0;

                Map<String, Object> data = new HashMap<>();
                data.put("totalRooms", totalRooms);
                data.put("usedRooms", usedRooms);
                data.put("usageRate", usageRate);

                buildingData.put(building, data);
            }

            return Map.of("code", 200, "data", buildingData);
        } catch (Exception e) {
            logger.error("获取当日排课概览失败", e);
            return Map.of("code", 500, "msg", "获取失败", "error", e.getMessage());
        }
    }
}
