package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.PointsExchangeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 积分兑换记录Mapper
 */
@Mapper
public interface PointsExchangeRecordMapper extends BaseMapper<PointsExchangeRecord> {
    
    /**
     * 统计用户兑换某商品的有效数量
     * 排除已取消(3)和已退回(4)的订单，退回后可恢复兑换次数
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM points_exchange_record WHERE user_id = #{userId} AND product_id = #{productId} AND status NOT IN (3, 4)")
    Integer countUserExchanged(@Param("userId") Long userId, @Param("productId") Long productId);
}
