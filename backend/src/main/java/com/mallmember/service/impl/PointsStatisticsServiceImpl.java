package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.User;
import com.mallmember.mapper.PointsRecordMapper;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.IPointsStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 积分统计服务实现类
 */
@Service
public class PointsStatisticsServiceImpl implements IPointsStatisticsService {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private UserMapper userMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public Map<String, Object> getPointsSummary() {
        Map<String, Object> summary = new HashMap<>();

        // 总积分发放量（所有正积分记录）
        QueryWrapper<PointsRecord> earnWrapper = new QueryWrapper<>();
        earnWrapper.gt("points", 0);
        List<PointsRecord> earnRecords = pointsRecordMapper.selectList(earnWrapper);
        long totalEarned = earnRecords.stream()
                .mapToLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                .sum();

        // 总积分消费量（所有负积分记录）
        QueryWrapper<PointsRecord> spentWrapper = new QueryWrapper<>();
        spentWrapper.lt("points", 0);
        List<PointsRecord> spentRecords = pointsRecordMapper.selectList(spentWrapper);
        long totalSpent = Math.abs(spentRecords.stream()
                .mapToLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                .sum());

        // 总用户数
        long totalUsers = userMapper.selectCount(null);

        // 活跃用户数（最近30天有积分记录的用户）
        LocalDateTime thirtyDaysAgo = DateTimeUtil.now().minusDays(30);
        QueryWrapper<PointsRecord> activeWrapper = new QueryWrapper<>();
        activeWrapper.ge("create_time", thirtyDaysAgo);
        List<PointsRecord> activeRecords = pointsRecordMapper.selectList(activeWrapper);
        long activeUsers = activeRecords.stream()
                .map(PointsRecord::getUserId)
                .distinct()
                .count();

        // 今日发放积分
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        QueryWrapper<PointsRecord> todayWrapper = new QueryWrapper<>();
        todayWrapper.ge("create_time", todayStart)
                .gt("points", 0);
        List<PointsRecord> todayRecords = pointsRecordMapper.selectList(todayWrapper);
        long todayPoints = todayRecords.stream()
                .mapToLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                .sum();

        // 人均积分
        double avgPointsPerUser = totalUsers > 0 ? (double) totalEarned / totalUsers : 0;

        // 即将过期积分（7天内）
        LocalDateTime sevenDaysLater = DateTimeUtil.now().plusDays(7);
        QueryWrapper<PointsRecord> expiringWrapper = new QueryWrapper<>();
        expiringWrapper.le("expire_time", sevenDaysLater)
                .ge("expire_time", DateTimeUtil.now())
                .gt("points", 0);
        List<PointsRecord> expiringRecords = pointsRecordMapper.selectList(expiringWrapper);
        long expiringPoints = expiringRecords.stream()
                .mapToLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                .sum();

        summary.put("totalEarned", totalEarned);
        summary.put("totalSpent", totalSpent);
        summary.put("totalUsers", totalUsers);
        summary.put("activeUsers", activeUsers);
        summary.put("todayPoints", todayPoints);
        summary.put("avgPointsPerUser", Math.round(avgPointsPerUser));
        summary.put("expiringPoints", expiringPoints);

        return summary;
    }

    @Override
    public Map<String, Object> getPointsTrend(String period, Integer days) {
        Map<String, Object> trend = new HashMap<>();
        LocalDateTime startTime = DateTimeUtil.now().minusDays(days);

        QueryWrapper<PointsRecord> wrapper = new QueryWrapper<>();
        wrapper.ge("create_time", startTime);
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);

        // 按日期分组统计
        Map<LocalDate, Long> earnedByDate = records.stream()
                .filter(r -> r.getPoints() != null && r.getPoints() > 0)
                .collect(Collectors.groupingBy(
                        r -> r.getCreateTime().toLocalDate(),
                        Collectors.summingLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                ));

        Map<LocalDate, Long> spentByDate = records.stream()
                .filter(r -> r.getPoints() != null && r.getPoints() < 0)
                .collect(Collectors.groupingBy(
                        r -> r.getCreateTime().toLocalDate(),
                        Collectors.summingLong(r -> Math.abs(r.getPoints() != null ? r.getPoints() : 0))
                ));

