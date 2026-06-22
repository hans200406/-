package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("equipment")
public class Equipment {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String assetNo;
    private String name;
    private String model;
    private String category;
    private String unit;
    private LocalDate purchaseDate;
    private String brand;
    private String serialNumber;
    private String specification;
    private BigDecimal price;
    private String fundSource;
    private Integer serviceLife;
    private String supplier;
    private String warrantyPeriod;
    private String location;
    private String responsiblePerson;
    private Integer status;
    private Integer quantity;
    private String department;
    private Integer isImportant;
    private String tags;
    private String attachments;
    private String description;
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private LocalDate lastCalibrationDate;
    private LocalDate nextCalibrationDate;
    private Integer calibrationReminder;
}
