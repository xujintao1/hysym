package com.mallmember.service;

import com.mallmember.entity.UserCoupon;
import com.mallmember.vo.UserCouponVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户优惠券服务接口
 */
public interface IUserCouponService {
    
    /**
     * 领取优惠券
     */
    boolean receiveCoupon(Long couponId, Long userId);
    
    /**
     * 领取优惠券（带来源）
     * @param source 来源：RECEIVE-领取 EXCHANGE-积分兑换 GIFT-赠送
     */
    boolean receiveCoupon(Long couponId, Long userId, String source);
    
    /**
     * 积分兑换发放优惠券（跳过限领检查，因为用积分购买不受领取限制）
     */
    boolean grantCouponForExchange(Long couponId, Long userId);
    
    /**
     * 我的优惠券列表
     */
    List<UserCouponVO> getMyCoupons(Long userId, Integer status);
    
    /**
     * 获取可用优惠券
     * @param userId 用户ID
     * @param orderAmount 订单金额
     * @param shopIds 店铺ID列表（逗号分隔），用于筛选店铺券
     */
    List<UserCouponVO> getAvailableCoupons(Long userId, BigDecimal orderAmount, String shopIds);
    
    /**
     * 使用优惠券
     */
    boolean useCoupon(Long userCouponId, Long orderId);
    
    /**
     * 退还优惠券
     */
    boolean returnCoupon(Long orderId);
    
    /**
     * 检查优惠券是否可以退款（未使用状态）
     */
    boolean canRefundCoupon(Long couponId, Long userId);
    
    /**
     * 删除用户的优惠券（用于退款）
     */
    void deleteUserCouponByCouponIdAndUserId(Long couponId, Long userId);
    
    /**
     * 标记优惠券为已作废（用于退款，保留记录便于审计）
     */
    void invalidateCouponForRefund(Long couponId, Long userId);
    
    /**
     * 获取领券中心已领取优惠券计数
     * 只统计从领券中心领取的（排除积分兑换），用于判断是否达到限领上限
     * @return Map<couponId, count>
     */
    Map<Long, Integer> getCenterReceivedCount(Long userId);
}
