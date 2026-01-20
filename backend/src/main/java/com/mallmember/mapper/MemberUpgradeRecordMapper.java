package com.mallmember.mapper;

import com.mallmember.entity.MemberUpgradeRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 会员升级记录Mapper接口
 */
@Mapper
public interface MemberUpgradeRecordMapper {
    
    @Insert("INSERT INTO member_upgrade_record (user_id, from_level, to_level, upgrade_reason, " +
            "points_at_upgrade, consumption_at_upgrade, orders_at_upgrade, upgrade_time) " +
            "VALUES (#{userId}, #{fromLevel}, #{toLevel}, #{upgradeReason}, #{pointsAtUpgrade}, " +
            "#{consumptionAtUpgrade}, #{ordersAtUpgrade}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MemberUpgradeRecord record);
    
    @Select("SELECT * FROM member_upgrade_record WHERE id = #{id}")
    MemberUpgradeRecord selectById(Long id);
    
    @Select("SELECT * FROM member_upgrade_record WHERE user_id = #{userId} ORDER BY upgrade_time DESC")
    List<MemberUpgradeRecord> selectByUserId(Long userId);
    
    @Select("SELECT * FROM member_upgrade_record WHERE user_id = #{userId} ORDER BY upgrade_time DESC LIMIT 1")
    MemberUpgradeRecord selectLatestByUserId(Long userId);
    
    @Select("SELECT COUNT(*) FROM member_upgrade_record WHERE user_id = #{userId}")
    int countByUserId(Long userId);
}
