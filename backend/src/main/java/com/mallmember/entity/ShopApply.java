package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商户入驻申请实体
 */
@Data
@TableName("shop_apply")
public class ShopApply {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 申请用户ID
     */
    private Long userId;
    
    /**
     * 店铺名称
     */
    private String shopName;
    
    /**
     * 店铺分类
     */
    private String category;
    
    /**
     * 分类ID
     */
    private Integer categoryId;
    
    /**
     * 楼层
     */
    private String floor;
    
    /**
     * 店铺地址
     */
    private String address;
    
    /**
     * 详细位置
     */
    private String detailLocation;
    
    /**
     * 店铺位置（拼接字段，兼容旧数据）
     */
    private String location;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 店铺简介
     */
    private String description;
    
    /**
     * 营业执照图片
     */
    private String businessLicense;
    
    /**
     * 门头照片
     */
    private String storefrontImage;
    
    /**
     * 店铺Logo
     */
    private String shopLogo;
    
    /**
     * 负责人姓名
     */
    private String contactName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 申请状态：0-待审核 1-已通过 2-已拒绝 3-已解除
     */
    private Integer status;
    
    /**
     * 拒绝原因
     */
    private String rejectReason;
    
    /**
     * 审核人ID
     */
    private Long auditUserId;
    
    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;
    
    /**
     * 创建的店铺ID（审核通过后）
     */
    private Long shopId;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
