package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Department {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String code;
    private String name;
    private String organization;
    private Integer sort;
    private String status;
    private String remark;
}