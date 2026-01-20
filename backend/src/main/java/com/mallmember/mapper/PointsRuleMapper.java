package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.PointsRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 积分规则Mapper接口
 */
@Mapper
public interface PointsRuleMapper extends BaseMapper<PointsRule> {
    
    /**
     * 查询所有启用的规则
     */
    @Select("SELECT * FROM points_rule WHERE status = 1 ORDER BY create_time DESC")
    List<PointsRule> selectAllEnabled();
    
    /**
     * 根据类型查询规则
     */
    @Select("SELECT * FROM points_rule WHERE rule_type = #{ruleType} AND status = 1")
    List<PointsRule> selectByType(String ruleType);
}
