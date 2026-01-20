package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.dto.PointsRuleDTO;
import com.mallmember.entity.PointsRule;
import com.mallmember.vo.PointsStatsVO;

/**
 * 积分管理服务接口
 */
public interface PointsManagementService extends IService<PointsRule> {
    
    /**
     * 分页查询积分规则
     */
    Page<PointsRule> getRuleList(Integer current, Integer size, String ruleName, String ruleType);
    
    /**
     * 根据ID获取积分规则
     */
    PointsRule getRuleById(Long id);
    
    /**
     * 创建积分规则
     */
    Long createRule(PointsRuleDTO dto);
    
    /**
     * 更新积分规则
     */
    void updateRule(Long id, PointsRuleDTO dto);
    
    /**
     * 删除积分规则
     */
    void deleteRule(Long id);
    
    /**
     * 切换规则状态
     */
    void toggleRuleStatus(Long id, Integer status);
    
    /**
     * 获取积分统计
     */
    PointsStatsVO getPointsStatistics();
}
