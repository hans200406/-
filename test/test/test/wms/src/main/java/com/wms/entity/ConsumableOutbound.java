package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("consumable_outbound")
public class ConsumableOutbound {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String outboundNo;
    private String items;
    private String purpose;
    private String department;
    private String applicantName;
    private String applicantPhone;
    private Integer applicantId;
    private String advisorName;
    private String status;
    private String approverName;
    private String approvalRemark;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
