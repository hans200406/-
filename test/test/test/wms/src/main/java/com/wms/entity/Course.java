package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Course {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String courseCode;
    private String courseName;
    private String nature;
    private Double credit;
    private Integer totalHours;
    private Integer lectureHours;
    private Integer practiceHours;
    private Integer experimentHours;
    private Integer networkHours;
    private String semester;
    private String status;
}