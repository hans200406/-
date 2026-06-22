package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("usage_record")
public class UsageRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String sourceType;
    private Long sourceId;
    private String department;
    private Date fillTime;
    private String roomName;
    private String buildingName;
    private String roomNumber;
    private Date useDate;
    private String courseOrProjectName;
    private String experimentName;
    private String experimentType;
    private BigDecimal plannedHours;
    private BigDecimal actualHours;
    private String className;
    private Integer expectedStudents;
    private Integer actualStudents;
    private String attendanceRecord;
    private String teachingRecord;
    private String equipmentRecord;
    private Integer fillerId;
    private String fillerName;
    private String status;
    private Date createdAt;
    private Date updatedAt;
    
    @TableField(exist = false)
    private String sourceTypeName;
    
    @TableField(exist = false)
    private String statusLabel;
}
