package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("experiment_project_offering")
public class ExperimentProjectOffering {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("task_id")
    private Integer taskId;
    
    @TableField("project_id")
    private Integer projectId;
    
    @TableField("week_range")
    private String weekRange;
    
    @TableField("week_day")
    private String weekDay;
    
    @TableField("section")
    private String section;
    
    @TableField("group_count")
    private Integer groupCount;
    
    @TableField("students_per_group")
    private Integer studentsPerGroup;
    
    @TableField("cycle_count")
    private Integer cycleCount;
    
    @TableField("experiment_requirement")
    private String experimentRequirement;
    
    @TableField("is_offered")
    private Integer isOffered;
    
    @TableField("not_offered_reason")
    private String notOfferedReason;
    
    @TableField("building_id")
    private Integer buildingId;
    
    @TableField("room_id")
    private Integer roomId;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String taskName;
    
    @TableField(exist = false)
    private String projectName;
    
    @TableField(exist = false)
    private String courseName;
    
    @TableField(exist = false)
    private String buildingName;
    
    @TableField(exist = false)
    private String roomNumber;
}
