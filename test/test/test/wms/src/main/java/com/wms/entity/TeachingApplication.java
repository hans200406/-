package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("teaching_application")
public class TeachingApplication {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Integer taskId;
    private String courseName;
    private String major;
    private String grade;
    private String className;
    private Integer teacherId;
    private String teacherName;
    private Long semesterId;
    private String weeks;
    private Integer weekday;
    private Integer sectionId;
    private Long expectedRoomId;
    private String expectedRoomName;
    private String remark;
    private String status;
    private Date applyDate;
    private Integer approverId;
    private String approverName;
    private Date approveDate;
    private String approveRemark;
    private Long scheduleId;
    private Date createdAt;
    private Date updatedAt;
    
    // 非数据库字段
    @TableField(exist = false)
    private String sectionName;
    
    @TableField(exist = false)
    private String weekdayLabel;
    
    @TableField(exist = false)
    private String statusLabel;
}
