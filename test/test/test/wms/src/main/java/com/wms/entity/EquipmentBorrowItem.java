package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("equipment_borrow_item")
public class EquipmentBorrowItem {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer recordId;
    private Integer equipmentId;
    private String assetNo;
    private String equipmentName;
    private String equipmentModel;
    private Integer quantity;
    private String pickupStatus;
    private LocalDateTime pickupTime;
    private String returnStatus;
    private LocalDateTime returnTime;
    private String inspectionStatus;
    private String inspectionRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
