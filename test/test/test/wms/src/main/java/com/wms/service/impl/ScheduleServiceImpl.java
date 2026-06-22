package com.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.*;
import com.wms.mapper.ScheduleMapper;
import com.wms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private ExperimentTaskService experimentTaskService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ClassService classService;
    
    @Autowired
    private DepartmentService departmentService;
    
    @Autowired
    private RoomService roomService;
    
    @Autowired
    private BuildingService buildingService;
    
    @Autowired
    private SemesterService semesterService;
    
    @Autowired
    private SectionService sectionService;

    @Override
    public IPage<Schedule> search(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 20;
        
        Page<Schedule> page = new Page<>(pageNum, pageSize);
        
        Long semesterId = params.get("semesterId") != null && !params.get("semesterId").toString().isEmpty() ? 
                Long.parseLong(params.get("semesterId").toString()) : null;
        String weekRange = params.get("weekRange") != null ? params.get("weekRange").toString() : null;
        Long buildingId = params.get("buildingId") != null && !params.get("buildingId").toString().isEmpty() ? 
                Long.parseLong(params.get("buildingId").toString()) : null;
        Long roomId = params.get("roomId") != null && !params.get("roomId").toString().isEmpty() ? 
                Long.parseLong(params.get("roomId").toString()) : null;
        Long majorId = params.get("majorId") != null && !params.get("majorId").toString().isEmpty() ? 
                Long.parseLong(params.get("majorId").toString()) : null;
        Long classId = params.get("classId") != null && !params.get("classId").toString().isEmpty() ? 
                Long.parseLong(params.get("classId").toString()) : null;
        Long teacherId = params.get("teacherId") != null && !params.get("teacherId").toString().isEmpty() ? 
                Long.parseLong(params.get("teacherId").toString()) : null;
        Long courseId = params.get("courseId") != null && !params.get("courseId").toString().isEmpty() ? 
                Long.parseLong(params.get("courseId").toString()) : null;
        String scheduleType = params.get("scheduleType") != null ? params.get("scheduleType").toString() : null;
        Integer weekday = params.get("weekday") != null ? Integer.parseInt(params.get("weekday").toString()) : null;
        Long sectionId = params.get("sectionId") != null ? Long.parseLong(params.get("sectionId").toString()) : null;
        
        List<Integer> teacherIds = null;
        if (params.get("teacherName") != null && !params.get("teacherName").toString().isEmpty()) {
            String teacherName = params.get("teacherName").toString();
            List<User> teachers = userService.list(new QueryWrapper<User>().like("name", teacherName).eq("role_id", 2));
            if (!teachers.isEmpty()) {
                teacherIds = teachers.stream().map(User::getId).collect(Collectors.toList());
            }
        }
        
        return scheduleMapper.selectSchedulePage(page, semesterId, weekRange, buildingId, roomId, 
                majorId, classId, teacherId, teacherIds, courseId, scheduleType, weekday, sectionId);
    }

    @Override
    public Schedule getById(Long id) {
        return scheduleMapper.selectById(id);
    }

    @Override
    public Schedule add(Schedule schedule) {
        scheduleMapper.insert(schedule);
        return schedule;
    }

    @Override
    public Schedule update(Schedule schedule) {
        // 如果修改了实验室，更新对应的教学楼ID
        if (schedule.getRoomId() != null) {
            Room room = roomService.getById(schedule.getRoomId());
            if (room != null && room.getBuildingId() != null) {
                schedule.setBuildingId(room.getBuildingId().longValue());
            }
        }
        scheduleMapper.updateById(schedule);
        return schedule;
    }

    @Override
    public boolean delete(Long id) {
        return scheduleMapper.deleteById(id) > 0;
    }

    @Override
    public List<Map<String, Object>> getTasks(Map<String, Object> params) {
        String taskType = params.get("taskType") != null ? params.get("taskType").toString() : "";
        
        if ("teaching".equals(taskType)) {
            return getTeachingTasks(params);
        } else if ("experiment".equals(taskType)) {
            return getExperimentTasks(params);
        } else {
            List<Map<String, Object>> result = new ArrayList<>();
            result.addAll(getExperimentTasks(params));
            result.addAll(getTeachingTasks(params));
            return result;
        }
    }
    
    private List<Map<String, Object>> getExperimentTasks(Map<String, Object> params) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        Integer semesterId = params.get("semesterId") != null ? 
                Integer.parseInt(params.get("semesterId").toString()) : null;
        Integer departmentId = params.get("departmentId") != null && !params.get("departmentId").toString().isEmpty() ? 
                Integer.parseInt(params.get("departmentId").toString()) : null;
        Integer teacherId = params.get("teacherId") != null && !params.get("teacherId").toString().isEmpty() ? 
                Integer.parseInt(params.get("teacherId").toString()) : null;
        Integer courseId = params.get("courseId") != null && !params.get("courseId").toString().isEmpty() ? 
                Integer.parseInt(params.get("courseId").toString()) : null;
        
        QueryWrapper<ExperimentTask> queryWrapper = new QueryWrapper<>();
        if (semesterId != null) {
            queryWrapper.eq("semester_id", semesterId);
        }
        if (departmentId != null) {
            queryWrapper.eq("department_id", departmentId);
        }
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        
        List<ExperimentTask> tasks = experimentTaskService.list(queryWrapper);
        
        for (ExperimentTask task : tasks) {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("id", task.getId());
            taskMap.put("courseId", task.getCourseId());
            taskMap.put("teacherId", task.getTeacherId());
            taskMap.put("classId", task.getClassId());
            taskMap.put("studentCount", task.getStudentCount());
            taskMap.put("taskType", "experiment");
            
            // Get course name
            if (task.getCourseId() != null) {
                Course course = courseService.getById(task.getCourseId());
                taskMap.put("courseName", course != null ? course.getCourseName() : "");
            } else {
                taskMap.put("courseName", "");
            }
            
            // Get teacher name
            if (task.getTeacherId() != null) {
                User user = userService.getById(task.getTeacherId());
                taskMap.put("teacherName", user != null ? user.getName() : "");
            } else {
                taskMap.put("teacherName", "");
            }
            
            // Get class name
            if (task.getClassId() != null) {
                com.wms.entity.Class cls = classService.getById(task.getClassId());
                taskMap.put("className", cls != null ? cls.getName() : "");
            } else {
                taskMap.put("className", "");
            }
            
            // Get department name
            if (task.getDepartmentId() != null) {
                Department dept = departmentService.getById(task.getDepartmentId());
                taskMap.put("departmentName", dept != null ? dept.getName() : "");
            } else {
                taskMap.put("departmentName", "");
            }
            
            result.add(taskMap);
        }
        
        return result;
    }
    
    private List<Map<String, Object>> getTeachingTasks(Map<String, Object> params) {
        List<Map<String, Object>> result = new ArrayList<>();
        return result;
    }

    @Override
    public List<Map<String, Object>> getAvailableLabs(Map<String, Object> params) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", "实验室");
        List<Room> rooms = roomService.list(queryWrapper);
        
        for (Room room : rooms) {
            Map<String, Object> labMap = new HashMap<>();
            labMap.put("id", room.getId());
            labMap.put("name", room.getRoomName());
            
            // Get building name
            if (room.getBuildingId() != null) {
                Building building = buildingService.getById(room.getBuildingId());
                labMap.put("buildingName", building != null ? building.getBuildingName() : "");
            } else {
                labMap.put("buildingName", "");
            }
            
            labMap.put("capacity", room.getSeatCount());
            labMap.put("equipment", "");
            labMap.put("status", room.getStatus() == 1 ? "available" : "occupied");
            labMap.put("occupiedBy", "");
            
            result.add(labMap);
        }
        
        return result;
    }

    @Override
    public Map<String, Object> checkConflict(Map<String, Object> params) {
        List<String> hardConflicts = new ArrayList<>();
        List<String> softConflicts = new ArrayList<>();
        
        Long semesterId = params.get("semesterId") != null ? Long.parseLong(params.get("semesterId").toString()) : null;
        List<Integer> weekdays = parseIntegerList(params.get("weekdays"));
        List<Long> sections = parseLongList(params.get("sections"));
        List<Integer> weeks = parseIntegerList(params.get("weeks"));
        String weekType = params.get("weekType") != null ? params.get("weekType").toString() : "all";
        List<Long> labIds = parseLongList(params.get("labIds"));
        List<Long> taskIds = parseLongList(params.get("taskIds"));
        Long excludeScheduleId = params.get("excludeScheduleId") != null ? Long.parseLong(params.get("excludeScheduleId").toString()) : null;
        
        // Build exclude clause for update scenario
        String excludeClause = excludeScheduleId != null ? " AND id != " + excludeScheduleId : "";
        
        // Debug: print parameters
        System.out.println("冲突检测参数: semesterId=" + semesterId + ", weekdays=" + weekdays + ", sections=" + sections + ", weeks=" + weeks + ", labIds=" + labIds);
        
        // Check lab conflicts (hard conflicts)
        for (Long labId : labIds) {
            for (Integer weekday : weekdays) {
                for (Long section : sections) {
                    for (Integer week : weeks) {
                        String weekFilter = buildWeekFilter(week, weekType);
                        
                        // Check centralized schedule conflicts
                        String scheduleSql;
                        Integer scheduleCount;
                        if (semesterId != null) {
                            scheduleSql = "SELECT COUNT(*) FROM edu_schedule WHERE room_id = ? AND weekday = ? AND section_id = ? AND semester_id = ? AND status != 'cancelled' AND " + weekFilter + excludeClause;
                            scheduleCount = jdbcTemplate.queryForObject(scheduleSql, Integer.class, labId, weekday, section, semesterId);
                        } else {
                            scheduleSql = "SELECT COUNT(*) FROM edu_schedule WHERE room_id = ? AND weekday = ? AND section_id = ? AND status != 'cancelled' AND " + weekFilter + excludeClause;
                            scheduleCount = jdbcTemplate.queryForObject(scheduleSql, Integer.class, labId, weekday, section);
                        }
                        
                        // Debug: print SQL and result
                        System.out.println("集中排课冲突检测: labId=" + labId + ", weekday=" + weekday + ", section=" + section + ", week=" + week + ", semesterId=" + semesterId);
                        System.out.println("SQL: " + scheduleSql);
                        System.out.println("查询结果: " + scheduleCount);
                        
                        if (scheduleCount > 0) {
                            hardConflicts.add("实验室已被集中排课占用（星期" + weekday + "第" + section + "节，第" + week + "周）");
                            continue;
                        }
                        
                        // Check lab reservation conflicts
                        String reservationSql;
                        Integer reservationCount;
                        if (semesterId != null) {
                            reservationSql = "SELECT COUNT(*) FROM lab_reservation WHERE room_id = ? AND weekday = ? AND section_id = ? AND semester_id = ? AND status != 'cancelled' AND week = ?";
                            reservationCount = jdbcTemplate.queryForObject(reservationSql, Integer.class, labId, weekday, section, semesterId, week);
                        } else {
                            reservationSql = "SELECT COUNT(*) FROM lab_reservation WHERE room_id = ? AND weekday = ? AND section_id = ? AND status != 'cancelled' AND week = ?";
                            reservationCount = jdbcTemplate.queryForObject(reservationSql, Integer.class, labId, weekday, section, week);
                        }
                        if (reservationCount > 0) {
                            hardConflicts.add("实验室已被预约占用（星期" + weekday + "第" + section + "节，第" + week + "周）");
                            continue;
                        }
                        
                        // Check teaching application conflicts
                        String teachingSql;
                        Integer teachingCount;
                        // Note: teaching_application table may not have semester_id field, so we don't filter by semester
                        teachingSql = "SELECT COUNT(*) FROM teaching_application WHERE expected_room_id = ? AND weekday = ? AND section_id = ? AND status = 'approved' AND FIND_IN_SET(?, weeks) > 0";
                        teachingCount = jdbcTemplate.queryForObject(teachingSql, Integer.class, labId, weekday, section, week.toString());
                        if (teachingCount > 0) {
                            hardConflicts.add("实验室已被授课申请占用（星期" + weekday + "第" + section + "节，第" + week + "周）");
                        }
                    }
                }
            }
        }
        
        // Check teacher conflicts (soft conflicts)
        if (!taskIds.isEmpty()) {
            String taskSql = "SELECT teacher_id FROM experiment_task WHERE id IN (" + taskIds.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")";
            List<Map<String, Object>> teacherResults = jdbcTemplate.queryForList(taskSql);
            
            for (Map<String, Object> result : teacherResults) {
                Long teacherId = result.get("teacher_id") != null ? ((Number) result.get("teacher_id")).longValue() : null;
                if (teacherId != null) {
                    for (Integer weekday : weekdays) {
                        for (Long section : sections) {
                            for (Integer week : weeks) {
                                String weekFilter = buildWeekFilter(week, weekType);
                                String sql = "SELECT COUNT(*) FROM edu_schedule WHERE teacher_id = ? AND weekday = ? AND section_id = ? AND status != 'cancelled' AND " + weekFilter + excludeClause;
                                Integer count = jdbcTemplate.queryForObject(sql, Integer.class, teacherId, weekday, section);
                                if (count > 0) {
                                    softConflicts.add("教师存在时间冲突（星期" + weekday + "第" + section + "节，第" + week + "周）");
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Check class conflicts (soft conflicts)
        if (!taskIds.isEmpty()) {
            String classSql = "SELECT class_id FROM experiment_task WHERE id IN (" + taskIds.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")";
            List<Map<String, Object>> classResults = jdbcTemplate.queryForList(classSql);
            
            for (Map<String, Object> result : classResults) {
                Long classId = result.get("class_id") != null ? ((Number) result.get("class_id")).longValue() : null;
                if (classId != null) {
                    for (Integer weekday : weekdays) {
                        for (Long section : sections) {
                            for (Integer week : weeks) {
                                String weekFilter = buildWeekFilter(week, weekType);
                                String sql = "SELECT COUNT(*) FROM edu_schedule WHERE class_id = ? AND weekday = ? AND section_id = ? AND status != 'cancelled' AND " + weekFilter + excludeClause;
                                Integer count = jdbcTemplate.queryForObject(sql, Integer.class, classId, weekday, section);
                                if (count > 0) {
                                    softConflicts.add("班级存在时间冲突（星期" + weekday + "第" + section + "节，第" + week + "周）");
                                }
                            }
                        }
                    }
                }
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("hardConflicts", hardConflicts);
        result.put("softConflicts", softConflicts);
        return result;
    }

    @Override
    @Transactional
    public boolean batchAdd(Map<String, Object> params) {
        Long semesterId = params.get("semesterId") != null ? Long.parseLong(params.get("semesterId").toString()) : null;
        List<Integer> weekdays = parseIntegerList(params.get("weekdays"));
        List<Long> sections = parseLongList(params.get("sections"));
        List<Integer> weeks = parseIntegerList(params.get("weeks"));
        String weekType = params.get("weekType") != null ? params.get("weekType").toString() : "all";
        List<Long> labIds = parseLongList(params.get("labIds"));
        List<Long> taskIds = parseLongList(params.get("taskIds"));
        
        String weekRange = weeks.stream().map(String::valueOf).collect(Collectors.joining(","));
        
        // 尝试从前端传递的 tasks 参数中获取任务信息
        Object tasksObj = params.get("tasks");
        System.out.println("========== batchAdd 开始执行 ==========");
        System.out.println("taskIds: " + taskIds);
        System.out.println("tasks 参数类型: " + (tasksObj != null ? tasksObj.getClass().getName() : "null"));
        System.out.println("tasks 参数值: " + tasksObj);
        
        List<Map<String, Object>> tasks = new ArrayList<>();
        if (tasksObj instanceof List) {
            tasks = (List<Map<String, Object>>) tasksObj;
            System.out.println("前端传递的 tasks 数量：" + tasks.size());
            for (int i = 0; i < tasks.size(); i++) {
                Map<String, Object> task = tasks.get(i);
                System.out.println("任务 " + i + ": " + task);
            }
        } else {
            System.out.println("tasks 参数不是 List 类型！");
        }
        
        // 验证 tasks 参数是否为空
        if (tasks == null || tasks.isEmpty()) {
            System.err.println("错误：tasks 参数为空！");
            throw new RuntimeException("tasks 参数为空，无法进行排课");
        }
        
        // 测试：输出 tasks 参数信息
        System.out.println("测试：tasks 参数不为空，大小为 " + tasks.size());
        
        for (Long taskId : taskIds) {
            System.out.println("\n========== 处理任务ID: " + taskId + " ==========");
            
            // 优先从前端传递的任务列表中查找
            Map<String, Object> taskInfo = tasks.stream()
                .filter(t -> taskId.equals(((Number) t.get("id")).longValue()))
                .findFirst()
                .orElse(null);
            
            Long teacherId = null;
            Long classId = null;
            Long courseId = null;
            String taskType = "centralized";
            
            if (taskInfo != null) {
                System.out.println("使用前端传递的任务信息");
                teacherId = taskInfo.get("teacherId") != null ? ((Number) taskInfo.get("teacherId")).longValue() : null;
                classId = taskInfo.get("classId") != null ? ((Number) taskInfo.get("classId")).longValue() : null;
                courseId = taskInfo.get("courseId") != null ? ((Number) taskInfo.get("courseId")).longValue() : null;
                taskType = taskInfo.get("taskType") != null ? taskInfo.get("taskType").toString() : "experiment";
                System.out.println("前端数据 - teacherId: " + teacherId + ", classId: " + classId + ", courseId: " + courseId);
            } else {
                System.out.println("前端未传递任务信息，使用数据库查询");
                // 回退到数据库查询
                taskInfo = getTaskInfo(taskId);
                teacherId = taskInfo.get("teacher_id") != null ? ((Number) taskInfo.get("teacher_id")).longValue() : null;
                classId = taskInfo.get("class_id") != null ? ((Number) taskInfo.get("class_id")).longValue() : null;
                courseId = taskInfo.get("course_id") != null ? ((Number) taskInfo.get("course_id")).longValue() : null;
                taskType = taskInfo.get("taskType") != null ? taskInfo.get("taskType").toString() : "centralized";
                System.out.println("数据库数据 - teacherId: " + teacherId + ", classId: " + classId + ", courseId: " + courseId);
            }
            
            // 验证关键数据是否存在
            if (teacherId == null) {
                System.err.println("错误：任务ID " + taskId + " 的 teacher_id 为空！");
                throw new RuntimeException("任务ID " + taskId + " 缺少教师信息，请先完善实验教学任务");
            }
            if (classId == null) {
                System.err.println("错误：任务ID " + taskId + " 的 class_id 为空！");
                throw new RuntimeException("任务ID " + taskId + " 缺少班级信息，请先完善实验教学任务");
            }
            if (courseId == null) {
                System.err.println("错误：任务ID " + taskId + " 的 course_id 为空！");
                throw new RuntimeException("任务ID " + taskId + " 缺少课程信息，请先完善实验教学任务");
            }
            
            System.out.println("任务 ID " + taskId + " 验证通过");
            
            for (Long labId : labIds) {
                // 获取实验室所属的教学楼 ID
                Room room = roomService.getById(labId);
                Long buildingId = room != null ? room.getBuildingId().longValue() : null;
                
                System.out.println("准备保存排课记录 - teacherId: " + teacherId + ", classId: " + classId + ", courseId: " + courseId + ", buildingId: " + buildingId + ", labId: " + labId);
                
                // 验证数据
                if (teacherId == null || classId == null || courseId == null) {
                    throw new RuntimeException("数据验证失败！teacherId=" + teacherId + ", classId=" + classId + ", courseId=" + courseId);
                }
                
                for (Integer weekday : weekdays) {
                    for (Long section : sections) {
                        // 使用原生 SQL 插入数据
                        String sql = "INSERT INTO edu_schedule (semester_id, week_range, weekday, section_id, room_id, building_id, class_id, teacher_id, course_id, schedule_type, status) " +
                                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                        
                        System.out.println("准备执行 SQL 插入 - teacherId: " + teacherId + ", classId: " + classId + ", courseId: " + courseId + ", buildingId: " + buildingId);
                        
                        jdbcTemplate.update(sql, 
                            semesterId, weekRange, weekday, section, labId, buildingId, 
                            classId, teacherId, courseId, taskType, "scheduled");
                        
                        System.out.println("SQL 插入成功");
                    }
                }
            }
        }
        
        System.out.println("========== batchAdd 执行完成 ==========");
        
        return true;
    }
    
    private Map<String, Object> getTaskInfo(Long taskId) {
        Map<String, Object> result = new HashMap<>();
        
        // 转换为Integer类型用于查询
        Integer taskIdInt = taskId != null ? taskId.intValue() : null;
        System.out.println("查询任务信息，taskId (Long): " + taskId + ", taskId (Integer): " + taskIdInt);
        
        String sql = "SELECT teacher_id, class_id, course_id, 'experiment' as taskType FROM experiment_task WHERE id = ?";
        System.out.println("执行SQL: " + sql + ", 参数类型: " + (taskIdInt != null ? taskIdInt.getClass().getName() : "null"));
        
        try {
            List<Map<String, Object>> experimentResult = jdbcTemplate.queryForList(sql, taskIdInt);
            System.out.println("experiment_task 查询结果数量: " + experimentResult.size());
            if (!experimentResult.isEmpty()) {
                Map<String, Object> row = experimentResult.get(0);
                System.out.println("experiment_task 查询结果详情: " + row);
                result.putAll(row);
            }
        } catch (Exception e) {
            System.out.println("查询 experiment_task 异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        if (result.isEmpty()) {
            sql = "SELECT teacher, class, course, 'teaching' as taskType FROM task WHERE id = ?";
            System.out.println("执行SQL: " + sql + ", 参数类型: " + (taskIdInt != null ? taskIdInt.getClass().getName() : "null"));
            try {
                List<Map<String, Object>> teachingResult = jdbcTemplate.queryForList(sql, taskIdInt);
                System.out.println("task 查询结果数量: " + teachingResult.size());
                if (!teachingResult.isEmpty()) {
                    Map<String, Object> taskMap = teachingResult.get(0);
                    System.out.println("task 查询结果详情: " + taskMap);
                    
                    // 从 task 表获取字符串值，尝试转换为ID
                    String teacherName = taskMap.get("teacher") != null ? taskMap.get("teacher").toString() : null;
                    String className = taskMap.get("class") != null ? taskMap.get("class").toString() : null;
                    String courseName = taskMap.get("course") != null ? taskMap.get("course").toString() : null;
                    
                    System.out.println("task 表数据 - teacherName: " + teacherName + ", className: " + className + ", courseName: " + courseName);
                    
                    // 通过名称查找对应的ID
                    if (teacherName != null) {
                        User user = userService.getOne(new QueryWrapper<User>().eq("name", teacherName));
                        if (user != null) {
                            result.put("teacher_id", user.getId());
                            System.out.println("找到用户ID: " + user.getId());
                        }
                    }
                    if (className != null) {
                        com.wms.entity.Class cls = classService.getOne(new QueryWrapper<com.wms.entity.Class>().eq("name", className));
                        if (cls != null) {
                            result.put("class_id", cls.getId());
                            System.out.println("找到班级ID: " + cls.getId());
                        }
                    }
                    if (courseName != null) {
                        Course course = courseService.getOne(new QueryWrapper<Course>().eq("course_name", courseName));
                        if (course != null) {
                            result.put("course_id", course.getId());
                            System.out.println("找到课程ID: " + course.getId());
                        }
                    }
                    
                    result.put("taskType", "teaching");
                }
            } catch (Exception e) {
                System.out.println("查询 task 异常: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("getTaskInfo 返回结果: " + result);
        return result;
    }
    
    private List<Integer> parseIntegerList(Object obj) {
        if (obj == null) return new ArrayList<>();
        if (obj instanceof List) {
            return ((List<?>) obj).stream()
                    .filter(item -> item != null)
                    .map(item -> item instanceof Number ? ((Number) item).intValue() : Integer.parseInt(item.toString()))
                    .collect(Collectors.toList());
        }
        String str = obj.toString().replaceAll("[\\[\\]]", "");
        if (str.isEmpty()) return new ArrayList<>();
        return Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
    
    private List<Long> parseLongList(Object obj) {
        if (obj == null) return new ArrayList<>();
        if (obj instanceof List) {
            return ((List<?>) obj).stream()
                    .filter(item -> item != null)
                    .map(item -> item instanceof Number ? ((Number) item).longValue() : Long.parseLong(item.toString()))
                    .collect(Collectors.toList());
        }
        String str = obj.toString().replaceAll("[\\[\\]]", "");
        if (str.isEmpty()) return new ArrayList<>();
        return Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
    
    private String buildWeekFilter(Integer week, String weekType) {
        if ("odd".equals(weekType)) {
            return "(" + week + " % 2 = 1) AND FIND_IN_SET(" + week + ", week_range) > 0";
        } else if ("even".equals(weekType)) {
            return "(" + week + " % 2 = 0) AND FIND_IN_SET(" + week + ", week_range) > 0";
        }
        return "FIND_IN_SET(" + week + ", week_range) > 0";
    }
}