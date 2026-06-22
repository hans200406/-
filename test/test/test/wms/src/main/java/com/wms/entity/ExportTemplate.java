package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("export_template")
public class ExportTemplate {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String templateName;

    private String templateType;

    private String dataSource;

    private String description;

    private String referenceImage;

    private String fieldsJson;

    private Date createdAt;

    private Date updatedAt;
}
