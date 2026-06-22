package com.wms.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.*;

@RestController
@RequestMapping("/courseActivity")
public class CourseActivityController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ==================== 建表辅助 ====================

    private void ensureCheckinTable() {
        jdbcTemplate.execute(
            "CREATE TABLE IF NOT EXISTS `course_checkin` (" +
            "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "`schedule_type` VARCHAR(30) DEFAULT 'centralized' COMMENT '课程来源类型: centralized/reservation/teachingApply'," +
            "`schedule_id` BIGINT NOT NULL COMMENT '课程排课ID'," +
            "`teacher_id` BIGINT NOT NULL COMMENT '发布教师ID'," +
            "`checkin_type` VARCHAR(20) NOT NULL COMMENT '签到类型: qrcode/photo/gesture/code'," +
            "`checkin_code` VARCHAR(10) COMMENT '签到码'," +
            "`title` VARCHAR(200) COMMENT '签到标题'," +
            "`gesture_pattern` VARCHAR(200) COMMENT '手势签到图案'," +
            "`status` VARCHAR(20) DEFAULT 'active' COMMENT '状态'," +
            "`end_time` DATETIME COMMENT '签到结束时间'," +
            "`allow_makeup` TINYINT DEFAULT 0 COMMENT '是否允许补签: 0=不允许, 1=允许'," +
            "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
            "`updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程签到表'"
        );

        // 兼容旧表：添加 schedule_type 字段
        try {
            jdbcTemplate.execute(
                "ALTER TABLE `course_checkin` ADD COLUMN `schedule_type` VARCHAR(30) DEFAULT 'centralized' COMMENT '课程来源类型: centralized/reservation/teachingApply'"
            );
        } catch (Exception e) {
            // 字段已存在，忽略
        }

        // 兼容旧表：添加 allow_makeup 字段
        try {
            jdbcTemplate.execute(
                "ALTER TABLE `course_checkin` ADD COLUMN `allow_makeup` TINYINT DEFAULT 0 COMMENT '是否允许补签: 0=不允许, 1=允许'"
            );
        } catch (Exception e) {
            // 字段已存在，忽略
        }
    }

    // ==================== 签到 ====================

    /**
     * 判断签到是否已结束（根据 status 或 end_time）
     */
    private boolean isCheckinEnded(Object statusObj, Object endTimeObj) {
        if ("closed".equals(statusObj)) return true;
        if (endTimeObj != null) {
            try {
                java.util.Date endDate = endTimeObj instanceof java.util.Date 
                    ? (java.util.Date) endTimeObj 
                    : new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(endTimeObj.toString());
                return endDate.before(new java.util.Date());
            } catch (Exception e) {
                return true; // 解析失败视为已结束
            }
        }
        return false;
    }

    @GetMapping("/checkin/list")
    public Map<String, Object> checkinList(@RequestParam Long scheduleId, @RequestParam(required = false) String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            ensureCheckinTable();
            List<Map<String, Object>> list;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                // 精确匹配 scheduleType + scheduleId，防止不同类型课程ID相同时串数据
                list = jdbcTemplate.queryForList(
                    "SELECT * FROM course_checkin WHERE schedule_type = ? AND schedule_id = ? ORDER BY created_at DESC",
                    scheduleType, scheduleId);
            } else {
                // 未传 scheduleType 时仅按 ID 查询（兼容旧调用方）
                list = jdbcTemplate.queryForList(
                    "SELECT * FROM course_checkin WHERE schedule_id = ? ORDER BY created_at DESC",
                    scheduleId);
            }
            for (Map<String, Object> checkin : list) {
                boolean ended = isCheckinEnded(checkin.get("status"), checkin.get("end_time"));
                checkin.put("is_ended", ended);
            }
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取签到列表失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/checkin/create")
    public Map<String, Object> createCheckin(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            Long teacherId = Long.parseLong(params.get("teacherId").toString());
            Object scheduleTypeObj = params.get("scheduleType");
            String scheduleType = (scheduleTypeObj == null || scheduleTypeObj.toString().trim().isEmpty()) 
                ? "centralized" : scheduleTypeObj.toString();
            System.out.println("[createCheckin] 接收到的scheduleType参数: '" + scheduleTypeObj + "', 使用值: '" + scheduleType + "'");
            String checkinType = params.get("checkinType").toString();
            String title = params.get("title") != null ? params.get("title").toString() : "";
            String gesturePattern = params.get("gesturePattern") != null ? params.get("gesturePattern").toString() : null;
            Integer durationMinutes = params.get("durationMinutes") != null 
                ? Integer.parseInt(params.get("durationMinutes").toString()) : null;
            Integer allowMakeup = params.get("allowMakeup") != null 
                ? Integer.parseInt(params.get("allowMakeup").toString()) : 0;

            String checkinCode = null;
            if ("code".equals(checkinType)) {
                checkinCode = String.format("%04d", new Random().nextInt(10000));
            }

            ensureCheckinTable();
            if (durationMinutes != null && durationMinutes > 0) {
                jdbcTemplate.update(
                    "INSERT INTO course_checkin (schedule_type, schedule_id, teacher_id, checkin_type, checkin_code, title, gesture_pattern, end_time, allow_makeup, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE), ?, NOW())",
                    scheduleType, scheduleId, teacherId, checkinType, checkinCode, title, gesturePattern, durationMinutes, allowMakeup
                );
            } else {
                jdbcTemplate.update(
                    "INSERT INTO course_checkin (schedule_type, schedule_id, teacher_id, checkin_type, checkin_code, title, gesture_pattern, allow_makeup, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())",
                    scheduleType, scheduleId, teacherId, checkinType, checkinCode, title, gesturePattern, allowMakeup
                );
            }

            result.put("code", 0);
            result.put("msg", "签到发布成功");
            if (checkinCode != null) {
                result.put("checkinCode", checkinCode);
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布签到失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 签到参与 ====================

    @PostMapping("/checkin/participate")
    public Map<String, Object> participateCheckin(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long checkinId = Long.parseLong(params.get("checkinId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());

            // 查询签到信息（不再限制 end_time）
            String sql = "SELECT * FROM course_checkin WHERE id = ?";
            Map<String, Object> checkin = jdbcTemplate.queryForMap(sql, checkinId);
            if (checkin == null || checkin.isEmpty()) {
                result.put("code", 500);
                result.put("msg", "签到不存在");
                return result;
            }

            // 检查签到状态
            if (!"active".equals(checkin.get("status"))) {
                result.put("code", 500);
                result.put("msg", "签到已关闭");
                return result;
            }

            // 检查是否已结束
            boolean isEnded = isCheckinEnded(checkin.get("status"), checkin.get("end_time"));

            // 如果已结束，检查是否允许补签
            String checkinStatus = "present";
            if (isEnded) {
                Object allowMakeupObj = checkin.get("allow_makeup");
                boolean allowMakeup = allowMakeupObj != null && Integer.parseInt(allowMakeupObj.toString()) == 1;
                if (!allowMakeup) {
                    result.put("code", 500);
                    result.put("msg", "签到已结束，不允许补签");
                    return result;
                }
                // 允许补签，状态为迟到
                checkinStatus = "late";
            }

            // 验证签到类型相关参数
            String checkinType = checkin.get("checkin_type").toString();

            if ("code".equals(checkinType)) {
                String codeInput = params.get("codeInput") != null ? params.get("codeInput").toString() : "";
                String storedCode = checkin.get("checkin_code") != null ? checkin.get("checkin_code").toString() : "";
                if (!storedCode.equals(codeInput)) {
                    result.put("code", 500);
                    result.put("msg", "签到码不正确");
                    return result;
                }
            }

            if ("gesture".equals(checkinType)) {
                String gestureInput = params.get("gestureInput") != null ? params.get("gestureInput").toString() : "";
                String storedGesture = checkin.get("gesture_pattern") != null ? checkin.get("gesture_pattern").toString() : "";
                if (!storedGesture.equals(gestureInput)) {
                    result.put("code", 500);
                    result.put("msg", "手势不正确");
                    return result;
                }
            }

            String photoUrl = params.get("photoUrl") != null ? params.get("photoUrl").toString() : null;

            // 插入签到记录（包含状态字段）
            jdbcTemplate.update(
                "INSERT INTO course_checkin_record (checkin_id, student_id, photo_url, gesture_pattern, status, checkin_time) " +
                "VALUES (?, ?, ?, ?, ?, NOW())",
                checkinId, studentId,
                "photo".equals(checkinType) ? photoUrl : null,
                "gesture".equals(checkinType) ? params.get("gestureInput").toString() : null,
                checkinStatus
            );

            result.put("code", 0);
            result.put("msg", isEnded ? "补签成功（迟到）" : "签到成功");
        } catch (Exception e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("Duplicate entry")) {
                result.put("code", 500);
                result.put("msg", "您已经签到过了");
            } else {
                result.put("code", 500);
                result.put("msg", "签到失败: " + msg);
            }
        }
        return result;
    }

    // ==================== 签到记录 ====================

    @GetMapping("/checkin/records")
    public Map<String, Object> checkinRecords(@RequestParam Long checkinId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 获取签到信息
            String checkinSql = "SELECT * FROM course_checkin WHERE id = ?";
            Map<String, Object> checkin = jdbcTemplate.queryForMap(checkinSql, checkinId);

            // 2. 获取该签到对应的所有学生（兼容新旧格式：type:id 和纯数字）
            Long scheduleId = Long.parseLong(checkin.get("schedule_id").toString());
            String scheduleType = checkin.get("schedule_type") != null ? checkin.get("schedule_type").toString() : "";
            
            // 同时兼容 type:id 格式和纯数字格式
            String studentSql;
            Object[] studentParams;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                studentSql = "SELECT cs.student_id, u.no, u.name FROM course_student cs " +
                             "JOIN user u ON cs.student_id = u.id " +
                             "WHERE cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                             "OR cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?) " +
                             "OR cs.schedule_ids LIKE CONCAT(?, ':', ?, ',%') " +
                             "OR cs.schedule_ids LIKE CONCAT(?, ':', ?) " +
                             "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                             "OR cs.schedule_ids = ?";
                studentParams = new Object[]{
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleId, scheduleId
                };
            } else {
                // 旧数据无 schedule_type 时降级为仅按 ID 匹配（兼容）
                studentSql = "SELECT cs.student_id, u.no, u.name FROM course_student cs " +
                             "JOIN user u ON cs.student_id = u.id " +
                             "WHERE cs.schedule_ids LIKE CONCAT('%,:', ?, ',%') " +
                             "OR cs.schedule_ids LIKE CONCAT('%,:', ?) " +
                             "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                             "OR cs.schedule_ids = ?";
                studentParams = new Object[]{scheduleId, scheduleId, scheduleId, scheduleId};
            }
            List<Map<String, Object>> allStudents = jdbcTemplate.queryForList(studentSql, studentParams);
            
            // 3. 查询所有签到记录
            String recordSql = "SELECT * FROM course_checkin_record WHERE checkin_id = ?";
            List<Map<String, Object>> records = jdbcTemplate.queryForList(recordSql, checkinId);
            
            // 4. 创建签到记录的映射（student_id -> record）
            Map<Long, Map<String, Object>> recordMap = new HashMap<>();
            for (Map<String, Object> record : records) {
                Long studentId = Long.parseLong(record.get("student_id").toString());
                recordMap.put(studentId, record);
            }
            
            // 5. 合并所有学生和签到记录
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Map<String, Object> student : allStudents) {
                Long studentId = Long.parseLong(student.get("student_id").toString());
                Map<String, Object> record = recordMap.get(studentId);
                
                Map<String, Object> item = new HashMap<>();
                item.put("student_id", studentId);
                item.put("no", student.get("no"));
                item.put("student_name", student.get("name"));
                
                if (record != null) {
                    // 有签到记录
                    item.put("id", record.get("id"));
                    item.put("status", record.get("status"));
                    item.put("checkin_time", record.get("checkin_time"));
                    item.put("photo_url", record.get("photo_url"));
                    item.put("gesture_pattern", record.get("gesture_pattern"));
                } else {
                    // 没有签到记录
                    item.put("status", null); // 前端会显示"未签到"
                    item.put("checkin_time", null);
                    item.put("photo_url", null);
                    item.put("gesture_pattern", null);
                }
                
                resultList.add(item);
            }
            
            // 6. 检查签到是否已结束且不允许补签，如果是则自动标记旷课
            Object allowMakeupObj = checkin.get("allow_makeup");
            boolean isEnded = isCheckinEnded(checkin.get("status"), checkin.get("end_time"));
            boolean allowMakeup = allowMakeupObj != null && Integer.parseInt(allowMakeupObj.toString()) == 1;
            
            if (isEnded && !allowMakeup) {
                // 为未签到的学生自动创建旷课记录
                for (Map<String, Object> item : resultList) {
                    if (item.get("status") == null) {
                        Long studentId = Long.parseLong(item.get("student_id").toString());
                        String insertSql = "INSERT INTO course_checkin_record (checkin_id, student_id, status, checkin_time) VALUES (?, ?, 'absent', NOW())";
                        jdbcTemplate.update(insertSql, checkinId, studentId);
                        item.put("status", "absent");
                    }
                }
            }
            
            result.put("code", 0);
            result.put("msg", "success");
            checkin.put("is_ended", isEnded);
            result.put("detail", checkin);           // 小程序前端需要：签到详情信息
            result.put("records", resultList);        // 小程序前端需要：学生签到记录列表
            result.put("data", resultList);           // Web端兼容：学生列表
            result.put("allow_makeup", allowMakeup);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取签到记录失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 学生签到状态 ====================

    @GetMapping("/checkin/studentStatus")
    public Map<String, Object> studentCheckinStatus(@RequestParam Long checkinId, @RequestParam Long studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            String sql = "SELECT * FROM course_checkin_record WHERE checkin_id = ? AND student_id = ?";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, checkinId, studentId);
            Map<String, Object> data = new HashMap<>();
            if (list != null && !list.isEmpty()) {
                data.put("checkedIn", true);
                data.put("record", list.get(0));
            } else {
                data.put("checkedIn", false);
            }
            result.put("code", 0);
            result.put("data", data);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 关闭签到 ====================

    @PostMapping("/checkin/close")
    public Map<String, Object> closeCheckin(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long checkinId = Long.parseLong(params.get("checkinId").toString());
            
            // 关闭签到
            jdbcTemplate.update("UPDATE course_checkin SET status = 'closed' WHERE id = ? AND status = 'active'", checkinId);
            
            // 获取签到信息
            String checkinSql = "SELECT * FROM course_checkin WHERE id = ?";
            Map<String, Object> checkin = jdbcTemplate.queryForMap(checkinSql, checkinId);
            
            // 获取该签到对应的所有学生（兼容新旧格式）
            Long scheduleId = Long.parseLong(checkin.get("schedule_id").toString());
            String scheduleType = checkin.get("schedule_type") != null ? checkin.get("schedule_type").toString() : "";
            
            String studentSql;
            Object[] studentParams;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                studentSql = "SELECT student_id FROM course_student WHERE " +
                    "schedule_ids LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                    "OR schedule_ids LIKE CONCAT('%,', ?, ':', ?) " +
                    "OR schedule_ids LIKE CONCAT(?, ':', ?, ',%') " +
                    "OR schedule_ids LIKE CONCAT(?, ':', ?) " +
                    "OR schedule_ids LIKE CONCAT(?, ',%') " +
                    "OR schedule_ids = ?";
                studentParams = new Object[]{
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleId, scheduleId
                };
            } else {
                studentSql = "SELECT student_id FROM course_student WHERE " +
                    "schedule_ids LIKE CONCAT('%,:', ?, ',%') " +
                    "OR schedule_ids LIKE CONCAT('%,:', ?) " +
                    "OR schedule_ids LIKE CONCAT(?, ',%') " +
                    "OR schedule_ids = ?";
                studentParams = new Object[]{scheduleId, scheduleId, scheduleId, scheduleId};
            }
            List<Map<String, Object>> students = jdbcTemplate.queryForList(studentSql, studentParams);
            
            // 为未签到的学生自动创建旷课记录
            for (Map<String, Object> student : students) {
                Long studentId = Long.parseLong(student.get("student_id").toString());
                String existSql = "SELECT id FROM course_checkin_record WHERE checkin_id = ? AND student_id = ?";
                List<Map<String, Object>> existList = jdbcTemplate.queryForList(existSql, checkinId, studentId);
                if (existList.isEmpty()) {
                    String insertSql = "INSERT INTO course_checkin_record (checkin_id, student_id, status, checkin_time) VALUES (?, ?, 'absent', NOW())";
                    jdbcTemplate.update(insertSql, checkinId, studentId);
                }
            }
            
            result.put("code", 0);
            result.put("msg", "签到已关闭");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "关闭签到失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 教师代签 ====================

    @PostMapping("/checkin/teacherSign")
    public Map<String, Object> teacherSign(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long checkinId = Long.parseLong(params.get("checkinId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());
            
            // 检查是否已存在记录
            String existSql = "SELECT id FROM course_checkin_record WHERE checkin_id = ? AND student_id = ?";
            List<Map<String, Object>> existList = jdbcTemplate.queryForList(existSql, checkinId, studentId);
            
            if (!existList.isEmpty()) {
                // 如果已存在，更新状态为出勤
                String updateSql = "UPDATE course_checkin_record SET status = 'present', checkin_time = NOW() WHERE checkin_id = ? AND student_id = ?";
                jdbcTemplate.update(updateSql, checkinId, studentId);
            } else {
                // 如果不存在，插入新记录
                String insertSql = "INSERT INTO course_checkin_record (checkin_id, student_id, status, checkin_time) VALUES (?, ?, 'present', NOW())";
                jdbcTemplate.update(insertSql, checkinId, studentId);
            }
            
            result.put("code", 0);
            result.put("msg", "代签成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "代签失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 修改签到状态 ====================

    @PostMapping("/checkin/updateStatus")
    public Map<String, Object> updateCheckinStatus(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long checkinId = Long.parseLong(params.get("checkinId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());
            String newStatus = params.get("status").toString();
            
            // 验证状态值
            if (!"present".equals(newStatus) && !"late".equals(newStatus) && 
                !"early_leave".equals(newStatus) && !"absent".equals(newStatus)) {
                result.put("code", 400);
                result.put("msg", "无效的签到状态");
                return result;
            }
            
            // 检查是否已存在记录
            String existSql = "SELECT id FROM course_checkin_record WHERE checkin_id = ? AND student_id = ?";
            List<Map<String, Object>> existList = jdbcTemplate.queryForList(existSql, checkinId, studentId);
            
            if (!existList.isEmpty()) {
                // 如果已存在，更新状态
                String updateSql = "UPDATE course_checkin_record SET status = ?, checkin_time = NOW() WHERE checkin_id = ? AND student_id = ?";
                jdbcTemplate.update(updateSql, newStatus, checkinId, studentId);
            } else {
                // 如果不存在，插入新记录
                String insertSql = "INSERT INTO course_checkin_record (checkin_id, student_id, status, checkin_time) VALUES (?, ?, ?, NOW())";
                jdbcTemplate.update(insertSql, checkinId, studentId, newStatus);
            }
            
            result.put("code", 0);
            result.put("msg", "状态修改成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "修改状态失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 二维码生成 ====================

    @GetMapping(value = "/checkin/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] generateQrcode(@RequestParam Long checkinId) {
        try {
            String content = String.valueOf(checkinId);
            return generateQrCodeImage(content, 250);
        } catch (Exception e) {
            // 返回空白图片
            BufferedImage img = new BufferedImage(250, 250, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 250, 250);
            g.setColor(Color.RED);
            g.drawString("生成失败", 80, 130);
            g.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                ImageIO.write(img, "png", baos);
            } catch (Exception ex) { /* ignore */ }
            return baos.toByteArray();
        }
    }

    /**
     * 使用 ZXing 生成标准 QR 码
     */
    private byte[] generateQrCodeImage(String text, int size) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix bitMatrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return baos.toByteArray();
    }

    // ==================== 作业（增加 schedule_type 支持） ====================

    @PostMapping("/homework/delete")
    public Map<String, Object> deleteHomework(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long id = Long.parseLong(params.get("id").toString());
            jdbcTemplate.update("DELETE FROM course_homework WHERE id = ?", id);
            result.put("code", 0);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/homework/submit")
    public Map<String, Object> submitHomework(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long homeworkId = Long.parseLong(params.get("homeworkId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());
            String content = params.get("content") != null ? params.get("content").toString() : "";
            String fileUrl = params.get("fileUrl") != null ? params.get("fileUrl").toString() : null;

            // 检查是否已提交，以及提交状态
            String existSql = "SELECT id, status FROM course_homework_submission WHERE homework_id = ? AND student_id = ?";
            List<Map<String, Object>> existList = jdbcTemplate.queryForList(existSql, homeworkId, studentId);
            if (!existList.isEmpty()) {
                String status = existList.get(0).get("status") != null ? existList.get(0).get("status").toString() : "submitted";
                if ("submitted".equals(status) || "graded".equals(status)) {
                    result.put("code", 403);
                    result.put("msg", "作业已提交，无法修改");
                    return result;
                }
                // status='returned' 时允许重新提交
                jdbcTemplate.update(
                    "UPDATE course_homework_submission SET content = ?, file_url = ?, status = 'submitted', submitted_at = NOW() WHERE homework_id = ? AND student_id = ?",
                    content, fileUrl, homeworkId, studentId
                );
                result.put("code", 0);
                result.put("msg", "作业已重新提交");
            } else {
                jdbcTemplate.update(
                    "INSERT INTO course_homework_submission (homework_id, student_id, content, file_url, status, submitted_at) VALUES (?, ?, ?, ?, 'submitted', NOW())",
                    homeworkId, studentId, content, fileUrl
                );
                result.put("code", 0);
                result.put("msg", "提交成功");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "提交失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/homework/studentStatus")
    public Map<String, Object> homeworkStudentStatus(@RequestParam Long homeworkId, @RequestParam Long studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            String sql = "SELECT * FROM course_homework_submission WHERE homework_id = ? AND student_id = ?";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, homeworkId, studentId);
            result.put("code", 0);
            result.put("submitted", !list.isEmpty());
            result.put("submission", list.isEmpty() ? null : list.get(0));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取状态失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/homework/submissions")
    public Map<String, Object> homeworkSubmissions(@RequestParam Long homeworkId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取作业信息，拿到 scheduleId 和 scheduleType
            String hwSql = "SELECT schedule_id, schedule_type FROM course_homework WHERE id = ?";
            List<Map<String, Object>> hwList = jdbcTemplate.queryForList(hwSql, homeworkId);
            if (hwList.isEmpty()) {
                result.put("code", 404);
                result.put("msg", "作业不存在");
                return result;
            }
            Map<String, Object> hw = hwList.get(0);
            Long scheduleId = Long.parseLong(hw.get("schedule_id").toString());
            String scheduleType = hw.get("schedule_type") != null ? hw.get("schedule_type").toString() : "";
            
            String sql;
            Object[] params;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                // 精确匹配 type:id 格式，防止不同类型课程ID相同时串数据
                sql = "SELECT cs.student_id, u.no, u.name, " +
                      "sub.id AS submission_id, sub.content AS submission_content, sub.file_url AS submission_file_url, " +
                      "sub.submitted_at, sub.status AS submission_status, sub.score, sub.comment " +
                      "FROM course_student cs " +
                      "JOIN user u ON cs.student_id = u.id " +
                      "LEFT JOIN course_homework_submission sub ON sub.homework_id = ? AND sub.student_id = cs.student_id " +
                      "WHERE cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                      "OR cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?) " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ':', ?, ',%') " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ':', ?) " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                      "OR cs.schedule_ids = ? " +
                      "ORDER BY u.no";
                params = new Object[]{homeworkId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleId, scheduleId};
            } else {
                // 旧数据降级
                sql = "SELECT cs.student_id, u.no, u.name, " +
                      "sub.id AS submission_id, sub.content AS submission_content, sub.file_url AS submission_file_url, " +
                      "sub.submitted_at, sub.status AS submission_status, sub.score, sub.comment " +
                      "FROM course_student cs " +
                      "JOIN user u ON cs.student_id = u.id " +
                      "LEFT JOIN course_homework_submission sub ON sub.homework_id = ? AND sub.student_id = cs.student_id " +
                      "WHERE cs.schedule_ids LIKE CONCAT('%,:', ?, ',%') " +
                      "OR cs.schedule_ids LIKE CONCAT('%,:', ?) " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                      "OR cs.schedule_ids = ? " +
                      "ORDER BY u.no";
                params = new Object[]{homeworkId, scheduleId, scheduleId, scheduleId, scheduleId};
            }
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, params);
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取提交列表失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/homework/grade")
    public Map<String, Object> gradeHomework(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long submissionId = Long.parseLong(params.get("submissionId").toString());
            Double score = params.get("score") != null ? Double.parseDouble(params.get("score").toString()) : null;
            String comment = params.get("comment") != null ? params.get("comment").toString() : null;

            jdbcTemplate.update(
                "UPDATE course_homework_submission SET score = ?, comment = ?, status = 'graded' WHERE id = ?",
                score, comment, submissionId
            );
            result.put("code", 0);
            result.put("msg", "评分成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "评分失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/homework/return")
    public Map<String, Object> returnHomework(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long submissionId = Long.parseLong(params.get("submissionId").toString());
            String comment = params.get("comment") != null ? params.get("comment").toString() : null;

            jdbcTemplate.update(
                "UPDATE course_homework_submission SET status = 'returned', score = NULL, comment = ? WHERE id = ?",
                comment, submissionId
            );
            result.put("code", 0);
            result.put("msg", "已打回");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "打回失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/homework/mySubmission")
    public Map<String, Object> mySubmission(@RequestParam Long homeworkId, @RequestParam Long studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            String sql = "SELECT sub.*, hw.title AS homework_title, hw.allow_late_submission " +
                         "FROM course_homework_submission sub " +
                         "JOIN course_homework hw ON sub.homework_id = hw.id " +
                         "WHERE sub.homework_id = ? AND sub.student_id = ?";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, homeworkId, studentId);
            result.put("code", 0);
            result.put("submitted", !list.isEmpty());
            result.put("submission", list.isEmpty() ? null : list.get(0));
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取提交详情失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 考试（增加 schedule_type 支持，见文件末尾） ====================

    // ==================== 讨论 ====================

    private void ensureDiscussionTable() {
        jdbcTemplate.execute(
            "CREATE TABLE IF NOT EXISTS `course_discussion` (" +
            "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "`schedule_type` VARCHAR(30) DEFAULT 'centralized'," +
            "`schedule_id` BIGINT NOT NULL," +
            "`teacher_id` BIGINT NOT NULL," +
            "`title` VARCHAR(200)," +
            "`content` TEXT," +
            "`status` VARCHAR(20) DEFAULT 'active'," +
            "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );
        try { jdbcTemplate.execute("ALTER TABLE `course_discussion` ADD COLUMN `schedule_type` VARCHAR(30) DEFAULT 'centralized'"); } catch (Exception e) {}
        try { jdbcTemplate.execute("ALTER TABLE `course_discussion` ADD COLUMN `status` VARCHAR(20) DEFAULT 'active'"); } catch (Exception e) {}
    }

    @GetMapping("/discussion/list")
    public Map<String, Object> discussionList(@RequestParam Long scheduleId, @RequestParam(required = false) String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            ensureDiscussionTable();
            List<Map<String, Object>> list;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                // 精确匹配，防止不同类型课程ID相同时串数据
                list = jdbcTemplate.queryForList(
                    "SELECT * FROM course_discussion WHERE schedule_type = ? AND schedule_id = ? ORDER BY created_at DESC",
                    scheduleType, scheduleId);
            } else {
                // 未传 scheduleType 时仅按 ID 查询（兼容旧调用方）
                list = jdbcTemplate.queryForList(
                    "SELECT * FROM course_discussion WHERE schedule_id = ? ORDER BY created_at DESC",
                    scheduleId);
            }
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取讨论列表失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/discussion/create")
    public Map<String, Object> createDiscussion(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            Long teacherId = Long.parseLong(params.get("teacherId").toString());
            Object scheduleTypeObj = params.get("scheduleType");
            String scheduleType = (scheduleTypeObj == null || scheduleTypeObj.toString().trim().isEmpty()) 
                ? "centralized" : scheduleTypeObj.toString();
            System.out.println("[createDiscussion] 接收到的scheduleType参数: '" + scheduleTypeObj + "', 使用值: '" + scheduleType + "'");
            String title = params.get("title").toString();
            String content = params.get("content") != null ? params.get("content").toString() : "";

            ensureDiscussionTable();
            jdbcTemplate.update(
                "INSERT INTO course_discussion (schedule_type, schedule_id, teacher_id, title, content, created_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW())",
                scheduleType, scheduleId, teacherId, title, content
            );

            result.put("code", 0);
            result.put("msg", "讨论发布成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布讨论失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/discussion/close")
    public Map<String, Object> closeDiscussion(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long id = Long.parseLong(params.get("discussionId").toString());
            ensureDiscussionTable();
            jdbcTemplate.update("UPDATE course_discussion SET status = 'closed' WHERE id = ?", id);
            result.put("code", 0);
            result.put("msg", "讨论已关闭");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "关闭失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/discussion/delete")
    public Map<String, Object> deleteDiscussion(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long id = Long.parseLong(params.get("id").toString());
            ensureDiscussionTable();
            jdbcTemplate.update("DELETE FROM course_discussion WHERE id = ?", id);
            result.put("code", 0);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/discussion/detail")
    public Map<String, Object> discussionDetail(@RequestParam Long discussionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ensureDiscussionTable();
            // 获取讨论信息
            String detailSql = "SELECT * FROM course_discussion WHERE id = ?";
            List<Map<String, Object>> detailList = jdbcTemplate.queryForList(detailSql, discussionId);
            if (detailList.isEmpty()) {
                result.put("code", 404);
                result.put("msg", "讨论不存在");
                return result;
            }
            Map<String, Object> detail = detailList.get(0);

            // 获取该课程的学生（用于显示参与情况）
            Long scheduleId = Long.parseLong(detail.get("schedule_id").toString());
            String scheduleType = detail.get("schedule_type") != null ? detail.get("schedule_type").toString() : "";
            
            String studentSql;
            Object[] studentParams;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                studentSql = "SELECT cs.student_id, u.no, u.name FROM course_student cs " +
                           "JOIN user u ON cs.student_id = u.id " +
                           "WHERE cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                           "OR cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?) " +
                           "OR cs.schedule_ids LIKE CONCAT(?, ':', ?, ',%') " +
                           "OR cs.schedule_ids LIKE CONCAT(?, ':', ?) " +
                           "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                           "OR cs.schedule_ids = ?";
                studentParams = new Object[]{
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleId, scheduleId
                };
            } else {
                studentSql = "SELECT cs.student_id, u.no, u.name FROM course_student cs " +
                           "JOIN user u ON cs.student_id = u.id " +
                           "WHERE cs.schedule_ids LIKE CONCAT('%,:', ?, ',%') " +
                           "OR cs.schedule_ids LIKE CONCAT('%,:', ?) " +
                           "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                           "OR cs.schedule_ids = ?";
                studentParams = new Object[]{scheduleId, scheduleId, scheduleId, scheduleId};
            }
            List<Map<String, Object>> students = jdbcTemplate.queryForList(studentSql, studentParams);

            // 检查学生是否参与了（简单实现：暂无回复表，用空列表）
            List<Map<String, Object>> replies = new ArrayList<>();

            result.put("code", 0);
            result.put("msg", "success");
            result.put("detail", detail);
            result.put("students", students);
            result.put("replies", replies);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取详情失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 作业（增加 schedule_type 支持） ====================

    private void ensureHomeworkTable() {
        jdbcTemplate.execute(
            "CREATE TABLE IF NOT EXISTS `course_homework` (" +
            "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "`schedule_type` VARCHAR(30) DEFAULT 'centralized' COMMENT '课程来源类型'," +
            "`schedule_id` BIGINT NOT NULL," +
            "`teacher_id` BIGINT NOT NULL," +
            "`title` VARCHAR(200)," +
            "`content` TEXT," +
            "`file_url` VARCHAR(500)," +
            "`deadline` DATETIME," +
            "`allow_late_submission` TINYINT DEFAULT 0," +
            "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );
        try { jdbcTemplate.execute("ALTER TABLE `course_homework` ADD COLUMN `schedule_type` VARCHAR(30) DEFAULT 'centralized'"); } catch (Exception e) {}
    }

    @GetMapping("/homework/list")
    public Map<String, Object> homeworkList(@RequestParam Long scheduleId, @RequestParam(required = false) String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            ensureHomeworkTable();
            List<Map<String, Object>> list;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                // 精确匹配，防止不同类型课程ID相同时串数据
                list = jdbcTemplate.queryForList(
                    "SELECT *, 'homework' AS item_type FROM course_homework WHERE schedule_type = ? AND schedule_id = ? ORDER BY created_at DESC",
                    scheduleType, scheduleId);
            } else {
                // 未传 scheduleType 时仅按 ID 查询（兼容旧调用方）
                list = jdbcTemplate.queryForList(
                    "SELECT *, 'homework' AS item_type FROM course_homework WHERE schedule_id = ? ORDER BY created_at DESC",
                    scheduleId);
            }
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取作业列表失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/homework/create")
    public Map<String, Object> createHomework(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            Long teacherId = Long.parseLong(params.get("teacherId").toString());
            Object scheduleTypeObj = params.get("scheduleType");
            String scheduleType = (scheduleTypeObj == null || scheduleTypeObj.toString().trim().isEmpty()) 
                ? "centralized" : scheduleTypeObj.toString();
            System.out.println("[createHomework] 接收到的scheduleType参数: '" + scheduleTypeObj + "', 使用值: '" + scheduleType + "'");
            String title = params.get("title").toString();
            String content = params.get("content") != null ? params.get("content").toString() : "";
            String deadline = params.get("deadline") != null ? params.get("deadline").toString() : null;
            String fileUrl = params.get("fileUrl") != null ? params.get("fileUrl").toString() : null;
            Boolean allowLateSubmission = params.get("allowLateSubmission") != null && (Boolean) params.get("allowLateSubmission");

            ensureHomeworkTable();
            jdbcTemplate.update(
                "INSERT INTO course_homework (schedule_type, schedule_id, teacher_id, title, content, file_url, deadline, allow_late_submission, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())",
                scheduleType, scheduleId, teacherId, title, content, fileUrl, deadline, allowLateSubmission
            );

            result.put("code", 0);
            result.put("msg", "作业发布成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布作业失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 考试（增加 schedule_type 支持） ====================

    private void ensureExamTable() {
        jdbcTemplate.execute(
            "CREATE TABLE IF NOT EXISTS `course_exam` (" +
            "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "`schedule_type` VARCHAR(30) DEFAULT 'centralized' COMMENT '课程来源类型'," +
            "`schedule_id` BIGINT NOT NULL," +
            "`teacher_id` BIGINT NOT NULL," +
            "`title` VARCHAR(200)," +
            "`content` TEXT," +
            "`exam_date` DATETIME," +
            "`duration` INT DEFAULT NULL," +
            "`created_at` DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );
        try { jdbcTemplate.execute("ALTER TABLE `course_exam` ADD COLUMN `schedule_type` VARCHAR(30) DEFAULT 'centralized'"); } catch (Exception e) {}
    }

    @GetMapping("/exam/list")
    public Map<String, Object> examList(@RequestParam Long scheduleId, @RequestParam(required = false) String scheduleType) {
        Map<String, Object> result = new HashMap<>();
        try {
            ensureExamTable();
            List<Map<String, Object>> list;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                // 精确匹配，防止不同类型课程ID相同时串数据
                list = jdbcTemplate.queryForList(
                    "SELECT *, 'exam' AS item_type FROM course_exam WHERE schedule_type = ? AND schedule_id = ? ORDER BY created_at DESC",
                    scheduleType, scheduleId);
            } else {
                // 未传 scheduleType 时仅按 ID 查询（兼容旧调用方）
                list = jdbcTemplate.queryForList(
                    "SELECT *, 'exam' AS item_type FROM course_exam WHERE schedule_id = ? ORDER BY created_at DESC",
                    scheduleId);
            }
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取考试列表失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/exam/create")
    public Map<String, Object> createExam(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long scheduleId = Long.parseLong(params.get("scheduleId").toString());
            Long teacherId = Long.parseLong(params.get("teacherId").toString());
            Object scheduleTypeObj = params.get("scheduleType");
            String scheduleType = (scheduleTypeObj == null || scheduleTypeObj.toString().trim().isEmpty()) 
                ? "centralized" : scheduleTypeObj.toString();
            System.out.println("[createExam] 接收到的scheduleType参数: '" + scheduleTypeObj + "', 使用值: '" + scheduleType + "'");
            String title = params.get("title").toString();
            String content = params.get("content") != null ? params.get("content").toString() : "";
            String examDate = params.get("examDate") != null ? params.get("examDate").toString() : null;
            Integer duration = params.get("duration") != null ? Integer.parseInt(params.get("duration").toString()) : null;

            ensureExamTable();
            jdbcTemplate.update(
                "INSERT INTO course_exam (schedule_type, schedule_id, teacher_id, title, content, exam_date, duration, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())",
                scheduleType, scheduleId, teacherId, title, content, examDate, duration
            );

            result.put("code", 0);
            result.put("msg", "考试发布成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布考试失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 考试结果 ====================

    private void ensureExamSubmissionTable() {
        jdbcTemplate.execute(
            "CREATE TABLE IF NOT EXISTS `course_exam_submission` (" +
            "`id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "`exam_id` BIGINT NOT NULL," +
            "`student_id` BIGINT NOT NULL," +
            "`score` DOUBLE DEFAULT NULL," +
            "`comment` VARCHAR(500) DEFAULT NULL," +
            "`status` VARCHAR(20) DEFAULT 'submitted' COMMENT 'submitted/graded'," +
            "`submitted_at` DATETIME DEFAULT CURRENT_TIMESTAMP," +
            "UNIQUE KEY `uk_exam_student` (`exam_id`, `student_id`)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试成绩表'"
        );
    }

    @GetMapping("/exam/submissions")
    public Map<String, Object> examSubmissions(@RequestParam Long examId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取考试信息，拿到 scheduleId 和 scheduleType
            String examSql = "SELECT schedule_id, schedule_type FROM course_exam WHERE id = ?";
            List<Map<String, Object>> examList = jdbcTemplate.queryForList(examSql, examId);
            if (examList.isEmpty()) {
                result.put("code", 404);
                result.put("msg", "考试不存在");
                return result;
            }
            Map<String, Object> exam = examList.get(0);
            Long scheduleId = Long.parseLong(exam.get("schedule_id").toString());
            String scheduleType = exam.get("schedule_type") != null ? exam.get("schedule_type").toString() : "";

            ensureExamSubmissionTable();

            String sql;
            Object[] params;
            if (scheduleType != null && !scheduleType.isEmpty()) {
                sql = "SELECT cs.student_id, u.no, u.name, " +
                      "sub.id AS submission_id, sub.score, sub.comment, sub.status AS submission_status, sub.submitted_at " +
                      "FROM course_student cs " +
                      "JOIN user u ON cs.student_id = u.id " +
                      "LEFT JOIN course_exam_submission sub ON sub.exam_id = ? AND sub.student_id = cs.student_id " +
                      "WHERE cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?, ',%') " +
                      "OR cs.schedule_ids LIKE CONCAT('%,', ?, ':', ?) " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ':', ?, ',%') " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ':', ?) " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                      "OR cs.schedule_ids = ? " +
                      "ORDER BY u.no";
                params = new Object[]{examId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleType, scheduleId, scheduleType, scheduleId,
                    scheduleId, scheduleId};
            } else {
                sql = "SELECT cs.student_id, u.no, u.name, " +
                      "sub.id AS submission_id, sub.score, sub.comment, sub.status AS submission_status, sub.submitted_at " +
                      "FROM course_student cs " +
                      "JOIN user u ON cs.student_id = u.id " +
                      "LEFT JOIN course_exam_submission sub ON sub.exam_id = ? AND sub.student_id = cs.student_id " +
                      "WHERE cs.schedule_ids LIKE CONCAT('%,:', ?, ',%') " +
                      "OR cs.schedule_ids LIKE CONCAT('%,:', ?) " +
                      "OR cs.schedule_ids LIKE CONCAT(?, ',%') " +
                      "OR cs.schedule_ids = ? " +
                      "ORDER BY u.no";
                params = new Object[]{examId, scheduleId, scheduleId, scheduleId, scheduleId};
            }
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, params);
            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取考试结果失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/exam/grade")
    public Map<String, Object> gradeExam(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long examId = Long.parseLong(params.get("examId").toString());
            Long studentId = Long.parseLong(params.get("studentId").toString());
            Double score = params.get("score") != null ? Double.parseDouble(params.get("score").toString()) : null;
            String comment = params.get("comment") != null ? params.get("comment").toString() : null;

            ensureExamSubmissionTable();

            String existSql = "SELECT id FROM course_exam_submission WHERE exam_id = ? AND student_id = ?";
            List<Map<String, Object>> existList = jdbcTemplate.queryForList(existSql, examId, studentId);
            if (!existList.isEmpty()) {
                jdbcTemplate.update(
                    "UPDATE course_exam_submission SET score = ?, comment = ?, status = 'graded' WHERE exam_id = ? AND student_id = ?",
                    score, comment, examId, studentId
                );
            } else {
                jdbcTemplate.update(
                    "INSERT INTO course_exam_submission (exam_id, student_id, score, comment, status) VALUES (?, ?, ?, ?, 'graded')",
                    examId, studentId, score, comment
                );
            }

            result.put("code", 0);
            result.put("msg", "评分成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "评分失败: " + e.getMessage());
        }
        return result;
    }
}