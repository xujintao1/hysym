package com.mallmember.service;

import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.PointsRule;
import java.util.List;
import java.util.Map;

/**
 * 积分服务接口
 */
public interface PointsService {
    
    /**
     * 增加积分
     * @param userId 用户ID
     * @param points 积分数量
     * @param type 积分类型
     * @param description 说明
     * @param orderId 订单ID（可选）
     * @return 积分记录
     */
    PointsRecord addPoints(Long userId, Integer points, String type, String description, Long orderId);
    
    /**
     * 扣减积分
     * @param userId 用户ID
     * @param points 积分数量
     * @param type 积分类型
     * @param description 说明
     * @return 积分记录
     */
    PointsRecord deductPoints(Long userId, Integer points, String type, String description);
    
    /**
     * 查询用户积分余额
     * @param userId 用户ID
     * @return 积分余额
     */
    Integer getPointsBalance(Long userId);
    
    /**
     * 查询用户积分明细
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 积分记录列表
     */
    Map<String, Object> getPointsRecords(Long userId, int page, int pageSize);
    
    /**
     * 查询积分规则列表
     * @return 规则列表
     */
    List<PointsRule> getPointsRules();
    
    /**
     * 根据类型查询积分规则
     * @param ruleType 规则类型
     * @return 规则列表
     */
    List<PointsRule> getPointsRulesByType(String ruleType);
    
    /**
     * 订单消费获得积分
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param amount 消费金额
     * @return 积分记录
     */
    PointsRecord earnPointsFromOrder(Long userId, Long orderId, Double amount);
    
    /**
     * 订单退款扣减积分
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param amount 退款金额
     * @return 积分记录
     */
    PointsRecord deductPointsFromRefund(Long userId, Long orderId, Double amount);
    
    /**
     * 积分排行榜
     * @param limit 返回数量
     * @return 排行榜数据
     */
    List<Map<String, Object>> getPointsRank(int limit);
}
