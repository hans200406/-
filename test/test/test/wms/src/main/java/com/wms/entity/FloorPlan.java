package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("floor_plan")
public class FloorPlan {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("building_id")
    private Integer buildingId;

    private Integer floor;

    @TableField("room_code")
    private String roomCode;

    private String type;

    @TableField("seat_count")
    private Integer seatCount;

    private String status;

    @TableField("floor_area")
    private String floorArea;

    @TableField("layout")
    private String layout;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String buildingName;
}