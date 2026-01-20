package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员服务实体类
 */
@Data
@TableName("member_service")
public class MemberService {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 服务名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 服务描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 封面图片
     */
    @TableField("cover_image")
    private String coverImage;
    
    /**
     * 服务分类
     */
    @TableField("category")
    private String category;
    
    /**
     * 服务类型：free-免费 paid-付费
     */
    @TableField("service_type")
    private String serviceType;
    
    /**
     * 原价
     */
    @TableField("original_price")
    private BigDecimal originalPrice;
    
    /**
     * 会员价
     */
    @TableField("vip_price")
    private BigDecimal vipPrice;
    
    /**
     * 服务地点
     */
    @TableField("service_location")
    private String serviceLocation;
    
    /**
     * 服务时间
     */
    @TableField("service_time")
    private String serviceTime;
    
    /**
     * 是否需要预约：1-是 0-否
     */
    @TableField("booking_required")
    private Integer bookingRequired;
    
    /**
     * 预约电话
     */
    @TableField("booking_phone")
    private String bookingPhone;
    
    /**
     * 使用次数
     */
    @TableField("usage_count")
    private Integer usageCount;
    
    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;
    
    /**
     * 状态：1-启用 0-禁用
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
