package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("grade")
public class Grade {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("schedule_id")
    private Long scheduleId;

    @TableField("student_id")
    private Integer studentId;

    @TableField("regular_score")
    private BigDecimal regularScore;

    @TableField("exam_score")
    private BigDecimal examScore;

    @TableField("experiment_score")
    private BigDecimal experimentScore;

    @TableField("total_score")
    private BigDecimal totalScore;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}