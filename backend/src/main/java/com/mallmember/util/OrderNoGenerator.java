package com.mallmember.util;

import cn.hutool.core.util.RandomUtil;

/**
 * 订单号生成器
 */
public class OrderNoGenerator {
    
    /**
     * 生成订单号
     * 格式: ORD + 时间戳 + 6位随机数
     */
    public static String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + RandomUtil.randomNumbers(6);
    }
    
    /**
     * 生成支付流水号
     * 格式: PAY + 时间戳 + 6位随机数
     */
    public static String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + RandomUtil.randomNumbers(6);
    }
    
    /**
     * 生成退款流水号
     * 格式: REF + 时间戳 + 6位随机数
     */
    public static String generateRefundNo() {
        return "REF" + System.currentTimeMillis() + RandomUtil.randomNumbers(6);
    }
    
    /**
     * 生成优惠券码
     * 格式: CPN + 时间戳后8位 + 8位随机字母数字
     */
    public static String generateCouponCode() {
        long timestamp = System.currentTimeMillis();
        String timestampStr = String.valueOf(timestamp).substring(5);
        return "CPN" + timestampStr + RandomUtil.randomString(8).toUpperCase();
    }
}
