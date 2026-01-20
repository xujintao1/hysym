package com.mallmember.service;

import com.mallmember.entity.PaymentOrder;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 微信支付服务接口
 */
public interface WxPaymentService {

    /**
     * 创建会员卡充值支付订单
     * @param userId 用户ID
     * @param memberCardId 会员卡ID
     * @param amount 充值金额
     * @param openid 用户openid
     * @return 微信支付参数（供小程序调用wx.requestPayment）
     */
    Map<String, String> createRechargeOrder(Long userId, Long memberCardId, BigDecimal amount, String openid);

    /**
     * 创建商品订单支付
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param orderNo 订单号
     * @param amount 支付金额
     * @param openid 用户openid
     * @return 微信支付参数
     */
    Map<String, String> createOrderPayment(Long userId, Long orderId, String orderNo, BigDecimal amount, String openid);

    /**
     * 使用会员卡余额支付订单
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param orderNo 订单号
     * @param amount 支付金额
     * @return 支付结果
     */
    boolean payOrderWithBalance(Long userId, Long orderId, String orderNo, BigDecimal amount);

    /**
     * 处理微信支付回调
     * @param xmlData 微信回调XML数据
     * @return 处理结果XML
     */
    String handlePayNotify(String xmlData);

    /**
     * 处理微信退款回调
     * @param xmlData 微信回调XML数据
     * @return 处理结果XML
     */
    String handleRefundNotify(String xmlData);

    /**
     * 发起退款（会员卡退款）
     * @param paymentNo 支付订单号
     * @param refundAmount 退款金额
     * @param reason 退款原因
     * @return 退款结果
     */
    boolean refund(String paymentNo, BigDecimal refundAmount, String reason);

    /**
     * 查询支付订单
     * @param paymentNo 支付订单号
     * @return 支付订单
     */
    PaymentOrder getPaymentOrder(String paymentNo);

    /**
     * 关闭支付订单（超时未支付）
     * @param paymentNo 支付订单号
     * @return 关闭结果
     */
    boolean closePaymentOrder(String paymentNo);
    
    /**
     * 上报发货信息给微信（解决商户平台显示待发货问题）
     * @param transactionId 微信支付订单号
     * @param openid 用户openid
     * @param shippingMode 发货模式：VIRTUAL_GOODS-虚拟商品, PICKUP-自提
     * @return 是否成功
     */
    boolean uploadShippingInfo(String transactionId, String openid, String shippingMode);
}
