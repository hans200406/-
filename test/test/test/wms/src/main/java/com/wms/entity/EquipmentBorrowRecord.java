package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("equipment_borrow_record")
public class EquipmentBorrowRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String applicationNo;
    private String applicantName;
    private String applicantPhone;
    private Integer applicantId;
    private String purpose;
    private String useLocation;
    private Integer equipmentCount;
    private LocalDateTime expectedReturnTime;
    private LocalDateTime actualReturnTime;
    private String status;
    private Integer requiresAdvisor;
    private Integer advisorId;
    private String advisorName;
    private String advisorApprovalStatus;
    private LocalDateTime advisorApprovalTime;
    private String advisorApprovalRemark;
    private Integer adminApproverId;
    private String adminApproverName;
    private LocalDateTime adminApprovalTime;
    private String adminApprovalRemark;
    private String receiverName;
    private LocalDateTime receiveTime;
    private String returnConfirmer;
    private LocalDateTime returnConfirmTime;
    private String inspectionResult;
    private String inspectionRemark;
    private LocalDateTime renewalApplyTime;
    private LocalDateTime renewalExpectedReturnTime;
    private String renewalApprovalStatus;
    private String renewalApprovalRemark;
    private Integer overdueFlag;
    private Integer overdueDays;
    private String remark;
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 设备明细列表（非数据库字段）
    @TableField(exist = false)
    private List<EquipmentBorrowItem> items;
}
