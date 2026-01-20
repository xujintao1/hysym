package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Coupon;

import java.util.List;
import java.util.Map;

/**
 * 优惠券服务接口
 */
public interface ICouponService extends IService<Coupon> {

    /**
     * 分页查询优惠券列表
     */
    Page<Coupon> listCoupons(int current, int size, String name, String type, Integer status);
    
    /**
     * 分页查询优惠券列表（带category过滤）
     */
    Page<Coupon> listCoupons(int current, int size, String name, String type, Integer status, String category);

    /**
     * 更新优惠券状态
     */
    boolean updateStatus(Long id, Integer status);

    /**
     * 增加已使用数量
     */
    boolean incrementUsedCount(Long id);
    
    /**
     * 获取新人优惠券列表
     */
    List<Coupon> getNewbieCoupons();
    
    /**
     * 获取用户优惠券列表
     */
    Map<String, Object> getUserCoupons(Long userId, Integer status, int page, int size);
    
    /**
     * 用户领取优惠券
     */
    boolean claimCoupon(Long userId, Long couponId);

    /**
     * 获取领券中心可领取优惠券列表
     * @param category 分类：CATEGORY-品类券, BRAND-品牌券, null-全部
     */
    Page<Coupon> getCenterCoupons(String category);

    /**
     * 批量更新优惠券展示状态
     */
    boolean batchUpdateShow(List<Long> ids, Integer isShown);

    /**
     * 获取优惠券统计信息
     */
    Map<String, Object> getStats();

    /**
     * 级联删除优惠券（同时删除用户已领取的记录）
     */
    boolean deleteCouponCascade(Long couponId);

    /**
     * 获取优惠券领取趋势数据
     * @param days 天数
     */
    List<Map<String, Object>> getCouponReceiveTrend(Integer days);
}
