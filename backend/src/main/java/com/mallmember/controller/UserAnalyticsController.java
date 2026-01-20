package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.MemberUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户分析控制器 - 后台管理系统
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/user-analytics")
@CrossOrigin
public class UserAnalyticsController {

    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取用户分析综合数据
     */
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 总用户数
            long totalUsers = memberUserMapper.selectCount(null);
            
            // 资料完善度统计
            Map<String, Object> completeness = getCompletenessStats();
            
            // 地区分布统计
            Map<String, Object> regionStats = getRegionStats();
            
            // 兴趣偏好统计
            Map<String, Object> interestStats = getInterestStats();
            
            // 性别分布
            Map<String, Object> genderStats = getGenderStats();
            
            // 会员等级分布
            Map<String, Object> levelStats = getLevelStats();
            
            // 位置授权统计
            Map<String, Object> locationStats = getLocationStats();
            
            result.put("code", 200);
            result.put("data", Map.of(
                "totalUsers", totalUsers,
                "completeness", completeness,
                "regionStats", regionStats,
                "interestStats", interestStats,
                "genderStats", genderStats,
                "levelStats", levelStats,
                "locationStats", locationStats
            ));
        } catch (Exception e) {
            log.error("获取用户分析数据失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 资料完善度统计
     */
    @GetMapping("/completeness")
    public Map<String, Object> getCompletenessStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("code", 200);
            result.put("data", getCompletenessStats());
        } catch (Exception e) {
            log.error("获取资料完善度统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 地区分布统计
     */
    @GetMapping("/region")
    public Map<String, Object> getRegionStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("code", 200);
            result.put("data", getRegionStats());
        } catch (Exception e) {
            log.error("获取地区分布统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 兴趣偏好统计
     */
    @GetMapping("/interests")
    public Map<String, Object> getInterestStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("code", 200);
            result.put("data", getInterestStats());
        } catch (Exception e) {
            log.error("获取兴趣偏好统计失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // ==================== 私有方法 ====================

    private Map<String, Object> getCompletenessStats() {
        List<MemberUser> users = memberUserMapper.selectList(null);
        long totalUsers = users.size();
        
        if (totalUsers == 0) {
            return Map.of(
                "total", 0L,
                "fullyCompleted", 0,
                "partiallyCompleted", 0,
                "notCompleted", 0,
                "avgCompleteness", 0,
                "fieldStats", new ArrayList<>()
            );
        }

        int fullyCompleted = 0;    // 100%完善
        int partiallyCompleted = 0; // 50%-99%部分完善
        int notCompleted = 0;       // <50%未完善
        int totalCompleteness = 0;

        // 各字段填写情况
        int hasNickname = 0, hasPhone = 0, hasAvatar = 0, hasGender = 0;
        int hasBirthday = 0, hasRegion = 0, hasInterests = 0;

        for (MemberUser user : users) {
            // 优先使用数据库中的profileComplete字段
            Integer dbCompleteness = user.getProfileComplete();
            int completeness = 0;
            
            if (dbCompleteness != null && dbCompleteness > 0) {
                completeness = dbCompleteness;
            } else {
                // 如果没有，手动计算
                int fields = 0;
                int totalFields = 7;

                if (user.getNickname() != null && !user.getNickname().isEmpty()) {
                    fields++;
                }
                if (user.getPhone() != null && !user.getPhone().isEmpty()) {
                    fields++;
                }
                if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                    fields++;
                }
                if (user.getGender() != null && user.getGender() > 0) {
                    fields++;
                }
                if (user.getBirthday() != null) {
                    fields++;
                }
                if (user.getProvince() != null && !user.getProvince().isEmpty()) {
                    fields++;
                }
                if (user.getInterests() != null && !user.getInterests().isEmpty()) {
                    fields++;
                }
                completeness = (int) Math.round((fields * 100.0) / totalFields);
            }
            
            totalCompleteness += completeness;

            // 分界线：100%=完善，50-99%=部分完善，<50%=未完善
            if (completeness >= 100) {
                fullyCompleted++;
            } else if (completeness >= 50) {
                partiallyCompleted++;
            } else {
                notCompleted++;
            }
            
            // 统计各字段
            if (user.getNickname() != null && !user.getNickname().isEmpty()) {
                hasNickname++;
            }
            if (user.getPhone() != null && !user.getPhone().isEmpty()) {
                hasPhone++;
            }
            if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                hasAvatar++;
            }
            // 性别：1=男，2=女都算填写了
            if (user.getGender() != null && user.getGender() > 0) {
                hasGender++;
            }
            if (user.getBirthday() != null) {
                hasBirthday++;
            }
            if (user.getProvince() != null && !user.getProvince().isEmpty()) {
                hasRegion++;
            }
            if (user.getInterests() != null && !user.getInterests().isEmpty()) {
                hasInterests++;
            }
        }

        List<Map<String, Object>> fieldStats = new ArrayList<>();
        fieldStats.add(Map.of("field", "昵称", "count", hasNickname, "percentage", Math.round(hasNickname * 100.0 / totalUsers)));
        fieldStats.add(Map.of("field", "手机号", "count", hasPhone, "percentage", Math.round(hasPhone * 100.0 / totalUsers)));
        fieldStats.add(Map.of("field", "头像", "count", hasAvatar, "percentage", Math.round(hasAvatar * 100.0 / totalUsers)));
        fieldStats.add(Map.of("field", "性别", "count", hasGender, "percentage", Math.round(hasGender * 100.0 / totalUsers)));
        fieldStats.add(Map.of("field", "生日", "count", hasBirthday, "percentage", Math.round(hasBirthday * 100.0 / totalUsers)));
        fieldStats.add(Map.of("field", "地区", "count", hasRegion, "percentage", Math.round(hasRegion * 100.0 / totalUsers)));
        fieldStats.add(Map.of("field", "兴趣标签", "count", hasInterests, "percentage", Math.round(hasInterests * 100.0 / totalUsers)));

        return Map.of(
            "total", totalUsers,
            "fullyCompleted", fullyCompleted,
            "partiallyCompleted", partiallyCompleted,
            "notCompleted", notCompleted,
            "avgCompleteness", Math.round(totalCompleteness * 1.0 / totalUsers),
            "fieldStats", fieldStats
        );
    }

    private Map<String, Object> getRegionStats() {
        List<MemberUser> users = memberUserMapper.selectList(null);
        
        // 按完整地区（省-市-区）分组统计
        Map<String, Long> regionCount = users.stream()
            .filter(u -> u.getProvince() != null && !u.getProvince().isEmpty())
            .collect(Collectors.groupingBy(u -> {
                StringBuilder sb = new StringBuilder();
                sb.append(u.getProvince());
                if (u.getCity() != null && !u.getCity().isEmpty()) {
                    sb.append(" ").append(u.getCity());
                }
                if (u.getDistrict() != null && !u.getDistrict().isEmpty()) {
                    sb.append(" ").append(u.getDistrict());
                }
                return sb.toString();
            }, Collectors.counting()));

        // 未填写地区的用户数
        long noRegion = users.stream()
            .filter(u -> u.getProvince() == null || u.getProvince().isEmpty())
            .count();

        // 转换为列表格式并排序（具体到区）
        List<Map<String, Object>> provinceList = regionCount.entrySet().stream()
            .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
            .limit(10)
            .map(e -> Map.<String, Object>of("name", e.getKey(), "value", e.getValue()))
            .collect(Collectors.toList());

        return Map.of(
            "provinces", provinceList,
            "noRegion", noRegion,
            "total", users.size()
        );
    }

    private Map<String, Object> getInterestStats() {
        List<MemberUser> users = memberUserMapper.selectList(null);
        
        // 统计每个兴趣标签的用户数
        Map<String, Long> interestCount = new HashMap<>();
        int hasInterestsCount = 0;

        for (MemberUser user : users) {
            String interests = user.getInterests();
            if (interests != null && !interests.isEmpty()) {
                hasInterestsCount++;
                try {
                    // 尝试解析JSON数组格式
                    if (interests.startsWith("[")) {
                        List<String> tags = objectMapper.readValue(interests, new TypeReference<List<String>>() {});
                        for (String tag : tags) {
                            if (tag != null && !tag.trim().isEmpty()) {
                                interestCount.merge(tag.trim(), 1L, Long::sum);
                            }
                        }
                    } else {
                        // 兼容逗号分隔格式
                        String[] tags = interests.split(",");
                        for (String tag : tags) {
                            String trimmed = tag.trim();
                            if (!trimmed.isEmpty()) {
                                interestCount.merge(trimmed, 1L, Long::sum);
                            }
                        }
                    }
                } catch (Exception e) {
                    log.warn("解析兴趣标签失败: {}", interests);
                }
            }
        }

        // 转换为列表格式并排序（取TOP30）
        List<Map<String, Object>> interestList = interestCount.entrySet().stream()
            .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
            .limit(30)
            .map(e -> Map.<String, Object>of("name", e.getKey(), "value", e.getValue()))
            .collect(Collectors.toList());

        return Map.of(
            "interests", interestList,
            "hasInterests", hasInterestsCount,
            "noInterests", users.size() - hasInterestsCount,
            "total", users.size()
        );
    }

    private Map<String, Object> getGenderStats() {
        List<MemberUser> users = memberUserMapper.selectList(null);
        
        long male = users.stream().filter(u -> u.getGender() != null && u.getGender() == 1).count();
        long female = users.stream().filter(u -> u.getGender() != null && u.getGender() == 2).count();
        long unknown = users.size() - male - female;

        return Map.of(
            "male", male,
            "female", female,
            "unknown", unknown,
            "total", users.size()
        );
    }

    private Map<String, Object> getLevelStats() {
        List<MemberUser> users = memberUserMapper.selectList(null);
        
        // 通过会员卡表统计：有有效会员卡的用户为会员
        // valid_until为NULL表示永久有效
        QueryWrapper<MemberCard> cardQuery = new QueryWrapper<>();
        cardQuery.eq("status", 1)  // 有效状态
                 .and(w -> w.isNull("valid_until")  // 永久有效
                           .or()
                           .gt("valid_until", LocalDateTime.now()));  // 或未过期
        long memberCount = memberCardMapper.selectCount(cardQuery);
        long nonMemberCount = users.size() - memberCount;

        // 返回两个等级
        List<Map<String, Object>> levelList = new ArrayList<>();
        levelList.add(Map.of("level", 0, "name", "非会员", "count", nonMemberCount));
        levelList.add(Map.of("level", 1, "name", "会员", "count", memberCount));

        return Map.of(
            "levels", levelList,
            "total", users.size()
        );
    }

    private Map<String, Object> getLocationStats() {
        List<MemberUser> users = memberUserMapper.selectList(null);
        
        // 统计已授权位置的用户（latitude和longitude都不为空）
        long authorized = users.stream()
            .filter(u -> u.getLatitude() != null && u.getLongitude() != null)
            .count();
        long unauthorized = users.size() - authorized;

        return Map.of(
            "authorized", authorized,
            "unauthorized", unauthorized,
            "total", users.size()
        );
    }

    /**
     * 获取用户GPS坐标列表（用于热力图）
     */
    @GetMapping("/user-locations")
    public Map<String, Object> getUserLocations() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MemberUser> users = memberUserMapper.selectList(null);
            
            // 过滤有GPS坐标的用户
            List<Map<String, Object>> locations = users.stream()
                .filter(u -> u.getLatitude() != null && u.getLongitude() != null)
                .map(u -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("lat", u.getLatitude());
                    point.put("lng", u.getLongitude());
                    point.put("count", 1);  // 热力图权重
                    return point;
                })
                .collect(Collectors.toList());
            
            result.put("code", 200);
            result.put("data", Map.of(
                "locations", locations,
                "total", locations.size()
            ));
        } catch (Exception e) {
            log.error("获取用户位置数据失败", e);
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
