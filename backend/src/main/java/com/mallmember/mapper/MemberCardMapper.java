package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.MemberCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 会员卡Mapper
 */
@Mapper
public interface MemberCardMapper extends BaseMapper<MemberCard> {

    /**
     * 根据用户ID查询会员卡（只查询有效的会员卡，status=1）
     */
    @Select("SELECT * FROM member_card WHERE user_id = #{userId} AND status = 1 LIMIT 1")
    MemberCard selectByUserId(@Param("userId") Long userId);

    /**
     * 根据卡号查询会员卡
     */
    @Select("SELECT * FROM member_card WHERE card_no = #{cardNo} LIMIT 1")
    MemberCard selectByCardNo(@Param("cardNo") String cardNo);
    
    /**
     * 根据用户ID查询会员卡（查询所有状态，用于开卡检查）
     */
    @Select("SELECT * FROM member_card WHERE user_id = #{userId} LIMIT 1")
    MemberCard selectByUserIdAllStatus(@Param("userId") Long userId);
}
