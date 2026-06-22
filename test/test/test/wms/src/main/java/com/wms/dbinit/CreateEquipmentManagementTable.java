package com.wms.dbinit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class CreateEquipmentManagementTable implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            // 检查表是否存在
            String checkTableSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'equipment_management'";
            Integer count = jdbcTemplate.queryForObject(checkTableSql, Integer.class);
            
            if (count == null || count == 0) {
                // 创建新表
                createNewTable();
            } else {
                // 检查表结构是否正确
                checkAndUpdateTable();
            }
        } catch (Exception e) {
            System.err.println("初始化 equipment_management 表时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void createNewTable() {
        String createTableSql = """
            CREATE TABLE `equipment_management` (
              `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
              `equipment_id` int NOT NULL COMMENT '关联设备主表ID',
              `asset_no` varchar(100) DEFAULT NULL COMMENT '设备编码',
              `status` int DEFAULT '0' COMMENT '状态：0-在库-可用，1-在库-待维修，2-在库-已预约，3-借出，4-送修，5-报废，6-丢失',
              `location` varchar(200) DEFAULT NULL COMMENT '位置',
              `responsible_person` varchar(100) DEFAULT NULL COMMENT '责任人',
              `attachments` text COMMENT '附件',
              `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
              `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
              PRIMARY KEY (`id`),
              UNIQUE KEY `uk_equipment_id` (`equipment_id`),
              UNIQUE KEY `uk_asset_no` (`asset_no`),
              KEY `idx_equipment_id` (`equipment_id`),
              KEY `idx_asset_no` (`asset_no`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备管理表'
            """;
        
        jdbcTemplate.execute(createTableSql);
        System.out.println("成功创建 equipment_management 表");
    }
    
    private void checkAndUpdateTable() {
        try {
            String checkColumnSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment_management' AND column_name = 'equipment_id'";
            Integer columnCount = jdbcTemplate.queryForObject(checkColumnSql, Integer.class);
            
            String checkAssetNoColumnSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'equipment_management' AND column_name = 'asset_no'";
            Integer assetNoColumnCount = jdbcTemplate.queryForObject(checkAssetNoColumnSql, Integer.class);
            
            String checkIdxAssetNoSql = "SELECT COUNT(*) FROM information_schema.statistics WHERE table_name = 'equipment_management' AND index_name = 'idx_asset_no'";
            Integer idxAssetNoCount = jdbcTemplate.queryForObject(checkIdxAssetNoSql, Integer.class);
            
            if (columnCount == null || columnCount == 0 || assetNoColumnCount == null || assetNoColumnCount == 0 || idxAssetNoCount == null || idxAssetNoCount == 0) {
                System.out.println("发现 equipment_management 表结构需要更新...");
                
                List<Map<String, Object>> existingData = null;
                try {
                    existingData = jdbcTemplate.queryForList("SELECT * FROM equipment_management");
                } catch (Exception e) {
                    System.out.println("无法获取旧数据，直接重建表");
                }
                
                jdbcTemplate.execute("DROP TABLE equipment_management");
                createNewTable();
            } else {
                System.out.println("equipment_management 表结构已存在且正常");
            }
        } catch (Exception e) {
            System.err.println("检查和更新表时出错: " + e.getMessage());
            try {
                jdbcTemplate.execute("DROP TABLE IF EXISTS equipment_management");
                createNewTable();
            } catch (Exception e2) {
                    System.err.println("重建表也失败: " + e2.getMessage());
            }
        }
    }
}
