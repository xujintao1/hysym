package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 优惠券Mapper接口
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 更新状态
     */
    @Update("UPDATE coupon SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 增加已使用数量
     */
    @Update("UPDATE coupon SET used_count = used_count + 1 WHERE id = #{id} AND used_count < total_count")
    int incrementUsedCount(@Param("id") Long id);
}
