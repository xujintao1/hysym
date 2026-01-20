package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.LotteryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 抽奖记录Mapper
 */
@Mapper
public interface LotteryRecordMapper extends BaseMapper<LotteryRecord> {
    
    /**
     * 统计用户今日抽奖次数
     */
    @Select("SELECT COUNT(*) FROM lottery_record WHERE user_id = #{userId} AND lottery_id = #{lotteryId} AND DATE(created_at) = CURDATE()")
    int countTodayByUser(@Param("userId") Long userId, @Param("lotteryId") Long lotteryId);
    
    /**
     * 统计用户总抽奖次数
     */
    @Select("SELECT COUNT(*) FROM lottery_record WHERE user_id = #{userId} AND lottery_id = #{lotteryId}")
    int countTotalByUser(@Param("userId") Long userId, @Param("lotteryId") Long lotteryId);
}
