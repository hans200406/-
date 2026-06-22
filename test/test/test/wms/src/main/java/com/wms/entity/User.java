package com.wms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

@Data
public class User {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String no;
    private String name;
    private String password;
    private Integer age;
    private Integer sex;
    /** 角色ID，关联role表id（1=超级管理员SuperAdmin，2=教师Teacher，3=学生Student1） */
    private Integer roleId;
    private String phone;
    @TableField("isvalid")
    private String isValid;
    @TableField("org_id")
    private String orgId;
    @TableField("dept_id")
    private String deptId;
    
    private String title;
}
