package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("edu_schedule")
public class Schedule implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("semester_id")
    private Long semesterId;

    @TableField("week_range")
    private String weekRange;

    @TableField("weekday")
    private Integer weekday;

    @TableField("section_id")
    private Long sectionId;

    @TableField("building_id")
    private Long buildingId;

    @TableField("room_id")
    private Long roomId;

    @TableField("major_id")
    private Long majorId;

    @TableField("class_id")
    private Long classId;

    @TableField("teacher_id")
    private Long teacherId;

    @TableField("course_id")
    private Long courseId;

    @TableField("schedule_type")
    private String scheduleType;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;

    @TableField(exist = false)
    private String roomName;

    @TableField(exist = false)
    private String buildingName;

    @TableField(exist = false)
    private String roomNumber;

    @TableField("created_at")
    private Date createdAt;

    @TableField(exist = false)
    private String semesterName;

    @TableField(exist = false)
    private String majorName;

    @TableField(exist = false)
    private String className;

    @TableField(exist = false)
    private String teacherName;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String sectionName;
}