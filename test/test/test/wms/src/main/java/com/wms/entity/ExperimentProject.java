package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("experiment_project")
public class ExperimentProject {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("course_id")
    private Integer courseId;
    
    @TableField("project_name")
    private String projectName;
    
    @TableField("experiment_hours")
    private Integer experimentHours;
    
    @TableField("experiment_category")
    private String experimentCategory;
    
    @TableField("experiment_requirement")
    private String experimentRequirement;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String courseCode;
    
    @TableField(exist = false)
    private String courseName;
}
