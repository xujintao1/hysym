package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.MemberUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 会员用户Mapper接口
 */
@Mapper
public interface MemberUserMapper extends BaseMapper<MemberUser> {
    
    /**
     * 通过手机号查询用户
     * @param phone 手机号
     * @return 用户信息
     */
    @Select("SELECT * FROM member_user WHERE phone = #{phone} AND status = 1 LIMIT 1")
    MemberUser selectByPhone(String phone);
    
    /**
     * 注销指定用户的所有会员卡（设置status=0）
     * 用于用户注销后重新激活时清理旧会员卡
     * @param userId 用户ID
     * @return 影响的行数
     */
    @Update("UPDATE member_card SET status = 0, balance = 0, updated_at = NOW() WHERE user_id = #{userId}")
    int cancelMemberCardsByUserId(Long userId);
    
    /**
     * 删除指定用户的所有积分记录
     * 用于用户注销后重新激活时清理旧积分记录
     * @param userId 用户ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM points_record WHERE user_id = #{userId}")
    int deletePointsRecordsByUserId(Long userId);
    
    /**
     * 删除指定用户的所有会员卡交易记录
     * 用于用户注销后重新激活时清理旧交易记录
     * @param userId 用户ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM member_card_transaction WHERE user_id = #{userId}")
    int deleteMemberCardTransactionsByUserId(Long userId);
    
    /**
     * 物理删除用户（绕过MyBatis Plus的逻辑删除）
     * @param id 用户ID
     * @return 影响的行数
     */
    @Delete("DELETE FROM member_user WHERE id = #{id}")
    int physicalDeleteById(Long id);
}
