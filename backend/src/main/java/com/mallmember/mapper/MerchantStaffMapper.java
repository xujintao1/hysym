package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.MerchantStaff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商户员工Mapper
 */
@Mapper
public interface MerchantStaffMapper extends BaseMapper<MerchantStaff> {

    /**
     * 查询用户所属的店铺ID
     */
    @Select("SELECT shop_id FROM merchant_staff WHERE user_id = #{userId} AND status = 1 LIMIT 1")
    Long getShopIdByUserId(Long userId);

    /**
     * 查询用户在店铺中的角色
     */
    @Select("SELECT role FROM merchant_staff WHERE shop_id = #{shopId} AND user_id = #{userId} AND status = 1")
    String getRoleInShop(Long shopId, Long userId);

    /**
     * 查询店铺的所有员工
     */
    @Select("SELECT * FROM merchant_staff WHERE shop_id = #{shopId} AND status = 1 ORDER BY " +
            "CASE role WHEN 'owner' THEN 1 WHEN 'manager' THEN 2 ELSE 3 END, created_at ASC")
    List<MerchantStaff> getStaffByShopId(Long shopId);

    /**
     * 根据邀请码查询
     */
    @Select("SELECT * FROM merchant_staff WHERE invite_code = #{inviteCode} AND status = 1")
    MerchantStaff getByInviteCode(String inviteCode);

    /**
     * 检查用户是否已是该店铺的有效员工（status=1）
     */
    @Select("SELECT COUNT(*) FROM merchant_staff WHERE shop_id = #{shopId} AND user_id = #{userId} AND status = 1")
    int checkUserInShop(Long shopId, Long userId);
}
