package com.mallmember.service;

import com.mallmember.entity.MemberUpgradeRecord;
import com.mallmember.entity.MemberUpgradeRule;
import java.util.List;
import java.util.Map;

/**
 * 会员升级服务接口
 */
public interface MemberUpgradeService {
    
    /**
     * 检查用户是否满足升级条件
     * @param userId 用户ID
     * @return 升级检查结果
     */
    Map<String, Object> checkUpgradeEligibility(Long userId);
    
    /**
     * 执行会员升级
     * @param userId 用户ID
     * @param toLevel 目标等级
     * @return 升级记录
     */
    MemberUpgradeRecord upgradeUser(Long userId, Integer toLevel);
    
    /**
     * 查询用户升级记录
     * @param userId 用户ID
     * @return 升级记录列表
     */
    List<MemberUpgradeRecord> getUserUpgradeRecords(Long userId);
    
    /**
     * 获取所有升级规则
     * @return 规则列表
     */
    List<MemberUpgradeRule> getAllRules();
    
    /**
     * 创建升级规则
     * @param rule 规则
     * @return 创建的规则
     */
    MemberUpgradeRule createRule(MemberUpgradeRule rule);
    
    /**
     * 更新升级规则
     * @param rule 规则
     * @return 更新的规则
     */
    MemberUpgradeRule updateRule(MemberUpgradeRule rule);
    
    /**
     * 删除升级规则
     * @param id 规则ID
     */
    void deleteRule(Long id);
    
    /**
     * 自动检查并升级所有用户（定时任务调用）
     * @return 升级用户数
     */
    int autoUpgradeAllUsers();
}
