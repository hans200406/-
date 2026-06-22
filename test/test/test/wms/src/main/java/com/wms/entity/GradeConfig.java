package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("grade_config")
public class GradeConfig {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("schedule_id")
    private Long scheduleId;

    @TableField("regular_weight")
    private BigDecimal regularWeight;

    @TableField("exam_weight")
    private BigDecimal examWeight;

    @TableField("experiment_weight")
    private BigDecimal experimentWeight;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}