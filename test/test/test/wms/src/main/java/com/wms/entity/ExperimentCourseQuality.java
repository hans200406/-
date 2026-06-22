package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("experiment_course_quality")
public class ExperimentCourseQuality {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("task_id")
    private Integer taskId;
    
    @TableField("organization_id")
    private Integer organizationId;
    
    @TableField("course_id")
    private Integer courseId;
    
    @TableField("experiment_hours")
    private Integer experimentHours;
    
    @TableField("is_independent")
    private Integer isIndependent;
    
    @TableField("teacher_id")
    private Integer teacherId;
    
    @TableField("teacher_title")
    private String teacherTitle;
    
    @TableField("technician_id")
    private Integer technicianId;
    
    @TableField("technician_title")
    private String technicianTitle;
    
    @TableField("class_id")
    private Integer classId;
    
    @TableField("student_count")
    private Integer studentCount;
    
    @TableField("planned_experiment_count")
    private Integer plannedExperimentCount;
    
    @TableField("actual_experiment_count")
    private Integer actualExperimentCount;
    
    @TableField("not_offered_reasons")
    private String notOfferedReasons;
    
    @TableField("assessment_method")
    private String assessmentMethod;
    
    @TableField("assessment_count")
    private Integer assessmentCount;
    
    @TableField("assessment_time")
    private LocalDateTime assessmentTime;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String taskName;
    
    @TableField(exist = false)
    private String organizationName;
    
    @TableField(exist = false)
    private String courseName;
    
    @TableField(exist = false)
    private String teacherName;
    
    @TableField(exist = false)
    private String technicianName;
    
    @TableField(exist = false)
    private String className;
}