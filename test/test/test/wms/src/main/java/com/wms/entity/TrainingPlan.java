package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("training_plan")
public class TrainingPlan {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("course_id")
    private Integer courseId;
    
    @TableField("organization_type")
    private String organizationType;
    
    @TableField("location")
    private String location;
    
    @TableField("purpose_requirements")
    private String purposeRequirements;
    
    @TableField("content_schedule")
    private String contentSchedule;
    
    @TableField("training_method")
    private String trainingMethod;
    
    @TableField("assessment_method")
    private String assessmentMethod;
    
    @TableField("quality_measures")
    private String qualityMeasures;
    
    @TableField("lab_center_opinion")
    private String labCenterOpinion;
    
    @TableField("department_opinion")
    private String departmentOpinion;
    
    @TableField("approval_status")
    private String approvalStatus;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private String courseCode;
    
    @TableField(exist = false)
    private String courseName;
}
