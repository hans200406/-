package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String code;
    private String semester;
    private String course;
    @TableField("class")
    private String classField;
    private String teacher;
    @TableField("weekly_hours")
    private Integer weeklyHours;
    @TableField("start_week")
    private Integer startWeek;
    @TableField("end_week")
    private Integer endWeek;
    @TableField("assessment_method")
    private String assessmentMethod;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}