package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.dto.UserProfileUpdateDTO;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.service.PointsService;
import com.mallmember.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 用户资料服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {

    private final MemberUserMapper memberUserMapper;
    private final JdbcTemplate jdbcTemplate;
    private final PointsService pointsService;
    private final ObjectMapper objectMapper;

    // 资料完善奖励积分默认配置（如果数据库没有配置则使用）
    private static final int DEFAULT_REWARD_BASIC_INFO = 50;
    private static final int DEFAULT_REWARD_BIRTHDAY = 20;
    private static final int DEFAULT_REWARD_LOCATION = 20;
    private static final int DEFAULT_REWARD_INTERESTS = 30;
    private static final int DEFAULT_REWARD_GPS = 30;

    /**
     * 从数据库获取奖励积分配置
     */
    private int getRewardPoints(String ruleType, int defaultValue) {
        try {
            String sql = "SELECT points FROM points_rule WHERE rule_type = ? AND status = 1";
            Integer points = jdbcTemplate.queryForObject(sql, Integer.class, ruleType);
            return points != null ? points : defaultValue;
        } catch (Exception e) {
            log.debug("获取积分规则失败，使用默认值: ruleType={}, default={}", ruleType, defaultValue);
            return defaultValue;
        }
    }

    @Override
    public MemberUser getUserProfile(Long userId) {
        return memberUserMapper.selectById(userId);
    }

    @Override
    @Transactional
    public MemberUser updateProfile(Long userId, UserProfileUpdateDTO dto) {
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 更新基础信息
        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getAvatarUrl())) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getBirthday() != null) {
            user.setBirthday(dto.getBirthday());
        }

        // 更新地区信息
        if (StringUtils.hasText(dto.getProvince())) {
            user.setProvince(dto.getProvince());
        }
        if (StringUtils.hasText(dto.getCity())) {
            user.setCity(dto.getCity());
        }
        if (StringUtils.hasText(dto.getDistrict())) {
            user.setDistrict(dto.getDistrict());
        }

        // 更新兴趣标签
        if (dto.getInterestsList() != null && !dto.getInterestsList().isEmpty()) {
            try {
                String interestsJson = objectMapper.writeValueAsString(dto.getInterestsList());
                user.setInterests(interestsJson);
            } catch (JsonProcessingException e) {
                log.error("兴趣标签序列化失败", e);
            }
        }

        // 计算并更新完善度
        int completeness = calculateCompleteness(user);
        user.setProfileComplete(completeness);

        memberUserMapper.updateById(user);
        return user;
    }

    @Override
    public Map<String, Object> getProfileCompleteness(Long userId) {
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        int completeness = calculateCompleteness(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("completeness", completeness);
        result.put("hasBasicInfo", hasBasicInfo(user));
        result.put("hasBirthday", user.getBirthday() != null);
        result.put("hasLocation", hasLocation(user));
        result.put("hasInterests", hasInterests(user));
        result.put("hasGps", hasGps(user));
        result.put("canClaimReward", completeness >= 80 && (user.getProfileRewarded() == null || user.getProfileRewarded() == 0));
        result.put("rewardClaimed", user.getProfileRewarded() != null && user.getProfileRewarded() == 1);

        return result;
    }

    @Override
    @Transactional
    public void updateLocation(Long userId, BigDecimal latitude, BigDecimal longitude) {
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setLatitude(latitude);
        user.setLongitude(longitude);
        user.setLocationUpdatedAt(LocalDateTime.now());

        // 重新计算完善度
        int completeness = calculateCompleteness(user);
        user.setProfileComplete(completeness);

        memberUserMapper.updateById(user);
    }

    @Override
    public List<Map<String, Object>> getInterestTags() {
        String sql = "SELECT id, name, category, icon, sort_order FROM interest_tags WHERE status = 1 ORDER BY sort_order";
        return jdbcTemplate.queryForList(sql);
    }

    @Override
    @Transactional
    public Map<String, Object> claimProfileReward(Long userId) {
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查是否已领取
        if (user.getProfileRewarded() != null && user.getProfileRewarded() == 1) {
            throw new RuntimeException("已领取过奖励");
        }

        // 计算完善度
        int completeness = calculateCompleteness(user);
        if (completeness < 80) {
            throw new RuntimeException("资料完善度需达到80%才能领取奖励");
        }

        // 从数据库获取奖励积分配置
        int rewardBasicInfo = getRewardPoints("PROFILE_BASIC", DEFAULT_REWARD_BASIC_INFO);
        int rewardBirthday = getRewardPoints("PROFILE_BIRTHDAY", DEFAULT_REWARD_BIRTHDAY);
        int rewardLocation = getRewardPoints("PROFILE_LOCATION", DEFAULT_REWARD_LOCATION);
        int rewardInterests = getRewardPoints("PROFILE_INTERESTS", DEFAULT_REWARD_INTERESTS);
        int rewardGps = getRewardPoints("PROFILE_GPS", DEFAULT_REWARD_GPS);

        // 计算奖励积分
        int totalReward = 0;
        List<Map<String, Object>> rewards = new ArrayList<>();

        if (hasBasicInfo(user)) {
            totalReward += rewardBasicInfo;
            rewards.add(Map.of("type", "PROFILE_BASIC", "points", rewardBasicInfo, "desc", "完善基础信息"));
        }
        if (user.getBirthday() != null) {
            totalReward += rewardBirthday;
            rewards.add(Map.of("type", "PROFILE_BIRTHDAY", "points", rewardBirthday, "desc", "完善生日信息"));
        }
        if (hasLocation(user)) {
            totalReward += rewardLocation;
            rewards.add(Map.of("type", "PROFILE_LOCATION", "points", rewardLocation, "desc", "完善地区信息"));
        }
        if (hasInterests(user)) {
            totalReward += rewardInterests;
            rewards.add(Map.of("type", "PROFILE_INTERESTS", "points", rewardInterests, "desc", "完善兴趣标签"));
        }
        if (hasGps(user)) {
            totalReward += rewardGps;
            rewards.add(Map.of("type", "PROFILE_GPS", "points", rewardGps, "desc", "授权位置信息"));
        }

        // 发放积分
        if (totalReward > 0) {
            pointsService.addPoints(userId, totalReward, "PROFILE_REWARD", "完善资料奖励", null);

            // 记录奖励
            for (Map<String, Object> reward : rewards) {
                String sql = "INSERT INTO profile_rewards (user_id, reward_type, points, description) VALUES (?, ?, ?, ?)";
                jdbcTemplate.update(sql, userId, reward.get("type"), reward.get("points"), reward.get("desc"));
            }

            // 标记已领取
            user.setProfileRewarded(1);
            memberUserMapper.updateById(user);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalReward", totalReward);
        result.put("rewards", rewards);
        return result;
    }

    @Override
    public int calculateCompleteness(MemberUser user) {
        int total = 0;
        int completed = 0;

        // 基础信息（30%）
        total += 30;
        if (hasBasicInfo(user)) {
            completed += 30;
        }

        // 生日（15%）
        total += 15;
        if (user.getBirthday() != null) {
            completed += 15;
        }

        // 地区（20%）
        total += 20;
        if (hasLocation(user)) {
            completed += 20;
        }

        // 兴趣标签（20%）
        total += 20;
        if (hasInterests(user)) {
            completed += 20;
        }

        // GPS位置（15%）
        total += 15;
        if (hasGps(user)) {
            completed += 15;
        }

        return (completed * 100) / total;
    }

    private boolean hasBasicInfo(MemberUser user) {
        return StringUtils.hasText(user.getNickname()) 
            && StringUtils.hasText(user.getAvatarUrl()) 
            && user.getGender() != null && user.getGender() > 0;
    }

    private boolean hasLocation(MemberUser user) {
        return StringUtils.hasText(user.getProvince()) 
            && StringUtils.hasText(user.getCity());
    }

    private boolean hasInterests(MemberUser user) {
        if (!StringUtils.hasText(user.getInterests())) {
            return false;
        }
        try {
            List<String> interests = objectMapper.readValue(user.getInterests(), new TypeReference<List<String>>() {});
            return interests != null && !interests.isEmpty();
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    private boolean hasGps(MemberUser user) {
        return user.getLatitude() != null && user.getLongitude() != null;
    }
}
