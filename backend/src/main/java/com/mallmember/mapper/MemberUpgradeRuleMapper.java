package com.mallmember.mapper;

import com.mallmember.entity.MemberUpgradeRule;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 会员升级规则Mapper接口
 */
@Mapper
public interface MemberUpgradeRuleMapper {
    
    @Insert("INSERT INTO member_upgrade_rule (from_level, to_level, min_points, min_consumption, " +
            "min_orders, description, status, create_time, update_time) " +
            "VALUES (#{fromLevel}, #{toLevel}, #{minPoints}, #{minConsumption}, #{minOrders}, " +
            "#{description}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MemberUpgradeRule rule);
    
    @Select("SELECT * FROM member_upgrade_rule WHERE id = #{id}")
    MemberUpgradeRule selectById(Long id);
    
    @Select("SELECT * FROM member_upgrade_rule WHERE from_level = #{fromLevel} AND to_level = #{toLevel} AND status = 1")
    MemberUpgradeRule selectByLevels(@Param("fromLevel") Integer fromLevel, @Param("toLevel") Integer toLevel);
    
    @Select("SELECT * FROM member_upgrade_rule WHERE status = 1 ORDER BY from_level, to_level")
    List<MemberUpgradeRule> selectAllEnabled();
    
    @Update("UPDATE member_upgrade_rule SET min_points = #{minPoints}, min_consumption = #{minConsumption}, " +
            "min_orders = #{minOrders}, description = #{description}, status = #{status}, update_time = NOW() " +
            "WHERE id = #{id}")
    int update(MemberUpgradeRule rule);
    
    @Delete("DELETE FROM member_upgrade_rule WHERE id = #{id}")
    int deleteById(Long id);
}
