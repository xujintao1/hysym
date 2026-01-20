package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.ActivitySignupRecord;
import com.mallmember.entity.Promotion;

import java.util.List;

/**
 * 活动报名服务接口
 */
public interface IActivitySignupService extends IService<ActivitySignupRecord> {

    /**
     * 用户报名活动
     * @param userId 用户ID
     * @param activityId 活动ID
     * @return 报名记录
     */
    ActivitySignupRecord signupActivity(Long userId, Long activityId);

    /**
     * 获取活动已报名人数
     * @param activityId 活动ID
     * @return 已报名人数
     */
    int getSignupCount(Long activityId);

    /**
     * 获取活动已核销人数
     * @param activityId 活动ID
     * @return 已核销人数
     */
    int getVerifiedCount(Long activityId);

    /**
     * 检查用户是否已报名
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否已报名
     */
    boolean hasUserSignedUp(Long activityId, Long userId);

    /**
     * 获取用户的报名记录
     * @param userId 用户ID
     * @return 报名记录列表
     */
    List<ActivitySignupRecord> getUserSignupRecords(Long userId);

    /**
     * 取消报名
     * @param userId 用户ID
     * @param signupId 报名记录ID
     * @return 是否成功
     */
    boolean cancelSignup(Long userId, Long signupId);
    
    /**
     * 核销券码
     * @param voucherCode 券码
     * @return 核销结果（包含活动信息、用户信息等）
     */
    java.util.Map<String, Object> verifyVoucherCode(String voucherCode);
    
    /**
     * 查询券码信息（核销前预览）
     * @param voucherCode 券码
     * @return 券码信息
     */
    java.util.Map<String, Object> getVoucherCodeInfo(String voucherCode);
    
    /**
     * 获取活动核销统计
     * @param activityId 活动ID
     * @return 统计数据（已核销、待核销、总报名等）
     */
    java.util.Map<String, Object> getActivityVerifyStats(Long activityId);
}
