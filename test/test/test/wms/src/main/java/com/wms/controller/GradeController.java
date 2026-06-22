package com.wms.controller;

import com.wms.mapper.GradeConfigMapper;
import com.wms.mapper.GradeMapper;
import com.wms.entity.Grade;
import com.wms.entity.GradeConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/grade")
public class GradeController {

    @Autowired
    private GradeConfigMapper gradeConfigMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static volatile boolean tablesInitialized = false;

    private void initGradeTables() {
        if (tablesInitialized) return;
        synchronized (GradeController.class) {
            if (tablesInitialized) return;

            // 先 ALTER 旧表添加 schedule_type 列（如果已存在则忽略）
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE grade_config ADD COLUMN schedule_type VARCHAR(50) DEFAULT 'centralized' COMMENT '排课类型'");
            } catch (Exception ignored) {}
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE grade ADD COLUMN schedule_type VARCHAR(50) DEFAULT 'centralized' COMMENT '排课类型'");
            } catch (Exception ignored) {}

            // 统一 schedule_type 列的排序规则，避免 JOIN 时 collation 冲突
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE grade MODIFY COLUMN schedule_type VARCHAR(50) DEFAULT 'centralized' COLLATE utf8mb4_unicode_ci COMMENT '排课类型'");
            } catch (Exception ignored) {}
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE grade_config MODIFY COLUMN schedule_type VARCHAR(50) DEFAULT 'centralized' COLLATE utf8mb4_unicode_ci COMMENT '排课类型'");
            } catch (Exception ignored) {}

            // 确保 status 列存在（使用 SHOW COLUMNS 显式检查）
            try {
                List<Map<String, Object>> cols = jdbcTemplate.queryForList(
                    "SHOW COLUMNS FROM grade_config LIKE 'status'");
                if (cols.isEmpty()) {
                    jdbcTemplate.execute(
                        "ALTER TABLE grade_config ADD COLUMN status VARCHAR(20) DEFAULT 'draft' COMMENT '状态(draft-草稿/published-已发布)'");
                }
            } catch (Exception e) {
                try {
                    jdbcTemplate.execute(
                        "ALTER TABLE grade_config ADD status VARCHAR(20) DEFAULT 'draft'");
                } catch (Exception ignored) {}
            }

            // 删除旧唯一键，替换为包含 schedule_type 的复合键
            try {
                jdbcTemplate.execute("ALTER TABLE grade_config DROP INDEX uk_schedule_id");
            } catch (Exception ignored) {}
            try {
                jdbcTemplate.execute("ALTER TABLE grade_config ADD UNIQUE KEY uk_schedule_type_id (schedule_id, schedule_type)");
            } catch (Exception ignored) {}

            try {
                jdbcTemplate.execute("ALTER TABLE grade DROP INDEX uk_schedule_student");
            } catch (Exception ignored) {}
            try {
                jdbcTemplate.execute("ALTER TABLE grade ADD UNIQUE KEY uk_schedule_student (schedule_id, schedule_type, student_id)");
            } catch (Exception ignored) {}

            try {
                jdbcTemplate.execute(
                        "CREATE TABLE IF NOT EXISTS grade_config (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "schedule_id BIGINT NOT NULL COMMENT '排课ID'," +
                        "schedule_type VARCHAR(50) DEFAULT 'centralized' COLLATE utf8mb4_unicode_ci COMMENT '排课类型'," +
                        "regular_weight DECIMAL(5,2) DEFAULT 33.33 COMMENT '平时成绩权重(%)'," +
                        "exam_weight DECIMAL(5,2) DEFAULT 33.33 COMMENT '期末成绩权重(%)'," +
                        "experiment_weight DECIMAL(5,2) DEFAULT 33.34 COMMENT '实验成绩权重(%)'," +
                        "status VARCHAR(20) DEFAULT 'draft' COMMENT '状态(draft-草稿/published-已发布)'," +
                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP," +
                        "UNIQUE KEY uk_schedule_type_id (schedule_id, schedule_type)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩权重配置表'");
            } catch (Exception ignored) {}

            try {
                jdbcTemplate.execute(
                        "CREATE TABLE IF NOT EXISTS grade (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "schedule_id BIGINT NOT NULL COMMENT '排课ID'," +
                        "schedule_type VARCHAR(50) DEFAULT 'centralized' COLLATE utf8mb4_unicode_ci COMMENT '排课类型'," +
                        "student_id INT NOT NULL COMMENT '学生ID'," +
                        "regular_score DECIMAL(5,2) COMMENT '平时成绩'," +
                        "exam_score DECIMAL(5,2) COMMENT '期末成绩'," +
                        "experiment_score DECIMAL(5,2) COMMENT '实验成绩'," +
                        "total_score DECIMAL(5,2) COMMENT '总评成绩（加权计算）'," +
                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP," +
                        "UNIQUE KEY uk_schedule_student (schedule_id, schedule_type, student_id)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生成绩表'");
            } catch (Exception ignored) {}

            tablesInitialized = true;
        }
    }

    /**
     * 获取成绩权重配置
     */
    @GetMapping("/config")
    public Map<String, Object> getConfig(
            @RequestParam Long scheduleId,
            @RequestParam(defaultValue = "centralized") String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            initGradeTables();

            String sql = "SELECT * FROM grade_config WHERE schedule_id = ? AND schedule_type = ?";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, scheduleId, scheduleType);

            Map<String, Object> config;
            if (rows.isEmpty()) {
                config = new HashMap<>();
                config.put("scheduleId", scheduleId);
                config.put("scheduleType", scheduleType);
                config.put("regularWeight", 33.33);
                config.put("examWeight", 33.33);
                config.put("experimentWeight", 33.34);
                config.put("status", "draft");
            } else {
                config = rows.get(0);
            }

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", config);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取权重配置失败，请稍后重试");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 保存成绩权重配置
     */
    @PostMapping("/config/save")
    public Map<String, Object> saveConfig(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            initGradeTables();

            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            String scheduleType = params.get("scheduleType") != null
                    ? params.get("scheduleType").toString() : "centralized";
            BigDecimal regularWeight = new BigDecimal(params.get("regularWeight").toString());
            BigDecimal examWeight = new BigDecimal(params.get("examWeight").toString());
            BigDecimal experimentWeight = new BigDecimal(params.get("experimentWeight").toString());

            String sql = "INSERT INTO grade_config (schedule_id, schedule_type, regular_weight, exam_weight, experiment_weight) " +
                    "VALUES (?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "regular_weight = VALUES(regular_weight), " +
                    "exam_weight = VALUES(exam_weight), " +
                    "experiment_weight = VALUES(experiment_weight)";
            jdbcTemplate.update(sql, scheduleId, scheduleType, regularWeight, examWeight, experimentWeight);

            result.put("code", 0);
            result.put("msg", "权重配置保存成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "保存权重配置失败，请稍后重试");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取学生成绩列表（含学号、姓名、已有成绩）
     * 使用 scheduleType + scheduleId 复合键精确匹配，避免不同表 ID 重叠导致串数据
     */
    @GetMapping("/students")
    public Map<String, Object> getStudentGrades(
            @RequestParam Long scheduleId,
            @RequestParam(defaultValue = "centralized") String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            initGradeTables();

            // schedule_ids 格式为 "type:id,type:id"，如 "experiment:1,centralized:5"
            // 用 CONCAT 包裹两端加逗号，确保每个条目都被逗号包围，末尾条目也能匹配
            String sql = "SELECT cs.id, cs.student_id AS studentId, u.no, u.name AS studentName, " +
                    "g.regular_score AS regularScore, g.exam_score AS examScore, " +
                    "g.experiment_score AS experimentScore, g.total_score AS totalScore " +
                    "FROM course_student cs " +
                    "LEFT JOIN user u ON cs.student_id = u.id " +
                    "LEFT JOIN grade g ON cs.student_id = g.student_id AND g.schedule_id = ? AND g.schedule_type = ? " +
                    "WHERE CONCAT(',', cs.schedule_ids, ',') LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                    "ORDER BY u.no ASC";

            List<Map<String, Object>> students = jdbcTemplate.queryForList(sql,
                    scheduleId, scheduleType, scheduleType, scheduleId);

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", students);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取学生成绩列表失败，请稍后重试");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 批量保存成绩（后端计算总评）
     * 使用 scheduleType + scheduleId 复合键，避免不同表串数据
     */
    @PostMapping("/save")
    public Map<String, Object> saveGrades(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            initGradeTables();

            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            String scheduleType = params.get("scheduleType") != null
                    ? params.get("scheduleType").toString() : "centralized";
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> grades = (List<Map<String, Object>>) params.get("grades");

            if (grades == null || grades.isEmpty()) {
                result.put("code", 0);
                result.put("msg", "没有需要保存的成绩");
                return result;
            }

            // 获取权重配置，用于计算总评
            BigDecimal regularWeight = new BigDecimal("33.33");
            BigDecimal examWeight = new BigDecimal("33.33");
            BigDecimal experimentWeight = new BigDecimal("33.34");
            try {
                String configSql = "SELECT regular_weight, exam_weight, experiment_weight FROM grade_config WHERE schedule_id = ? AND schedule_type = ?";
                List<Map<String, Object>> configRows = jdbcTemplate.queryForList(configSql, scheduleId, scheduleType);
                if (!configRows.isEmpty()) {
                    Map<String, Object> config = configRows.get(0);
                    if (config.get("regular_weight") != null) regularWeight = (BigDecimal) config.get("regular_weight");
                    if (config.get("exam_weight") != null) examWeight = (BigDecimal) config.get("exam_weight");
                    if (config.get("experiment_weight") != null) experimentWeight = (BigDecimal) config.get("experiment_weight");
                }
            } catch (Exception ignored) {}

            BigDecimal hundred = new BigDecimal("100");

            String sql = "INSERT INTO grade (schedule_id, schedule_type, student_id, regular_score, exam_score, experiment_score, total_score) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "regular_score = VALUES(regular_score), " +
                    "exam_score = VALUES(exam_score), " +
                    "experiment_score = VALUES(experiment_score), " +
                    "total_score = VALUES(total_score)";

            int savedCount = 0;
            for (Map<String, Object> grade : grades) {
                Integer studentId = grade.get("studentId") != null ?
                        Integer.parseInt(grade.get("studentId").toString()) : null;
                if (studentId == null) continue;

                String regularStr = grade.get("regularScore") != null ? grade.get("regularScore").toString() : null;
                String examStr = grade.get("examScore") != null ? grade.get("examScore").toString() : null;
                String experimentStr = grade.get("experimentScore") != null ? grade.get("experimentScore").toString() : null;

                if (regularStr == null && examStr == null && experimentStr == null) continue;

                BigDecimal regularScore = regularStr != null ? new BigDecimal(regularStr) : BigDecimal.ZERO;
                BigDecimal examScore = examStr != null ? new BigDecimal(examStr) : BigDecimal.ZERO;
                BigDecimal experimentScore = experimentStr != null ? new BigDecimal(experimentStr) : BigDecimal.ZERO;

                // 后端计算总评：totalScore = (regular * rw + exam * ew + experiment * et) / 100
                BigDecimal totalScore = regularScore.multiply(regularWeight)
                        .add(examScore.multiply(examWeight))
                        .add(experimentScore.multiply(experimentWeight))
                        .divide(hundred, 2, RoundingMode.HALF_UP);

                jdbcTemplate.update(sql, scheduleId, scheduleType, studentId,
                        regularScore, examScore, experimentScore, totalScore);
                savedCount++;
            }

            result.put("code", 0);
            result.put("msg", "成功保存 " + savedCount + " 条成绩");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "保存成绩失败，请稍后重试");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 发布成绩：将 grade_config.status 设为 'published'，学生端才能查询
     */
    @PostMapping("/publish")
    public Map<String, Object> publishGrades(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            initGradeTables();

            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            String scheduleType = params.get("scheduleType") != null
                    ? params.get("scheduleType").toString() : "centralized";

            String sql = "INSERT INTO grade_config (schedule_id, schedule_type, status) " +
                    "VALUES (?, ?, 'published') " +
                    "ON DUPLICATE KEY UPDATE status = 'published'";
            jdbcTemplate.update(sql, scheduleId, scheduleType);

            result.put("code", 0);
            result.put("msg", "成绩已发布，学生可查看");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布失败，请稍后重试");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 学生查看自己的成绩（仅返回教师已发布且该学生有成绩的课程）
     * 使用 scheduleType 精确匹配，避免不同表串数据
     */
    @GetMapping("/myGrades")
    public Map<String, Object> getMyGrades(
            @RequestParam Integer studentId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) String nature) {

        Map<String, Object> result = new HashMap<>();
        try {
            initGradeTables();

            // 探测 grade 表是否有 schedule_type 列
            boolean gradeHasScheduleType = false;
            try {
                jdbcTemplate.queryForList("SELECT schedule_type FROM grade LIMIT 1");
                gradeHasScheduleType = true;
            } catch (Exception ignored) {}

            // 探测 grade_config 表是否有 status 列
            boolean configHasStatus = false;
            try {
                jdbcTemplate.queryForList("SELECT status FROM grade_config LIMIT 1");
                configHasStatus = true;
            } catch (Exception ignored) {}

            // 1. 获取该学生的所有选课 schedule_ids
            String studentSql = "SELECT schedule_ids FROM course_student WHERE student_id = ?";
            List<Map<String, Object>> studentRows = jdbcTemplate.queryForList(studentSql, studentId);
            if (studentRows.isEmpty()) {
                result.put("code", 0);
                result.put("msg", "success");
                result.put("data", new ArrayList<>());
                return result;
            }

            // 2. 解析所有 schedule_ids，提取 type:id 对
            List<Map<String, Object>> schedulePairs = new ArrayList<>();
            for (Map<String, Object> row : studentRows) {
                String idsStr = (String) row.get("schedule_ids");
                if (idsStr != null && !idsStr.isEmpty()) {
                    for (String entry : idsStr.split(",")) {
                        entry = entry.trim();
                        if (entry.contains(":")) {
                            String[] parts = entry.split(":");
                            if (parts.length == 2) {
                                try {
                                    Map<String, Object> pair = new HashMap<>();
                                    pair.put("type", parts[0].trim());
                                    pair.put("id", Long.parseLong(parts[1].trim()));
                                    schedulePairs.add(pair);
                                } catch (Exception ignored) {}
                            }
                        }
                    }
                }
            }

            if (schedulePairs.isEmpty()) {
                result.put("code", 0);
                result.put("msg", "success");
                result.put("data", new ArrayList<>());
                return result;
            }

            // 3. 构建 WHERE 条件，根据是否有 schedule_type 列选择不同策略
            StringBuilder whereClause = new StringBuilder();
            List<Object> params = new ArrayList<>();
            params.add(studentId);

            if (gradeHasScheduleType) {
                for (int i = 0; i < schedulePairs.size(); i++) {
                    Map<String, Object> pair = schedulePairs.get(i);
                    if (i == 0) {
                        whereClause.append(" AND (");
                    } else {
                        whereClause.append(" OR ");
                    }
                    whereClause.append("(g.schedule_id = ? AND g.schedule_type = ?)");
                    params.add(pair.get("id"));
                    params.add(pair.get("type"));
                }
                whereClause.append(")");
            } else {
                // 没有 schedule_type 列，只按 schedule_id 匹配
                for (int i = 0; i < schedulePairs.size(); i++) {
                    Map<String, Object> pair = schedulePairs.get(i);
                    if (i == 0) {
                        whereClause.append(" AND (");
                    } else {
                        whereClause.append(" OR ");
                    }
                    whereClause.append("g.schedule_id = ?");
                    params.add(pair.get("id"));
                }
                whereClause.append(")");
            }

            if (semesterId != null) {
                whereClause.append(" AND sem.id = ?");
                params.add(semesterId);
            }
            if (nature != null && !nature.isEmpty() && !"null".equals(nature)) {
                whereClause.append(" AND c.nature LIKE ?");
                params.add("%" + nature + "%");
            }

            // 主查询：根据列存在情况构建 SELECT 和 JOIN
            String sql;
            if (gradeHasScheduleType) {
                sql = "SELECT g.schedule_id AS scheduleId, g.schedule_type AS scheduleType, " +
                        "g.total_score AS totalScore, g.regular_score AS regularScore, " +
                        "g.exam_score AS examScore, g.experiment_score AS experimentScore, " +
                        "c.course_name AS courseName, c.nature AS nature, " +
                        "cl.name AS className, sem.semester_name AS semesterName, " +
                        "u.name AS teacherName " +
                        "FROM grade g " +
                        "LEFT JOIN edu_schedule s ON g.schedule_id = s.id AND g.schedule_type COLLATE utf8mb4_unicode_ci = s.schedule_type " +
                        "LEFT JOIN course c ON s.course_id = c.id " +
                        "LEFT JOIN class cl ON s.class_id = cl.id " +
                        "LEFT JOIN semester sem ON s.semester_id = sem.id " +
                        "LEFT JOIN user u ON s.teacher_id = u.id " +
                        "WHERE g.student_id = ? " +
                        whereClause.toString() + " " +
                        "ORDER BY sem.semester_name DESC, c.course_name ASC";
            } else {
                sql = "SELECT g.schedule_id AS scheduleId, 'centralized' AS scheduleType, " +
                        "g.total_score AS totalScore, g.regular_score AS regularScore, " +
                        "g.exam_score AS examScore, g.experiment_score AS experimentScore, " +
                        "c.course_name AS courseName, c.nature AS nature, " +
                        "cl.name AS className, sem.semester_name AS semesterName, " +
                        "u.name AS teacherName " +
                        "FROM grade g " +
                        "LEFT JOIN edu_schedule s ON g.schedule_id = s.id " +
                        "LEFT JOIN course c ON s.course_id = c.id " +
                        "LEFT JOIN class cl ON s.class_id = cl.id " +
                        "LEFT JOIN semester sem ON s.semester_id = sem.id " +
                        "LEFT JOIN user u ON s.teacher_id = u.id " +
                        "WHERE g.student_id = ? " +
                        whereClause.toString() + " " +
                        "ORDER BY sem.semester_name DESC, c.course_name ASC";
            }

            List<Map<String, Object>> allGrades = jdbcTemplate.queryForList(sql, params.toArray());

            // 4. 在 Java 层过滤发布状态
            List<Map<String, Object>> publishedGrades;
            if (configHasStatus) {
                publishedGrades = new ArrayList<>();
                try {
                    List<Map<String, Object>> publishedRows = jdbcTemplate.queryForList(
                        "SELECT schedule_id, schedule_type FROM grade_config WHERE status = 'published'");
                    java.util.Set<String> publishedKeys = new java.util.HashSet<>();
                    for (Map<String, Object> row : publishedRows) {
                        publishedKeys.add(row.get("schedule_id") + ":" + row.get("schedule_type"));
                    }
                    for (Map<String, Object> grade : allGrades) {
                        String key = grade.get("scheduleId") + ":" + grade.get("scheduleType");
                        grade.put("publishStatus", publishedKeys.contains(key) ? "published" : "draft");
                        if (publishedKeys.contains(key)) {
                            publishedGrades.add(grade);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("[myGrades] 发布状态过滤失败: " + e.getMessage());
                    for (Map<String, Object> grade : allGrades) {
                        grade.put("publishStatus", "published");
                    }
                    publishedGrades = allGrades;
                }
            } else {
                // 没有 status 列，返回所有成绩
                for (Map<String, Object> grade : allGrades) {
                    grade.put("publishStatus", "published");
                }
                publishedGrades = allGrades;
            }

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", publishedGrades);
        } catch (Exception e) {
            String cause = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            result.put("code", 500);
            result.put("msg", "获取成绩失败: " + (cause != null && cause.length() > 80 ? cause.substring(0, 80) : cause));
            System.err.println("[myGrades] 查询异常: " + cause);
            e.printStackTrace();
        }
        return result;
    }
}