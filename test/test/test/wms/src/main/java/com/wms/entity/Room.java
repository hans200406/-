package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("room_code")
    private String roomCode;
    
    @TableField("room_name")
    private String roomName;
    
    @TableField("room_number")
    private String roomNumber;
    
    @TableField("building_id")
    private Integer buildingId;
    
    private Integer floor;
    
    private String type;
    
    @TableField("seat_count")
    private Integer seatCount;
    
    private String area;
    
    private String layout;
    
    @TableField("lab_code")
    private String labCode;
    
    private Integer available;
    
    private Integer status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String buildingName;
}
