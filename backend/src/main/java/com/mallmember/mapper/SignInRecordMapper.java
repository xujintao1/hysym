package com.mallmember.mapper;

import com.mallmember.entity.SignInRecord;
import org.apache.ibatis.annotations.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 签到记录Mapper接口
 */
@Mapper
public interface SignInRecordMapper {
    
    /**
     * 插入签到记录
     */
    @Insert("INSERT INTO sign_in_record (user_id, sign_date, continuous_days, points_earned, create_time) " +
            "VALUES (#{userId}, #{signDate}, #{continuousDays}, #{pointsEarned}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SignInRecord record);
    
    /**
     * 根据ID查询
     */
    @Select("SELECT * FROM sign_in_record WHERE id = #{id}")
    SignInRecord selectById(Long id);
    
    /**
     * 查询用户今日是否已签到
     */
    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} AND sign_date = #{signDate}")
    SignInRecord selectByUserIdAndDate(@Param("userId") Long userId, @Param("signDate") LocalDate signDate);
    
    /**
     * 查询用户最近一次签到记录
     */
    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} ORDER BY sign_date DESC LIMIT 1")
    SignInRecord selectLatestByUserId(Long userId);
    
    /**
     * 查询用户签到记录列表
     */
    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} ORDER BY sign_date DESC LIMIT #{limit} OFFSET #{offset}")
    List<SignInRecord> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 统计用户总签到天数
     */
    @Select("SELECT COUNT(*) FROM sign_in_record WHERE user_id = #{userId}")
    int countByUserId(Long userId);
    
    /**
     * 查询用户连续签到天数
     */
    @Select("SELECT COALESCE(MAX(continuous_days), 0) FROM sign_in_record WHERE user_id = #{userId}")
    Integer selectMaxContinuousDays(Long userId);
}
