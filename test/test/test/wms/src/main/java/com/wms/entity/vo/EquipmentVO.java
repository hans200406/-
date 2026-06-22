package com.wms.entity.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EquipmentVO {
    private Integer id;
    private Integer equipmentId;
    private String assetNo;
    private String name;
    private String model;
    private String category;
    private String unit;
    private LocalDate purchaseDate;
    private String brand;
    private String serialNumber;
    private String specification;
    private String location;
    private String responsiblePerson;
    private Integer status;
    private Integer quantity;
    private String department;
    private String attachments;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private LocalDate lastCalibrationDate;
    private LocalDate nextVerificationDate;
    private Boolean reminderEnabled;
    private Integer reminderDaysBefore;
}