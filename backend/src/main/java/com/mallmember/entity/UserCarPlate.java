package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户车牌绑定实体类
 */
@Data
@TableName("user_car_plate")
public class UserCarPlate {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String plateNumber;
    
    private Integer isDefault;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