        // 生成日期序列
        List<String> dates = new ArrayList<>();
        List<Long> earnedPoints = new ArrayList<>();
        List<Long> spentPoints = new ArrayList<>();
        List<Long> netPoints = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            dates.add(date.format(DATE_FORMATTER));

            long earned = earnedByDate.getOrDefault(date, 0L);
            long spent = spentByDate.getOrDefault(date, 0L);

            earnedPoints.add(earned);
            spentPoints.add(spent);
            netPoints.add(earned - spent);
        }

        trend.put("dates", dates);
        trend.put("earnedPoints", earnedPoints);
        trend.put("spentPoints", spentPoints);
        trend.put("netPoints", netPoints);

        return trend;
    }

    @Override
    public List<Map<String, Object>> getPointsRanking(String type, Integer limit) {
        LocalDateTime startTime;

        switch (type.toLowerCase()) {
            case "week":
                startTime = DateTimeUtil.now().minusWeeks(1);
                break;
            case "month":
                startTime = DateTimeUtil.now().minusMonths(1);
                break;
            default: // total
                startTime = LocalDateTime.of(2000, 1, 1, 0, 0);
                break;
        }

        QueryWrapper<PointsRecord> wrapper = new QueryWrapper<>();
        wrapper.ge("create_time", startTime);
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);

        // 按用户分组统计
        Map<Long, Long> userPoints = records.stream()
                .collect(Collectors.groupingBy(
                        PointsRecord::getUserId,
                        Collectors.summingLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                ));

        // 排序并获取前N名
        List<Map.Entry<Long, Long>> sortedEntries = userPoints.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());

        // 组装返回结果
        List<Map<String, Object>> ranking = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<Long, Long> entry : sortedEntries) {
            User user = userMapper.selectById(entry.getKey());
            if (user != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("rank", rank++);
                item.put("userId", user.getId());
                item.put("username", user.getNickname());
                item.put("avatar", user.getAvatarUrl());
                item.put("points", entry.getValue());
                item.put("level", user.getMemberLevel());
                ranking.add(item);
            }
        }

        return ranking;
    }

    @Override
    public List<Map<String, Object>> getPointsSource(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59);

        QueryWrapper<PointsRecord> wrapper = new QueryWrapper<>();
        wrapper.between("create_time", startTime, endTime)
                .gt("points", 0);
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);

        // 按规则类型分组统计
        Map<String, Map<String, Object>> sourceMap = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getRuleType() != null ? r.getRuleType() : "UNKNOWN",
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    Map<String, Object> stat = new HashMap<>();
                                    long totalPoints = list.stream()
                                            .mapToLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                                            .sum();
                                    stat.put("totalPoints", totalPoints);
                                    stat.put("count", list.size());
                                    return stat;
                                }
                        )
                ));

        // 计算总积分用于百分比计算
        long grandTotal = sourceMap.values().stream()
                .mapToLong(m -> (Long) m.get("totalPoints"))
                .sum();

        // 组装返回结果
        List<Map<String, Object>> sources = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> entry : sourceMap.entrySet()) {
            Map<String, Object> source = new HashMap<>();
            source.put("ruleType", entry.getKey());
            source.put("ruleName", getRuleTypeName(entry.getKey()));
            source.put("totalPoints", entry.getValue().get("totalPoints"));
            source.put("count", entry.getValue().get("count"));

            long points = (Long) entry.getValue().get("totalPoints");
            double percentage = grandTotal > 0 ? (double) points / grandTotal * 100 : 0;
            source.put("percentage", Math.round(percentage * 10) / 10.0);

            sources.add(source);
        }

        // 按积分总数降序排序
        sources.sort((a, b) -> Long.compare((Long) b.get("totalPoints"), (Long) a.get("totalPoints")));

        return sources;
    }

    @Override
    public Map<String, Object> getExpiringPoints(Integer days) {
        LocalDateTime now = DateTimeUtil.now();
        LocalDateTime expiryTime = now.plusDays(days);

        QueryWrapper<PointsRecord> wrapper = new QueryWrapper<>();
        wrapper.between("expire_time", now, expiryTime)
                .gt("points", 0);
        List<PointsRecord> expiringRecords = pointsRecordMapper.selectList(wrapper);

        long totalExpiringPoints = expiringRecords.stream()
                .mapToLong(r -> r.getPoints() != null ? r.getPoints() : 0)
                .sum();

        long affectedUsers = expiringRecords.stream()
                .map(PointsRecord::getUserId)
                .distinct()
                .count();

        Map<String, Object> expiry = new HashMap<>();
        expiry.put("totalExpiringPoints", totalExpiringPoints);
        expiry.put("affectedUsers", affectedUsers);
        expiry.put("recordCount", expiringRecords.size());
        expiry.put("expiryDate", expiryTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return expiry;
    }

    @Override
    public Map<String, Object> getUserPointsStatistics(Long userId) {
        QueryWrapper<PointsRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);

        long totalEarned = records.stream()
                .filter(r -> r.getPoints() != null && r.getPoints() > 0)
                .mapToLong(PointsRecord::getPoints)
                .sum();

        long totalSpent = Math.abs(records.stream()
                .filter(r -> r.getPoints() != null && r.getPoints() < 0)
                .mapToLong(PointsRecord::getPoints)
                .sum());

        long currentBalance = totalEarned - totalSpent;

        // 本月积分
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long monthEarned = records.stream()
                .filter(r -> r.getPoints() != null && r.getPoints() > 0 &&
                        r.getCreateTime().isAfter(monthStart))
                .mapToLong(PointsRecord::getPoints)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("userId", userId);
        stats.put("totalEarned", totalEarned);
        stats.put("totalSpent", totalSpent);
        stats.put("currentBalance", currentBalance);
        stats.put("monthEarned", monthEarned);
        stats.put("recordCount", records.size());

        return stats;
    }

    @Override
    public List<Map<String, Object>> getPointsConsumption(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59);

        QueryWrapper<PointsRecord> wrapper = new QueryWrapper<>();
        wrapper.between("create_time", startTime, endTime)
                .lt("points", 0);
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);

        // 按规则类型分组统计
        Map<String, Long> consumptionMap = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getRuleType() != null ? r.getRuleType() : "UNKNOWN",
                        Collectors.summingLong(r -> Math.abs(r.getPoints() != null ? r.getPoints() : 0))
                ));

        List<Map<String, Object>> consumption = new ArrayList<>();
        for (Map.Entry<String, Long> entry : consumptionMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", entry.getKey());
            item.put("typeName", getRuleTypeName(entry.getKey()));
            item.put("totalSpent", entry.getValue());
            consumption.add(item);
        }

        // 按消费总数降序排序
        consumption.sort((a, b) -> Long.compare((Long) b.get("totalSpent"), (Long) a.get("totalSpent")));

        return consumption;
    }

    /**
     * 获取规则类型的中文名称
     */
    private String getRuleTypeName(String ruleType) {
        Map<String, String> typeNames = new HashMap<>();
        typeNames.put("SIGN_IN", "签到积分");
        typeNames.put("CONSUME", "消费积分");
        typeNames.put("ORDER_CONSUME", "订单消费");
        typeNames.put("SHARE", "分享奖励");
        typeNames.put("REVIEW", "商品评价");
        typeNames.put("INVITE", "邀请好友");
        typeNames.put("BIRTHDAY", "生日礼包");
        typeNames.put("REGISTER", "新用户注册");
        typeNames.put("OPEN_CARD", "开通会员卡");
        typeNames.put("EXCHANGE", "积分兑换");
        typeNames.put("ACTIVITY", "活动奖励");
        typeNames.put("MANUAL", "手动调整");
        typeNames.put("REFUND", "退款返还");
        typeNames.put("UNKNOWN", "其他");
        return typeNames.getOrDefault(ruleType, ruleType);
    }
}
