package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户优惠券Mapper
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
    
    /**
     * 查询用户可用优惠券
     */
    @Select("SELECT uc.* FROM user_coupon uc " +
            "INNER JOIN coupon c ON uc.coupon_id = c.id " +
            "WHERE uc.user_id = #{userId} " +
            "AND uc.status = 0 " +
            "AND uc.expire_time > NOW() " +
            "AND c.status = 1 " +
            "AND (c.min_amount IS NULL OR c.min_amount <= #{orderAmount}) " +
            "ORDER BY c.amount DESC")
    List<UserCoupon> selectAvailableCoupons(Long userId, BigDecimal orderAmount);
    
    /**
     * 根据优惠券码查询
     */
    @Select("SELECT * FROM user_coupon WHERE coupon_code = #{couponCode}")
    UserCoupon selectByCouponCode(String couponCode);
}
