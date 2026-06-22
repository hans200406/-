package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("equipment_verification")
public class EquipmentVerification {
    @TableId(type = IdType.INPUT)
    private String assetNo;
    
    private LocalDate lastCalibrationDate;
    private LocalDate nextVerificationDate;
    private Boolean reminderEnabled;
    private Integer reminderDaysBefore;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}