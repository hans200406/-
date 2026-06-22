
package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lab_reservation_approval")
public class ApprovalRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("reservation_id")
    private Long reservationId;

    @TableField("approver_id")
    private Integer approverId;

    @TableField("approver_name")
    private String approverName;

    @TableField("approval_status")
    private String approvalStatus;

    @TableField("approval_remark")
    private String approvalRemark;

    @TableField("approval_time")
    private Date approvalTime;

    @TableField("created_at")
    private Date createdAt;
}
