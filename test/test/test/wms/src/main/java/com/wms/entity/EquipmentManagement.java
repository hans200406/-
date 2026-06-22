package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("equipment_management")
public class EquipmentManagement {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer equipmentId;
    private String assetNo;
    private Integer status;
    private Integer quantity;
    private String location;
    private String responsiblePerson;
    private String attachments;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}