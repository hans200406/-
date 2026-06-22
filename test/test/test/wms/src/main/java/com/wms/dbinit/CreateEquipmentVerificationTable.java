package com.wms.dbinit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CreateEquipmentVerificationTable implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            String checkTableSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'equipment_verification'";
            Integer count = jdbcTemplate.queryForObject(checkTableSql, Integer.class);
            
            if (count != null && count > 0) {
                String checkColumnSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment_verification' AND column_name = 'asset_no'";
                Integer columnCount = jdbcTemplate.queryForObject(checkColumnSql, Integer.class);
                
                String checkLastCalibrationDateSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment_verification' AND column_name = 'last_calibration_date'";
                Integer lastCalibrationDateCount = jdbcTemplate.queryForObject(checkLastCalibrationDateSql, Integer.class);
                
                String checkIdxAssetNoSql = "SELECT COUNT(*) FROM information_schema.statistics WHERE table_name = 'equipment_verification' AND index_name = 'idx_asset_no'";
                Integer idxAssetNoCount = jdbcTemplate.queryForObject(checkIdxAssetNoSql, Integer.class);
                
                if (columnCount == null || columnCount == 0 || lastCalibrationDateCount == null || lastCalibrationDateCount == 0 || idxAssetNoCount == null || idxAssetNoCount == 0) {
                    System.out.println("检测到 equipment_verification 表结构需要更新，正在重新创建...");
                    jdbcTemplate.execute("DROP TABLE equipment_verification");
                    createTable();
                } else {
                    System.out.println("equipment_verification 表已存在且结构正确");
                }
            } else {
                createTable();
            }
        } catch (Exception e) {
            System.err.println("初始化 equipment_verification 表时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void createTable() {
        String createTableSql = """
            CREATE TABLE `equipment_verification` (
              `asset_no` varchar(100) NOT NULL COMMENT '设备编码',
              `last_calibration_date` date DEFAULT NULL COMMENT '上一次检定日期',
              `next_verification_date` date DEFAULT NULL COMMENT '下一次检定日期',
              `reminder_enabled` tinyint(1) DEFAULT '0' COMMENT '是否启用提醒：0-禁用，1-启用',
              `reminder_days_before` int DEFAULT '30' COMMENT '提前多少天提醒',
              `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
              `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
              PRIMARY KEY (`asset_no`),
              KEY `idx_asset_no` (`asset_no`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备检定提醒表'
            """;
        
        jdbcTemplate.execute(createTableSql);
        System.out.println("成功创建 equipment_verification 表");
    }
}