package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Menu {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String code;
    private String type;
    private String path;
    private Integer sort;
    private String isShow;
    private String status;
}
