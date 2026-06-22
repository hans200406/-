package com.wms.dbinit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AddEquipmentCalibrationFields implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            String checkLastCalibrationSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment' AND column_name = 'last_calibration_date'";
            Integer lastCalibrationCount = jdbcTemplate.queryForObject(checkLastCalibrationSql, Integer.class);
            
            String checkNextCalibrationSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment' AND column_name = 'next_calibration_date'";
            Integer nextCalibrationCount = jdbcTemplate.queryForObject(checkNextCalibrationSql, Integer.class);
            
            String checkCalibrationReminderSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment' AND column_name = 'calibration_reminder'";
            Integer calibrationReminderCount = jdbcTemplate.queryForObject(checkCalibrationReminderSql, Integer.class);
            
            boolean needsUpdate = false;
            
            if (lastCalibrationCount == null || lastCalibrationCount == 0) {
                System.out.println("添加 last_calibration_date 字段到 equipment 表...");
                jdbcTemplate.execute("ALTER TABLE equipment ADD COLUMN last_calibration_date DATE COMMENT '上一次检定日期' AFTER calibration_reminder");
                needsUpdate = true;
            }
            
            if (nextCalibrationCount == null || nextCalibrationCount == 0) {
                System.out.println("添加 next_calibration_date 字段到 equipment 表...");
                jdbcTemplate.execute("ALTER TABLE equipment ADD COLUMN next_calibration_date DATE COMMENT '下一次检定日期' AFTER last_calibration_date");
                needsUpdate = true;
            }
            
            if (calibrationReminderCount == null || calibrationReminderCount == 0) {
                System.out.println("添加 calibration_reminder 字段到 equipment 表...");
                jdbcTemplate.execute("ALTER TABLE equipment ADD COLUMN calibration_reminder INT DEFAULT 0 COMMENT '检定提醒是否启用：0-禁用，1-启用' AFTER status");
                needsUpdate = true;
            }
            
            if (needsUpdate) {
                System.out.println("✅ equipment 表字段更新成功");
            } else {
                System.out.println("equipment 表字段已完整，无需更新");
            }
        } catch (Exception e) {
            System.err.println("更新 equipment 表字段时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}