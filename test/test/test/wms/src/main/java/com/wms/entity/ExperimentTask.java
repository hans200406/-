package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("experiment_task")
public class ExperimentTask {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("semester_id")
    private Integer semesterId;
    
    @TableField("major_id")
    private Integer majorId;
    
    @TableField("class_id")
    private Integer classId;
    
    @TableField("student_count")
    private Integer studentCount;
    
    @TableField("student_level")
    private String studentLevel;
    
    @TableField("course_id")
    private Integer courseId;
    
    @TableField("course_category")
    private String courseCategory;
    
    @TableField("is_independent")
    private Integer isIndependent;
    
    @TableField("total_exp_hours")
    private Integer totalExpHours;
    
    @TableField("semester_exp_hours")
    private Integer semesterExpHours;
    
    @TableField("total_practice_hours")
    private Integer totalPracticeHours;
    
    @TableField("semester_practice_hours")
    private Integer semesterPracticeHours;
    
    @TableField("total_training_hours")
    private Integer totalTrainingHours;
    
    @TableField("semester_training_hours")
    private Integer semesterTrainingHours;
    
    @TableField("organization_id")
    private Integer organizationId;
    
    @TableField("department_id")
    private Integer departmentId;
    
    @TableField("teacher_id")
    private Integer teacherId;
    
    @TableField("teacher_title")
    private String teacherTitle;
    
    @TableField("technician_id")
    private Integer technicianId;
    
    @TableField("technician_title")
    private String technicianTitle;
    
    @TableField("textbook_name")
    private String textbookName;
    
    @TableField("guidebook_name")
    private String guidebookName;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String semesterName;
    
    @TableField(exist = false)
    private String majorName;
    
    @TableField(exist = false)
    private String className;
    
    @TableField(exist = false)
    private String courseName;
    
    @TableField(exist = false)
    private String teacherName;
    
    @TableField(exist = false)
    private String technicianName;
    
    @TableField(exist = false)
    private String departmentName;
    
    @TableField(exist = false)
    private String organizationName;
}
