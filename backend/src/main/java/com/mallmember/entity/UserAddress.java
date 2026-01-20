package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户地址实体类
 */
@Data
@TableName("user_addresses")
public class UserAddress {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 收货人姓名
     */
    @TableField("consignee")
    private String receiverName;
    
    /**
     * 收货人手机号
     */
    @TableField("phone")
    private String receiverPhone;
    
    /**
     * 省份
     */
    @TableField("province")
    private String province;
    
    /**
     * 城市
     */
    @TableField("city")
    private String city;
    
    /**
     * 区县
     */
    @TableField("district")
    private String district;
    
    /**
     * 详细地址
     */
    @TableField("address")
    private String detailAddress;
    
    /**
     * 邮政编码
     */
    @TableField("postal_code")
    private String postalCode;
    
    /**
     * 是否默认地址: 0否 1是
     */
    @TableField("is_default")
    private Integer isDefault;
    
    /**
     * 地址标签: home/company/school
     */
    @TableField(exist = false)
    private String tag;
    
    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updateTime;
}
