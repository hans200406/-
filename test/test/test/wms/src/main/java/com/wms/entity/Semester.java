package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class Semester {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String semesterCode;
    private String semesterName;
    private String academicYear;
    private Integer semesterOrder;
    private Date startDate;
    private Date endDate;
    private Integer totalWeeks;
    private String currentSemester;
    private String status;
}