package com.mallmember.service;

import com.mallmember.dto.UserProfileUpdateDTO;
import com.mallmember.entity.MemberUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户资料服务接口
 */
public interface UserProfileService {

    /**
     * 获取用户资料
     */
    MemberUser getUserProfile(Long userId);

    /**
     * 更新用户资料
     */
    MemberUser updateProfile(Long userId, UserProfileUpdateDTO dto);

    /**
     * 获取资料完善度
     */
    Map<String, Object> getProfileCompleteness(Long userId);

    /**
     * 更新用户位置
     */
    void updateLocation(Long userId, BigDecimal latitude, BigDecimal longitude);

    /**
     * 获取兴趣标签列表
     */
    List<Map<String, Object>> getInterestTags();

    /**
     * 领取资料完善奖励
     */
    Map<String, Object> claimProfileReward(Long userId);

    /**
     * 计算资料完善度
     */
    int calculateCompleteness(MemberUser user);
}
