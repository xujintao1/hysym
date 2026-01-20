package com.mallmember.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单VO
 */
@Data
public class OrderVO {
    
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;  // 用户名称
    private String userPhone; // 用户手机号
    private Long shopId;
    private String shopName;
    private String shopAddress;  // ✅ 店铺地址（用于到店自提）
    private String shopLocation; // ✅ 店铺位置（如：1F-1065）
    private Integer orderStatus;  // 订单状态：1待支付,2已支付,3已发货,4已完成,5已取消
    private Integer payStatus;    // 支付状态：0未支付,1已支付
    private Integer status;       // 兼容旧字段
    private String statusText;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;  // 实付金额
    private BigDecimal couponAmount;
    private BigDecimal actualAmount;
    private BigDecimal freight;  // ✅ 运费
    private BigDecimal discountAmount;  // ✅ 优惠金额
    private String paymentNo;
    private Integer paymentType;
    
    // ✅ 优惠券信息
    private Long couponId;  // 优惠券ID
    private String couponName;  // 优惠券名称
    private String couponCode;  // 优惠券代码
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime paymentTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime payTime;  // 支付时间
    
    private String buyerMessage;
    private String cancelReason;
    private Boolean hasPendingRefund;  // 是否有待审核的退款申请
    private Integer refundStatus;  // 退款状态：0-无退款,1-待审核,2-已同意,3-已拒绝,4-已退款
    private String refundAuditRemark;  // 退款审核备注（拒绝原因）
    
    // 物流信息
    private String logisticsCompany;
    private String logisticsNo;
    private Integer deliveryType;  // 配送方式：1快递配送,2到店自提
    private String pickupCode;  // 核销码（自提订单）
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime pickupExpireTime;  // 核销码有效期
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime deliveryTime;  // 发货时间
    
    // 收货地址信息
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    
    // 订单明细
    private List<OrderItemVO> items;
    
    // 时间信息
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime confirmTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime finishTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime cancelTime;  // 取消时间
    
    @Data
    public static class OrderItemVO {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private String skuName;  // SKU名称/规格
        private String specs;    // 规格（兼容字段）
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
