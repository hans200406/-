package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("lab_reservation")
public class LabReservation implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("room_id")
    private Long roomId;

    @TableField("room_name")
    private String roomName;

    @TableField("building_id")
    private Long buildingId;

    @TableField("building_name")
    private String buildingName;

    @TableField("room_number")
    private String roomNumber;

    @TableField("semester_id")
    private Long semesterId;

    @TableField("week")
    private Integer week;

    @TableField("weekday")
    private Integer weekday;

    @TableField("section_id")
    private Long sectionId;

    @TableField("project_name")
    private String projectName;

    @TableField("project_category")
    private String projectCategory;

    @TableField("applicant_id")
    private Integer applicantId;

    @TableField("applicant_name")
    private String applicantName;

    @TableField("applicant_phone")
    private String applicantPhone;

    @TableField("project_manager")
    private String projectManager;

    @TableField("manager_phone")
    private String managerPhone;

    @TableField("participant_grade")
    private String participantGrade;

    @TableField("participant_class")
    private String participantClass;

    @TableField("participant_count")
    private Integer participantCount;

    @TableField("usage_date")
    private Date usageDate;

    @TableField("estimated_duration")
    private Integer estimatedDuration;

    @TableField("remark")
    private String remark;

    @TableField("apply_date")
    private Date applyDate;

    @TableField("status")
    private String status;

    @TableField("approver_id")
    private Integer approverId;

    @TableField("approver_name")
    private String approverName;

    @TableField("approve_date")
    private Date approveDate;

    @TableField("approve_remark")
    private String approveRemark;

    @TableField(exist = false)
    private String sectionName;

    @TableField(exist = false)
    private String semesterName;
}
