package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分兑换记录实体类
 */
@Data
@TableName("points_exchange_record")
public class PointsExchangeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 兑换单号
     */
    private String exchangeNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * 商品图片（冗余）
     */
    private String productImage;

    /**
     * 消耗积分
     */
    private Integer pointsCost;

    /**
     * 兑换数量
     */
    private Integer quantity;

    /**
     * 状态：0-待发货 1-已发货 2-已完成 3-已取消
     */
    private Integer status;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话
     */
    private String receiverPhone;

    /**
     * 收货地址
     */
    private String receiverAddress;

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 物流单号
     */
    private String logisticsNo;

    /**
     * 关联优惠券ID（虚拟商品）
     */
    private Long couponId;

    /**
     * 发放的用户优惠券ID
     */
    private Long userCouponId;

    /**
     * 备注
     */
    private String remark;
    
    /**
     * 兑换码（礼品类商品）
     */
    private String exchangeCode;
    
    /**
     * 兑换码状态：0-未核销 1-已核销
     */
    private Integer codeStatus;
    
    /**
     * 核销时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime verifyTime;
    
    /**
     * 核销人（管理员ID）
     */
    private Long verifyBy;

    /**
     * 兑换时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;

    // 状态常量
    public static final int STATUS_PENDING = 0;    // 待发货/处理中
    public static final int STATUS_SHIPPED = 1;    // 已发货
    public static final int STATUS_COMPLETED = 2;  // 已完成
    public static final int STATUS_CANCELLED = 3;  // 已取消
    public static final int STATUS_REFUNDED = 4;   // 已退回
    
    // 退回有效期（天）
    public static final int REFUND_VALID_DAYS = 7;
}
