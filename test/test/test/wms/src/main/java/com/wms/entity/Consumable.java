package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("consumable")
public class Consumable {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String code;
    private String name;
    private String category;
    private String specification;
    private String unit;
    private Integer safetyStock;
    private Integer currentStock;
    private String location;
    private BigDecimal price;
    private String brand;
    private String attachments;
    private String description;
    private Integer status;
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
