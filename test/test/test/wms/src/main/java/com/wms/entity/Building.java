package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("building")
public class Building {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("building_code")
    private String buildingCode;
    
    @TableField("building_name")
    private String buildingName;
    
    @TableField("campus_id")
    private Integer campusId;
    
    @TableField("floor_count")
    private Integer floorCount;
    
    @TableField("building_type")
    private String buildingType;
    
    @TableField("total_area")
    private String totalArea;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String campusName;
}
