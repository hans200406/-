package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("consumable_inbound")
public class ConsumableInbound {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String inboundNo;
    private Integer consumableId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private String supplier;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private String operator;
    private String remark;
    private LocalDateTime createTime;
}
