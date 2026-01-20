package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.LotteryPrize;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 抽奖奖品Mapper
 */
@Mapper
public interface LotteryPrizeMapper extends BaseMapper<LotteryPrize> {
    
    /**
     * 增加已发放数量（原子操作）
     */
    @Update("UPDATE lottery_prize SET used_count = used_count + 1 WHERE id = #{prizeId} AND (stock IS NULL OR used_count < stock)")
    int incrementUsedCount(@Param("prizeId") Long prizeId);
}
