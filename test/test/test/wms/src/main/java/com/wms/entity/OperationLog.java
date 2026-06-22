package com.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

@Data
@TableName("operation_log")
public class OperationLog {
    private Integer id;
    @TableField("user_no")
    private String userNo;
    private String module;
    private String operationType;
    private String requestUrl;
    private String ipAddress;
    @TableField("operation_time")
    private Date operateTime;
    private String requestMethod;
}