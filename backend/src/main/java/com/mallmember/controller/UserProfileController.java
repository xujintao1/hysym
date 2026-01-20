package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.UserProfileUpdateDTO;
import com.mallmember.entity.MemberUser;
import com.mallmember.service.UserProfileService;
import com.mallmember.context.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户资料控制器
 */
@RestController
@RequestMapping("/api/user/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    /**
     * 获取用户资料
     */
    @GetMapping
    public Result<MemberUser> getProfile() {
        Long userId = UserContext.getUserId();
        MemberUser user = userProfileService.getUserProfile(userId);
        return Result.success(user);
    }

    /**
     * 更新用户资料
     */
    @PutMapping
    public Result<MemberUser> updateProfile(@RequestBody UserProfileUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        MemberUser user = userProfileService.updateProfile(userId, dto);
        return Result.success(user);
    }

    /**
     * 获取资料完善度
     */
    @GetMapping("/completeness")
    public Result<Map<String, Object>> getProfileCompleteness() {
        Long userId = UserContext.getUserId();
        Map<String, Object> result = userProfileService.getProfileCompleteness(userId);
        return Result.success(result);
    }

    /**
     * 更新用户位置
     */
    @PostMapping("/location")
    public Result<Void> updateLocation(@RequestBody Map<String, BigDecimal> location) {
        Long userId = UserContext.getUserId();
        BigDecimal latitude = location.get("latitude");
        BigDecimal longitude = location.get("longitude");
        userProfileService.updateLocation(userId, latitude, longitude);
        return Result.success();
    }

    /**
     * 获取兴趣标签列表
     */
    @GetMapping("/interest-tags")
    public Result<List<Map<String, Object>>> getInterestTags() {
        List<Map<String, Object>> tags = userProfileService.getInterestTags();
        return Result.success(tags);
    }

    /**
     * 领取资料完善奖励
     */
    @PostMapping("/claim-reward")
    public Result<Map<String, Object>> claimProfileReward() {
        Long userId = UserContext.getUserId();
        Map<String, Object> result = userProfileService.claimProfileReward(userId);
        return Result.success(result);
    }
}
