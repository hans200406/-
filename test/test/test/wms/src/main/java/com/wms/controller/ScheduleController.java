package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.wms.entity.Building;
import com.wms.entity.LabReservation;
import com.wms.entity.Room;
import com.wms.entity.Schedule;
import com.wms.entity.TeachingApplication;
import com.wms.mapper.BuildingMapper;
import com.wms.mapper.LabReservationMapper;
import com.wms.mapper.RoomMapper;
import com.wms.mapper.SectionMapper;
import com.wms.mapper.TeachingApplicationMapper;
import com.wms.service.ScheduleService;
import com.wms.util.OperationLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String today) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("pageNum", String.valueOf(pageNum));
            params.put("pageSize", String.valueOf(pageSize));
            if (teacherId != null) {
                params.put("teacherId", teacherId);
            }
            
            // 如果是查询今日课程
            if ("true".equals(today)) {
                Calendar calendar = Calendar.getInstance();
                int weekday = calendar.get(Calendar.DAY_OF_WEEK);
                if (weekday == Calendar.SUNDAY) {
                    weekday = 7;
                } else {
                    weekday = weekday - 1;
                }
                params.put("weekday", String.valueOf(weekday));
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                params.put("today", sdf.format(new Date()));
            }
            
            IPage<Schedule> page = scheduleService.search(params);
            
            List<Map<String, Object>> records = new ArrayList<>();
            for (Schedule schedule : page.getRecords()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", schedule.getId());
                record.put("courseName", schedule.getCourseName());
                record.put("classroom", schedule.getRoomNumber());
                record.put("startTime", schedule.getSectionName());
                record.put("endTime", "");
                record.put("date", "true".equals(today) ? new SimpleDateFormat("yyyy-MM-dd").format(new Date()) : "");
                record.put("teacherName", schedule.getTeacherName());
                record.put("teacherId", schedule.getTeacherId());
                records.add(record);
            }
            
            result.put("code", 0);
            result.put("msg", "success");
            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("pageNum", pageNum);
            data.put("pageSize", pageSize);
            data.put("total", page.getTotal());
            data.put("pages", page.getPages());
            result.put("data", data);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取课程列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    
    @GetMapping("/testRoom")
    public Map<String, Object> testRoomQuery(@RequestParam Long roomId, @RequestParam Long semesterId) {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("测试查询: roomId=" + roomId + ", semesterId=" + semesterId);
            
            // 直接使用JDBC查询
            String sql = "SELECT COUNT(*) FROM edu_schedule WHERE room_id = ? AND semester_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roomId, semesterId);
            result.put("count", count);
            result.put("message", "查询成功");
            
            // 查询所有room_id值用于调试
            List<Map<String, Object>> rooms = jdbcTemplate.queryForList("SELECT DISTINCT room_id FROM edu_schedule WHERE semester_id = ?", semesterId);
            result.put("availableRoomIds", rooms);
            
            // 测试使用Mapper查询
            Map<String, Object> params = new HashMap<>();
            params.put("pageNum", 1);
            params.put("pageSize", 20);
            params.put("semesterId", semesterId);
            params.put("roomId", roomId);
            
            System.out.println("测试Mapper查询，params: " + params);
            IPage<Schedule> page = scheduleService.search(params);
            result.put("mapperCount", page.getRecords().size());
            result.put("mapperTotal", page.getTotal());
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private OperationLogUtil operationLogUtil;
    
    @Autowired
    private LabReservationMapper labReservationMapper;
    
    @Autowired
    private SectionMapper sectionMapper;
    
    @Autowired
    private TeachingApplicationMapper teachingApplicationMapper;
    
    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private BuildingMapper buildingMapper;

    @GetMapping("/search")
    public Map<String, Object> search(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) String weekRange,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String teacherName,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String scheduleType,
            @RequestParam(required = false) Integer weekday,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false, defaultValue = "true") Boolean includeReservations) {

        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        params.put("semesterId", semesterId);
        params.put("weekRange", weekRange);
        params.put("buildingId", buildingId);
        params.put("roomId", roomId);
        params.put("majorId", majorId);
        params.put("classId", classId);
        params.put("teacherId", teacherId);
        params.put("teacherName", teacherName);
        params.put("courseId", courseId);
        params.put("scheduleType", scheduleType);
        params.put("weekday", weekday);
        params.put("sectionId", sectionId);

        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> allRecords = new ArrayList<>();
            System.out.println("========== ScheduleController.search 测试标记 ==========");
            System.out.println("接收到的参数: semesterId=" + semesterId + ", buildingId=" + buildingId + ", roomId=" + roomId + ", scheduleType=" + scheduleType);
            System.out.println("params中的值: " + params);
            
            // 预先查询所有节次信息（供预约记录和授课申请记录使用）
            var sectionList = sectionMapper.selectList(null);
            // 将 key 转换为 Long 类型，以兼容 LabReservation 中的 Long 类型 sectionId
            var sectionMap = sectionList.stream()
                .collect(Collectors.toMap(s -> Long.valueOf(s.getId()), s -> s.getName()));
            
            // 查询排课记录 - 始终执行，不进行条件判断
            try {
                System.out.println("调用scheduleService.search前，params中的roomId: " + params.get("roomId") + ", 类型: " + (params.get("roomId") != null ? params.get("roomId").getClass() : "null"));
                IPage<Schedule> page = scheduleService.search(params);
                System.out.println("scheduleService.search返回记录数: " + page.getRecords().size() + ", 总数: " + page.getTotal());
                List<Map<String, Object>> scheduleRecords = page.getRecords().stream().map(schedule -> {
                    Map<String, Object> record = new HashMap<>();
                    record.put("id", schedule.getId());
                    record.put("courseName", schedule.getCourseName());
                    record.put("className", schedule.getClassName());
                    record.put("teacherName", schedule.getTeacherName());
                    record.put("roomNumber", schedule.getRoomNumber());
                    record.put("buildingName", schedule.getBuildingName());
                    record.put("semesterName", schedule.getSemesterName());
                    record.put("weekRange", schedule.getWeekRange());
                    record.put("weekday", schedule.getWeekday());
                    record.put("sectionName", schedule.getSectionName());
                    record.put("scheduleType", schedule.getScheduleType());
                    record.put("status", "centralized");
                    record.put("semesterId", schedule.getSemesterId());
                    record.put("sectionId", schedule.getSectionId());
                    record.put("roomId", schedule.getRoomId());
                    record.put("buildingId", schedule.getBuildingId());
                    record.put("type", "schedule");
                    return record;
                }).collect(Collectors.toList());
                allRecords.addAll(scheduleRecords);
                System.out.println("集中排课记录数: " + scheduleRecords.size());
            } catch (Exception e) {
                // 排课查询失败时继续执行，只查询预约记录
                System.out.println("集中排课查询异常: " + e.getMessage());
            }
            
            // 查询预约记录
            if (includeReservations && (scheduleType == null || scheduleType.isEmpty() || "reservation".equals(scheduleType))) {
                try {
                    var wrapper = Wrappers.<LabReservation>lambdaQuery();
                    if (semesterId != null) {
                        wrapper.eq(LabReservation::getSemesterId, semesterId);
                    }
                    if (teacherId != null) {
                        wrapper.eq(LabReservation::getApplicantId, teacherId.intValue());
                    }
                    if (buildingId != null) {
                        wrapper.eq(LabReservation::getBuildingId, buildingId);
                    }
                    if (roomId != null) {
                        wrapper.eq(LabReservation::getRoomId, roomId);
                    }
                    if (weekday != null) {
                        wrapper.eq(LabReservation::getWeekday, weekday);
                    }
                    if (sectionId != null) {
                        wrapper.eq(LabReservation::getSectionId, sectionId);
                    }
                    // 只显示未取消的预约
                    wrapper.notIn(LabReservation::getStatus, "cancelled", "rejected");
                    wrapper.orderByDesc(LabReservation::getApplyDate);
                    List<LabReservation> reservations = labReservationMapper.selectList(wrapper);
                    System.out.println("预约记录数: " + reservations.size());
                    

                    allRecords.addAll(reservations.stream().map(reservation -> {
                        Map<String, Object> record = new HashMap<>();
                        record.put("id", reservation.getId());
                        record.put("courseName", reservation.getProjectName());
                        record.put("className", reservation.getParticipantClass());
                        record.put("teacherName", reservation.getApplicantName());
                        record.put("roomNumber", reservation.getRoomNumber());
                        record.put("buildingName", reservation.getBuildingName());
                        record.put("semesterName", "");
                        Integer week = reservation.getWeek() != null && reservation.getWeek() > 0 ?
                            reservation.getWeek() : 1;
                        record.put("weekRange", String.valueOf(week));
                        record.put("weekday", reservation.getWeekday());
                        if (reservation.getSectionId() != null && sectionMap.containsKey(reservation.getSectionId())) {
                            record.put("sectionName", sectionMap.get(reservation.getSectionId()));
                        } else {
                            record.put("sectionName", "");
                        }
                        record.put("scheduleType", "reservation");
                        String status = "pending-reservation";
                        if ("approved".equals(reservation.getStatus())) {
                            status = "approved-reservation";
                        } else if ("cancelled".equals(reservation.getStatus())) {
                            status = "cancelled";
                        } else if ("rejected".equals(reservation.getStatus())) {
                            status = "cancelled";
                        }
                        record.put("status", status);
                        record.put("semesterId", reservation.getSemesterId());
                        record.put("sectionId", reservation.getSectionId());
                        record.put("roomId", reservation.getRoomId());
                        record.put("buildingId", reservation.getBuildingId());
                        record.put("projectCategory", reservation.getProjectCategory());
                        record.put("projectManager", reservation.getProjectManager());
                        record.put("managerPhone", reservation.getManagerPhone());
                        record.put("applicantPhone", reservation.getApplicantPhone());
                        record.put("type", "reservation");
                        record.put("reservationId", reservation.getId());
                        return record;
                    }).collect(Collectors.toList()));
                } catch (Exception e) {
                    // 预约记录查询失败时继续执行，只查询授课申请记录
                }
            }
            
            // 查询授课申请记录
            if (scheduleType == null || scheduleType.isEmpty() || "teachingApply".equals(scheduleType)) {
                try {
                var teachingWrapper = Wrappers.<TeachingApplication>lambdaQuery();
                teachingWrapper.eq(TeachingApplication::getStatus, "approved");
                if (semesterId != null) {
                    teachingWrapper.eq(TeachingApplication::getSemesterId, semesterId);
                }
                if (roomId != null) {
                    teachingWrapper.eq(TeachingApplication::getExpectedRoomId, roomId);
                }
                if (teacherId != null) {
                    teachingWrapper.eq(TeachingApplication::getTeacherId, teacherId);
                }
                teachingWrapper.orderByDesc(TeachingApplication::getApplyDate);
                List<TeachingApplication> teachingApplications = teachingApplicationMapper.selectList(teachingWrapper);
                System.out.println("授课申请记录数: " + teachingApplications.size());
                

                // 预先查询所有房间和楼宇信息
                var roomList = roomMapper.selectList(null);
                var roomMap = roomList.stream()
                    .collect(Collectors.toMap(r -> Long.valueOf(r.getId()), r -> r));

                var buildingList = buildingMapper.selectList(null);
                var buildingMap = buildingList.stream()
                    .collect(Collectors.toMap(b -> b.getId(), b -> b.getBuildingName()));

                allRecords.addAll(teachingApplications.stream().map(application -> {
                    Map<String, Object> record = new HashMap<>();
                    record.put("id", application.getId());
                    record.put("courseName", application.getCourseName());
                    record.put("className", application.getClassName());
                    record.put("teacherName", application.getTeacherName());

                    String roomNumber = application.getExpectedRoomName();
                    String buildingName = "";
                    if (application.getExpectedRoomId() != null && roomMap.containsKey(application.getExpectedRoomId())) {
                        Room room = roomMap.get(application.getExpectedRoomId());
                        roomNumber = room.getRoomNumber() != null ? room.getRoomNumber() : room.getRoomName();
                        if (room.getBuildingId() != null && buildingMap.containsKey(room.getBuildingId())) {
                            buildingName = String.valueOf(buildingMap.get(room.getBuildingId()));
                        }
                    }
                    if (roomNumber == null || roomNumber.isEmpty()) {
                        roomNumber = "未分配";
                    }
                    if (buildingName == null || buildingName.isEmpty()) {
                        buildingName = "未分配";
                    }
                    record.put("roomNumber", roomNumber);
                    record.put("buildingName", buildingName);

                    record.put("semesterName", "");
                    record.put("weekRange", application.getWeeks());
                    record.put("weekday", application.getWeekday());

                    String sectionName = application.getSectionName();
                    if (application.getSectionId() != null) {
                        Long sectionIdLong = Long.valueOf(application.getSectionId());
                        if (sectionMap.containsKey(sectionIdLong)) {
                            sectionName = sectionMap.get(sectionIdLong);
                        }
                    }
                    record.put("sectionName", sectionName);

                    record.put("scheduleType", "teachingApply");
                    String status = "pending-teaching";
                    if ("approved".equals(application.getStatus())) {
                        status = "approved-teaching";
                    }
                    record.put("status", status);
                    record.put("semesterId", application.getSemesterId());
                    record.put("sectionId", application.getSectionId());
                    record.put("roomId", application.getExpectedRoomId());
                    record.put("buildingId", null);
                    record.put("type", "teachingApplication");
                    record.put("teachingApplicationId", application.getId());
                    return record;
                }).collect(Collectors.toList()));
                } catch (Exception e) {
                    System.out.println("授课申请记录查询失败，继续查询其他记录: " + e.getMessage());
                }
            }
            
            // 合并后分页
            int total = allRecords.size();
            System.out.println("总记录数: " + total);
            System.out.println("排课类型筛选条件: " + scheduleType);
            int fromIndex = (pageNum - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<Map<String, Object>> pageList = fromIndex < toIndex ? 
                allRecords.subList(fromIndex, toIndex) : new ArrayList<>();
            System.out.println("返回分页记录数: " + pageList.size());
            
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", Map.of(
                    "list", pageList,
                    "pageNum", pageNum,
                    "pageSize", pageSize,
                    "total", total,
                    "pages", (int) Math.ceil((double) total / pageSize)
            ));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "搜索失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Schedule schedule = scheduleService.getById(id);
        if (schedule != null) {
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", schedule);
        } else {
            result.put("code", 500);
            result.put("msg", "排课信息不存在");
        }
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Schedule schedule) {
        Map<String, Object> result = new HashMap<>();
        try {
            scheduleService.add(schedule);
            result.put("code", 0);
            result.put("msg", "新增成功");
            result.put("data", schedule);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "新增失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Schedule schedule, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            scheduleService.update(schedule);
            operationLogUtil.log("集中排课", "修改排课", "admin", request);
            result.put("code", 0);
            result.put("msg", "更新成功");
            result.put("data", schedule);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = scheduleService.delete(id);
            if (success) {
                operationLogUtil.log("集中排课", "删除排课", "admin", request);
                result.put("code", 0);
                result.put("msg", "删除成功");
            } else {
                result.put("code", 500);
                result.put("msg", "删除失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/init")
    public Map<String, Object> initTable() {
        Map<String, Object> result = new HashMap<>();
        try {
            String createTableSql = "CREATE TABLE IF NOT EXISTS edu_schedule (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                    "semester_id BIGINT COMMENT '学期ID'," +
                    "week_range VARCHAR(50) COMMENT '教学周范围'," +
                    "weekday INT COMMENT '星期(1-7)'," +
                    "section_id BIGINT COMMENT '节次ID'," +
                    "building_id BIGINT COMMENT '楼宇ID'," +
                    "room_id BIGINT COMMENT '房间ID'," +
                    "major_id BIGINT COMMENT '专业ID'," +
                    "class_id BIGINT COMMENT '班级ID'," +
                    "teacher_id BIGINT COMMENT '教师ID'," +
                    "course_id BIGINT COMMENT '课程ID'," +
                    "schedule_type VARCHAR(50) COMMENT '排课类型(centralized/reservation/teachingApply)'," +
                    "status VARCHAR(50) COMMENT '状态'," +
                    "remark VARCHAR(500) COMMENT '备注'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='排课表'";
            jdbcTemplate.execute(createTableSql);
            
            result.put("code", 0);
            result.put("msg", "表初始化成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "表初始化失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 小程序发布课程接口
     * 接收小程序表单数据，映射到 Schedule 实体字段
     */
    @PostMapping("/addCourse")
    public Map<String, Object> addCourse(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Schedule schedule = new Schedule();

            // 映射教师
            if (params.get("teacherId") != null) {
                schedule.setTeacherId(Long.parseLong(params.get("teacherId").toString()));
            }

            // 课程名称存入 remark（Schedule 表没有 courseName 列）
            if (params.get("courseName") != null) {
                schedule.setRemark(params.get("courseName").toString());
            }

            // 解析日期 -> weekday (1=周一 ... 7=周日)
            if (params.get("date") != null) {
                String dateStr = params.get("date").toString();
                try {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                    java.util.Date date = sdf.parse(dateStr);
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.setTime(date);
                    int wd = cal.get(java.util.Calendar.DAY_OF_WEEK); // 1=周日, 2=周一...
                    schedule.setWeekday(wd == 1 ? 7 : wd - 1); // 转为 1-7 (周一到周日)
                } catch (Exception ignored) {}
            }

            // 上课地点 -> 尝试匹配 room（简化处理，存默认值）
            if (params.get("classroom") != null && !params.get("classroom").toString().isEmpty()) {
                schedule.setRemark((schedule.getRemark() != null ? schedule.getRemark() : "")
                        + " | 地点:" + params.get("classroom").toString());
            }

            // 时间信息 -> 存入 remark
            StringBuilder timeInfo = new StringBuilder();
            if (params.get("startTime") != null) {
                timeInfo.append(params.get("startTime").toString());
            }
            if (params.get("endTime") != null) {
                timeInfo.append("-").append(params.get("endTime").toString());
            }
            if (timeInfo.length() > 0) {
                schedule.setRemark(schedule.getRemark() != null ? schedule.getRemark() + " | " + timeInfo : timeInfo.toString());
            }

            // 描述信息
            if (params.get("description") != null && !params.get("description").toString().isEmpty()) {
                String currentRemark = schedule.getRemark() != null ? schedule.getRemark() : "";
                schedule.setRemark(currentRemark.isEmpty() ? params.get("description").toString()
                        : currentRemark + " | " + params.get("description").toString());
            }

            // 默认值
            schedule.setScheduleType("teachingApply");
            schedule.setStatus("centralized");
            schedule.setWeekRange("1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16");

            scheduleService.add(schedule);

            result.put("code", 0);
            result.put("msg", "发布成功");
            result.put("data", schedule);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @GetMapping("/tasks")
    public Map<String, Object> getTasks(
            @RequestParam Long semesterId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String taskType) {
        
        Map<String, Object> params = new HashMap<>();
        params.put("semesterId", semesterId);
        params.put("departmentId", departmentId);
        params.put("teacherId", teacherId);
        params.put("courseId", courseId);
        params.put("taskType", taskType);
        
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", scheduleService.getTasks(params));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取任务列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/availableLabs")
    public Map<String, Object> getAvailableLabs(
            @RequestParam Long semesterId,
            @RequestParam String weekdays,
            @RequestParam String sections,
            @RequestParam String weeks,
            @RequestParam(defaultValue = "all") String weekType) {
        
        Map<String, Object> params = new HashMap<>();
        params.put("semesterId", semesterId);
        params.put("weekdays", weekdays);
        params.put("sections", sections);
        params.put("weeks", weeks);
        params.put("weekType", weekType);
        
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", scheduleService.getAvailableLabs(params));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取可用实验室失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/checkConflict")
    public Map<String, Object> checkConflict(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", scheduleService.checkConflict(params));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "冲突检测失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/batchAdd")
    public Map<String, Object> batchAdd(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 调试：打印接收到的参数
            System.out.println("========== batchAdd 接口接收到的参数 ==========");
            System.out.println("params: " + params);
            System.out.println("tasks 参数: " + params.get("tasks"));
            System.out.println("taskIds 参数: " + params.get("taskIds"));
            
            // 获取当前最大的排课ID
            Long maxScheduleIdBefore = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(id), 0) FROM edu_schedule", Long.class);
            
            scheduleService.batchAdd(params);
            
            // 获取新增的排课记录ID
            Long maxScheduleIdAfter = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(id), 0) FROM edu_schedule", Long.class);
            
            List<Long> newScheduleIds = new ArrayList<>();
            if (maxScheduleIdAfter > maxScheduleIdBefore) {
                for (Long id = maxScheduleIdBefore + 1; id <= maxScheduleIdAfter; id++) {
                    newScheduleIds.add(id);
                }
            }
            
            result.put("code", 0);
            result.put("msg", "排课成功");
            result.put("newScheduleIds", newScheduleIds);
            
            // 返回调试信息
            Map<String, Object> debugInfo = new HashMap<>();
            debugInfo.put("receivedTasks", params.get("tasks"));
            debugInfo.put("receivedTaskIds", params.get("taskIds"));
            debugInfo.put("newScheduleIds", newScheduleIds);
            
            // 查询最新插入的排课记录验证
            List<Schedule> latestSchedules = scheduleService.search(new HashMap<>()).getRecords();
            if (!latestSchedules.isEmpty()) {
                Schedule lastSchedule = latestSchedules.get(latestSchedules.size() - 1);
                debugInfo.put("lastSchedule", Map.of(
                    "teacherId", lastSchedule.getTeacherId(),
                    "classId", lastSchedule.getClassId(),
                    "courseId", lastSchedule.getCourseId(),
                    "buildingId", lastSchedule.getBuildingId()
                ));
            }
            
            result.put("debug", debugInfo);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "排课失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    // ========== 学生管理接口 ==========

    @GetMapping("/students")
    public Map<String, Object> getStudents(@RequestParam Long scheduleId, @RequestParam(required = false) String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 确保关联表存在
            initCourseStudentTable();

            // 防护：如果传入的是路由参数 "schedule" 而非真实类型，尝试从数据库获取
            if (scheduleType != null && "schedule".equals(scheduleType)) {
                try {
                    List<Map<String, Object>> typeRows = jdbcTemplate.queryForList(
                        "SELECT schedule_type FROM edu_schedule WHERE id = ?", scheduleId);
                    if (!typeRows.isEmpty() && typeRows.get(0).get("schedule_type") != null) {
                        scheduleType = typeRows.get(0).get("schedule_type").toString();
                    } else {
                        scheduleType = null;  // 查不到就回退到兼容模式
                    }
                } catch (Exception e) {
                    scheduleType = null;
                }
            }

            String sql;
            Object[] params;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                // 精确匹配 type:id 格式，防止不同类型课程ID相同时串数据
                sql = "SELECT cs.id, cs.student_id as studentId, u.no, u.name as studentName, " +
                        "cs.created_at as addTime " +
                        "FROM course_student cs " +
                        "LEFT JOIN user u ON cs.student_id = u.id " +
                        "WHERE cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                        "OR cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?) " +
                        "OR cs.schedule_ids LIKE CONCAT(?, ':', ?, ',%') " +
                        "OR cs.schedule_ids LIKE CONCAT(?, ':', ?) " +
                        "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                        "OR cs.schedule_ids = ? " +
                        "ORDER BY cs.created_at DESC";
                params = new Object[]{
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleId, scheduleId
                };
            } else {
                // 兼容旧格式：type:id 和纯数字ID
                sql = "SELECT cs.id, cs.student_id as studentId, u.no, u.name as studentName, " +
                        "cs.created_at as addTime " +
                        "FROM course_student cs " +
                        "LEFT JOIN user u ON cs.student_id = u.id " +
                        "WHERE cs.schedule_ids LIKE CONCAT('%:', ?, ',%') " +
                        "OR cs.schedule_ids LIKE CONCAT('%:', ?) " +
                        "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                        "OR cs.schedule_ids = ? " +
                        "ORDER BY cs.created_at DESC";
                params = new Object[]{scheduleId, scheduleId, scheduleId, scheduleId};
            }
            List<Map<String, Object>> students = jdbcTemplate.queryForList(sql, params);

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", students);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取学生列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @GetMapping("/searchStudent")
    public Map<String, Object> searchStudent(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "3") Integer roleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 支持学号(no)和姓名(name)模糊搜索，角色为学生(roleId=3)
            String sql = "SELECT id, no, name FROM user WHERE role_id = ? AND " +
                    "(no LIKE ? OR name LIKE ?) AND (isvalid = 'Y' OR isvalid = '1') LIMIT 20";
            String likeParam = "%" + keyword + "%";
            List<Map<String, Object>> users = jdbcTemplate.queryForList(sql, roleId, likeParam, likeParam);

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", users);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "搜索失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/addStudent")
    public Map<String, Object> addStudent(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            initCourseStudentTable();

            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());
            Object stObj = params.get("scheduleType");
            String scheduleType = (stObj == null || stObj.toString().trim().isEmpty()) 
                ? "centralized" : stObj.toString().trim();
            // 防护：如果传入的是路由参数 "schedule" 而非真实类型，尝试从数据库获取
            if ("schedule".equals(scheduleType)) {
                try {
                    List<Map<String, Object>> typeRows = jdbcTemplate.queryForList(
                        "SELECT schedule_type FROM edu_schedule WHERE id = ?", scheduleId);
                    if (!typeRows.isEmpty() && typeRows.get(0).get("schedule_type") != null) {
                        scheduleType = typeRows.get(0).get("schedule_type").toString();
                    } else {
                        scheduleType = "centralized";
                    }
                } catch (Exception e) {
                    scheduleType = "centralized";
                }
            }

            // 用 type:id 格式存储，如 "centralized:5"
            String entry = scheduleType + ":" + scheduleId;

            // 查询该学生是否已有记录
            String querySql = "SELECT schedule_ids FROM course_student WHERE student_id = ?";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(querySql, studentId);

            if (rows.isEmpty()) {
                // 首次添加，直接插入新记录
                jdbcTemplate.update(
                    "INSERT INTO course_student (student_id, schedule_ids, created_at) VALUES (?, ?, NOW())",
                    studentId, entry);
            } else {
                // 已有记录，检查是否已在该课程中
                String existingIds = rows.get(0).get("schedule_ids") != null 
                    ? rows.get(0).get("schedule_ids").toString() : "";
                if (existingIds.isEmpty()) {
                    // schedule_ids 为空，直接设置
                    jdbcTemplate.update(
                        "UPDATE course_student SET schedule_ids = ?, updated_at = NOW() WHERE student_id = ?",
                        entry, studentId);
                } else {
                    java.util.List<String> idList = new java.util.ArrayList<>(
                        java.util.Arrays.asList(existingIds.split(",")));
                    if (idList.contains(entry)) {
                        result.put("code", 400);
                        result.put("msg", "该学生已在课程中");
                        return result;
                    }
                    // 追加课程条目
                    String newIds = existingIds + "," + entry;
                    jdbcTemplate.update(
                        "UPDATE course_student SET schedule_ids = ?, updated_at = NOW() WHERE student_id = ?",
                        newIds, studentId);
                }
            }

            result.put("code", 0);
            result.put("msg", "添加成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "添加失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/removeStudent")
    public Map<String, Object> removeStudent(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());
            Object stObj = params.get("scheduleType");
            String scheduleType = (stObj == null || stObj.toString().trim().isEmpty()) 
                ? "centralized" : stObj.toString().trim();
            // 防护：如果传入的是路由参数 "schedule" 而非真实类型，尝试从数据库获取
            if ("schedule".equals(scheduleType)) {
                try {
                    List<Map<String, Object>> typeRows = jdbcTemplate.queryForList(
                        "SELECT schedule_type FROM edu_schedule WHERE id = ?", scheduleId);
                    if (!typeRows.isEmpty() && typeRows.get(0).get("schedule_type") != null) {
                        scheduleType = typeRows.get(0).get("schedule_type").toString();
                    } else {
                        scheduleType = "centralized";
                    }
                } catch (Exception e) {
                    scheduleType = "centralized";
                }
            }

            String entry = scheduleType + ":" + scheduleId;

            String querySql = "SELECT schedule_ids FROM course_student WHERE student_id = ?";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(querySql, studentId);
            if (rows.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "该学生未加入任何课程");
                return result;
            }

            String existingIds = rows.get(0).get("schedule_ids") != null 
                ? rows.get(0).get("schedule_ids").toString() : "";
            if (existingIds.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "该学生未加入任何课程");
                return result;
            }
            java.util.List<String> idList = new java.util.ArrayList<>(java.util.Arrays.asList(existingIds.split(",")));
            idList.remove(entry);

            if (idList.isEmpty()) {
                // 没有剩余课程，删除记录
                jdbcTemplate.update("DELETE FROM course_student WHERE student_id = ?", studentId);
            } else {
                String newIds = String.join(",", idList);
                jdbcTemplate.update(
                    "UPDATE course_student SET schedule_ids = ?, updated_at = NOW() WHERE student_id = ?",
                    newIds, studentId);
            }

            result.put("code", 0);
            result.put("msg", "移除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "移除失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    private void initCourseStudentTable() {
        try {
            jdbcTemplate.execute(
                    "CREATE TABLE IF NOT EXISTS `course_student` (" +
                    "`id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                    "`student_id` BIGINT NOT NULL COMMENT '学生用户ID'," +
                    "`schedule_ids` TEXT COMMENT '课程ID列表，逗号分隔，如: 1,3,5,7'," +
                    "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                    "UNIQUE KEY `uk_student_id` (`student_id`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程学生管理表'");
        } catch (Exception ignored) {}
    }

    // ========== 学生端我的课程接口 ==========

    @GetMapping("/myCourses")
    public Map<String, Object> myCourses(@RequestParam Long studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            initCourseStudentTable();

            // 查询该学生的 schedule_ids
            String querySql = "SELECT schedule_ids FROM course_student WHERE student_id = ?";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(querySql, studentId);

            List<Map<String, Object>> courses = new ArrayList<>();
            if (!rows.isEmpty()) {
                String scheduleIds = (String) rows.get(0).get("schedule_ids");
                if (scheduleIds != null && !scheduleIds.isEmpty()) {
                    String[] entries = scheduleIds.split(",");
                    for (String entry : entries) {
                        entry = entry.trim();
                        if (entry.isEmpty()) continue;

                        // 解析 type:id 格式，兼容旧格式（纯数字ID）
                        String scheduleType;
                        Long scheduleId;
                        if (entry.contains(":")) {
                            String[] parts = entry.split(":", 2);
                            scheduleType = parts[0];
                            scheduleId = Long.parseLong(parts[1]);
                        } else {
                            // 旧数据兼容：纯数字视为集中排课
                            scheduleType = "centralized";
                            scheduleId = Long.parseLong(entry);
                        }

                        Map<String, Object> courseRow = queryCourseById(scheduleType, scheduleId);
                        if (courseRow != null) {
                            courses.add(courseRow);
                        }
                    }
                }
            }

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", courses);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取我的课程失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 根据 type 和 scheduleId 精确查询课程详情（供前端课程详情页使用）
     */
    @GetMapping("/courseDetail")
    public Map<String, Object> courseDetail(
            @RequestParam String type,
            @RequestParam Long scheduleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            String scheduleType;
            switch (type) {
                case "reservation":
                    scheduleType = "reservation";
                    break;
                case "teachingApplication":
                case "teachingApply":
                    scheduleType = "teachingApply";
                    break;
                case "experiment":
                    scheduleType = "experiment";
                    break;
                case "centralized":
                    scheduleType = "centralized";
                    break;
                default:
                    // 自动检测：依次查询三张表确定 scheduleType
                    try {
                        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                            "SELECT schedule_type FROM edu_schedule WHERE id = ?", scheduleId);
                        if (!rows.isEmpty() && rows.get(0).get("schedule_type") != null) {
                            scheduleType = rows.get(0).get("schedule_type").toString();
                        } else {
                            // 检查是否是预约
                            rows = jdbcTemplate.queryForList(
                                "SELECT id FROM lab_reservation WHERE id = ?", scheduleId);
                            if (!rows.isEmpty()) {
                                scheduleType = "reservation";
                            } else {
                                // 检查是否是教学申请
                                rows = jdbcTemplate.queryForList(
                                    "SELECT id FROM teaching_application WHERE id = ?", scheduleId);
                                if (!rows.isEmpty()) {
                                    scheduleType = "teachingApply";
                                } else {
                                    scheduleType = "centralized";
                                }
                            }
                        }
                    } catch (Exception e) {
                        scheduleType = "centralized";
                    }
                    break;
            }
            Map<String, Object> course = queryCourseById(scheduleType, scheduleId);
            if (course != null) {
                course.put("type", type);
                course.put("scheduleType", scheduleType);  // 显式设置，防止前端取不到回退到路由参数
                result.put("code", 0);
                result.put("msg", "success");
                result.put("data", course);
            } else {
                result.put("code", 404);
                result.put("msg", "课程不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 根据 scheduleType 和 ID 从对应表查询课程详情
     */
    private Map<String, Object> queryCourseById(String scheduleType, Long scheduleId) {
        String sql;
        switch (scheduleType) {
            case "reservation":
                sql = "SELECT id, " +
                    "CONVERT(project_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                    "CONVERT(participant_class USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                    "CONVERT(applicant_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                    "CONVERT(room_number USING utf8mb4) COLLATE utf8mb4_unicode_ci as roomNumber, " +
                    "CONVERT(building_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as buildingName, " +
                    "CONVERT(CAST(week AS CHAR) USING utf8mb4) COLLATE utf8mb4_unicode_ci as weekRange, " +
                    "weekday, '' as semesterName, '' as sectionName, " +
                    "'reservation' as scheduleType " +
                    "FROM lab_reservation WHERE id = ?";
                break;
            case "teachingApply":
                sql = "SELECT id, " +
                    "CONVERT(course_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                    "CONVERT(class_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                    "CONVERT(teacher_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                    "'' as roomNumber, '' as buildingName, " +
                    "CONVERT(weeks USING utf8mb4) COLLATE utf8mb4_unicode_ci as weekRange, " +
                    "weekday, '' as semesterName, '' as sectionName, " +
                    "'teachingApply' as scheduleType " +
                    "FROM teaching_application WHERE id = ?";
                break;
            case "experiment":
                // 实验/集中排课类型，使用 edu_schedule 表，返回 experiment 作为 scheduleType
                sql = "SELECT s.id, s.week_range as weekRange, s.weekday, " +
                        "'experiment' as scheduleType, COALESCE(s.remark,'') as remark, " +
                        "CONVERT(c.course_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                        "CONVERT(cl.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                        "CONVERT(u.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                        "CONVERT(r.room_number USING utf8mb4) COLLATE utf8mb4_unicode_ci as roomNumber, " +
                        "CONVERT(b.building_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as buildingName, " +
                        "CONVERT(sem.semester_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as semesterName, " +
                        "CONVERT(sec.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as sectionName " +
                        "FROM `edu_schedule` s " +
                        "LEFT JOIN `course` c ON s.course_id = c.id " +
                        "LEFT JOIN `class` cl ON s.class_id = cl.id " +
                        "LEFT JOIN `user` u ON s.teacher_id = u.id " +
                        "LEFT JOIN `room` r ON s.room_id = r.id " +
                        "LEFT JOIN `building` b ON s.building_id = b.id " +
                        "LEFT JOIN `semester` sem ON s.semester_id = sem.id " +
                        "LEFT JOIN `section` sec ON s.section_id = sec.id " +
                        "WHERE s.id = ?";
                break;
            default:
                // centralized - 集中排课
                sql = "SELECT s.id, s.week_range as weekRange, s.weekday, " +
                        "'centralized' as scheduleType, COALESCE(s.remark,'') as remark, " +
                        "CONVERT(c.course_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                        "CONVERT(cl.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                        "CONVERT(u.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                        "CONVERT(r.room_number USING utf8mb4) COLLATE utf8mb4_unicode_ci as roomNumber, " +
                        "CONVERT(b.building_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as buildingName, " +
                        "CONVERT(sem.semester_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as semesterName, " +
                        "CONVERT(sec.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as sectionName " +
                        "FROM `edu_schedule` s " +
                        "LEFT JOIN `course` c ON s.course_id = c.id " +
                        "LEFT JOIN `class` cl ON s.class_id = cl.id " +
                        "LEFT JOIN `user` u ON s.teacher_id = u.id " +
                        "LEFT JOIN `room` r ON s.room_id = r.id " +
                        "LEFT JOIN `building` b ON s.building_id = b.id " +
                        "LEFT JOIN `semester` sem ON s.semester_id = sem.id " +
                        "LEFT JOIN `section` sec ON s.section_id = sec.id " +
                        "WHERE s.id = ?";
                break;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, scheduleId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /**
     * 学生加入课程（通过搜索页面加入）
     */
    @PostMapping("/joinCourse")
    public Map<String, Object> joinCourse(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long studentId = Long.parseLong(params.get("studentId").toString());
            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            String scheduleType = params.get("scheduleType") != null ? params.get("scheduleType").toString() : "centralized";
            if (scheduleType.trim().isEmpty()) scheduleType = "centralized";

            initCourseStudentTable();

            // 检查是否已加入
            String entry = scheduleType + ":" + scheduleId;
            String checkSql = "SELECT schedule_ids FROM course_student WHERE student_id = ?";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(checkSql, studentId);
            
            if (!rows.isEmpty()) {
                String ids = (String) rows.get(0).get("schedule_ids");
                if (ids != null && !ids.isEmpty()) {
                    for (String part : ids.split(",")) {
                        if (part.trim().equals(entry)) {
                            result.put("code", 400);
                            result.put("msg", "你已加入该课程");
                            return result;
                        }
                    }
                }
                // 追加到已有记录
                String updateSql = "UPDATE course_student SET schedule_ids = CONCAT(schedule_ids, ?), updated_at = NOW() WHERE student_id = ?";
                jdbcTemplate.update(updateSql, "," + entry, studentId);
            } else {
                // 新建记录
                String insertSql = "INSERT INTO course_student (student_id, schedule_ids, created_at, updated_at) VALUES (?, ?, NOW(), NOW())";
                jdbcTemplate.update(insertSql, studentId, entry);
            }

            result.put("code", 0);
            result.put("msg", "加入成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "加入失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/searchAllCourses")
    public Map<String, Object> searchAllCourses(
            @RequestParam String keyword,
            @RequestParam(required = false) Long studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            String likeParam = "%" + keyword + "%";
            // UNION 三张表：集中排课(edu_schedule) + 预约(lab_reservation) + 授课申请(teaching_application)
            String sql = "SELECT id, courseName, className, teacherName, roomNumber, buildingName, " +
                    "semesterName, weekRange, weekday, sectionName, scheduleType " +
                    "FROM (" +
                    // 1. 集中排课
                    "  SELECT s.id, CONVERT(c.course_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                    "  CONVERT(cl.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                    "  CONVERT(u.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                    "  CONVERT(r.room_number USING utf8mb4) COLLATE utf8mb4_unicode_ci as roomNumber, " +
                    "  CONVERT(b.building_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as buildingName, " +
                    "  CONVERT(sem.semester_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as semesterName, " +
                    "  CONVERT(s.week_range USING utf8mb4) COLLATE utf8mb4_unicode_ci as weekRange, " +
                    "  s.weekday, " +
                    "  CONVERT(sec.name USING utf8mb4) COLLATE utf8mb4_unicode_ci as sectionName, " +
                    "  'centralized' as scheduleType " +
                    "  FROM edu_schedule s " +
                    "  LEFT JOIN course c ON s.course_id = c.id " +
                    "  LEFT JOIN user u ON s.teacher_id = u.id " +
                    "  LEFT JOIN class cl ON s.class_id = cl.id " +
                    "  LEFT JOIN room r ON s.room_id = r.id " +
                    "  LEFT JOIN building b ON s.building_id = b.id " +
                    "  LEFT JOIN semester sem ON s.semester_id = sem.id " +
                    "  LEFT JOIN section sec ON s.section_id = sec.id " +
                    "  WHERE (c.course_name LIKE ? OR u.name LIKE ? OR s.remark LIKE ?) " +
                    "UNION ALL " +
                    // 2. 预约 - 排除已取消/拒绝
                    "  SELECT id, CONVERT(project_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                    "  CONVERT(participant_class USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                    "  CONVERT(applicant_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                    "  CONVERT(room_number USING utf8mb4) COLLATE utf8mb4_unicode_ci as roomNumber, " +
                    "  CONVERT(building_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as buildingName, " +
                    "  '' as semesterName, " +
                    "  CONVERT(CAST(week AS CHAR) USING utf8mb4) COLLATE utf8mb4_unicode_ci as weekRange, " +
                    "  weekday, " +
                    "  '' as sectionName, " +
                    "  'reservation' as scheduleType " +
                    "  FROM lab_reservation " +
                    "  WHERE status NOT IN ('cancelled', 'rejected') " +
                    "  AND (project_name LIKE ? OR applicant_name LIKE ? OR remark LIKE ?) " +
                    "UNION ALL " +
                    // 3. 授课申请 - 仅已通过
                    "  SELECT id, CONVERT(course_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as courseName, " +
                    "  CONVERT(class_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as className, " +
                    "  CONVERT(teacher_name USING utf8mb4) COLLATE utf8mb4_unicode_ci as teacherName, " +
                    "  '' as roomNumber, " +
                    "  '' as buildingName, '' as semesterName, " +
                    "  CONVERT(weeks USING utf8mb4) COLLATE utf8mb4_unicode_ci as weekRange, " +
                    "  weekday, " +
                    "  '' as sectionName, " +
                    "  'teachingApply' as scheduleType " +
                    "  FROM teaching_application " +
                    "  WHERE status = 'approved' " +
                    "  AND (course_name LIKE ? OR teacher_name LIKE ? OR remark LIKE ?) " +
                    ") t ORDER BY id DESC LIMIT 50";
            List<Map<String, Object>> courses = jdbcTemplate.queryForList(sql,
                    likeParam, likeParam, likeParam,
                    likeParam, likeParam, likeParam,
                    likeParam, likeParam, likeParam);

            // 标记是否已加入（兼容 type:id 格式）
            if (studentId != null) {
                String enrolledSql = "SELECT schedule_ids FROM course_student WHERE student_id = ?";
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(enrolledSql, studentId);
                Set<String> enrolledIds = new HashSet<>();
                if (!rows.isEmpty()) {
                    String ids = (String) rows.get(0).get("schedule_ids");
                    if (ids != null && !ids.isEmpty()) {
                        // schedule_ids 格式为 "type:id,type:id" 或旧格式 "id,id"
                        for (String part : ids.split(",")) {
                            part = part.trim();
                            enrolledIds.add(part);
                            // 同时提取纯数字ID（兼容旧格式和新格式）
                            int colonIdx = part.indexOf(':');
                            if (colonIdx > 0) {
                                enrolledIds.add(part.substring(colonIdx + 1)); // 纯ID
                            }
                        }
                    }
                }
                for (Map<String, Object> course : courses) {
                    String courseId = String.valueOf(course.get("id"));
                    String scheduleType = course.get("scheduleType") != null ? course.get("scheduleType").toString() : "";
                    course.put("enrolled", 
                        enrolledIds.contains(courseId) || 
                        enrolledIds.contains(scheduleType + ":" + courseId));
                }
            }

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", courses);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "搜索课程失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}