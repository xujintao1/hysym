package com.mallmember.service;

import java.util.Map;

/**
 * 签到服务接口
 */
public interface SignInService {
    
    /**
     * 用户签到
     * @param userId 用户ID
     * @return 签到结果（包含连续签到天数、获得积分等信息）
     */
    Map<String, Object> signIn(Long userId);
    
    /**
     * 查询用户今日签到状态
     * @param userId 用户ID
     * @return 签到状态信息
     */
    Map<String, Object> getSignInStatus(Long userId);
    
    /**
     * 查询用户签到记录
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 签到记录列表
     */
    Map<String, Object> getSignInRecords(Long userId, int page, int pageSize);
    
    /**
     * 计算签到奖励积分
     * @param continuousDays 连续签到天数
     * @return 奖励积分
     */
    Integer calculateSignInPoints(Integer continuousDays);
}
