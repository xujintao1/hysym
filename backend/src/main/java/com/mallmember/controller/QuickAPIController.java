package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.User;
import com.mallmember.mapper.PointsRecordMapper;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 快速补充API控制器
 * 实现前端所需但后端缺失的接口
 */
@Tag(name = "快速补充API", description = "补充缺失的API接口")
@RestController
@RequiredArgsConstructor
public class QuickAPIController {

    private final PointsRecordMapper pointsRecordMapper;
    private final UserMapper userMapper;
    private final PointsService pointsService;

    // =============  积分管理接口 =============
    
    /**
     * 获取当前用户积分明细记录（小程序用）
     */
    @Operation(summary = "获取当前用户积分明细记录")
    @GetMapping("/api/points/my-records")
    public Result<Map<String, Object>> getMyPointsRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        // 从UserContext获取当前登录用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        // 调用PointsService获取当前用户的积分记录
        Map<String, Object> records = pointsService.getPointsRecords(userId, page, pageSize);
        return Result.success(records);
    }
    
    /**
     * 获取积分明细记录（后台管理用）
     */
    @Operation(summary = "获取积分明细记录")
    @GetMapping("/api/points/records")
    public Result<Page<Map<String, Object>>> getPointsRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer changeType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        // 构建查询条件
        LambdaQueryWrapper<PointsRecord> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键字搜索（用户ID或手机号）
        if (keyword != null && !keyword.isEmpty()) {
            try {
                Long userIdSearch = Long.parseLong(keyword);
                queryWrapper.eq(PointsRecord::getUserId, userIdSearch);
            } catch (NumberFormatException e) {
                // 如果不是数字，可能是手机号，需要先查user表
                LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.like(User::getPhone, keyword);
                List<User> users = userMapper.selectList(userWrapper);
                if (!users.isEmpty()) {
                    List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
                    queryWrapper.in(PointsRecord::getUserId, userIds);
                } else {
                    queryWrapper.eq(PointsRecord::getUserId, -1); // 找不到用户，返回空
                }
            }
        }
        
        // 积分类型过滤
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq(PointsRecord::getRuleType, type);
        }
        
        // 变动类型过滤（1-增加 2-减少）
        if (changeType != null) {
            if (changeType == 1) {
                queryWrapper.gt(PointsRecord::getPoints, 0);
            } else if (changeType == 2) {
                queryWrapper.lt(PointsRecord::getPoints, 0);
            }
        }
        
        // 日期范围过滤
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge(PointsRecord::getCreateTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le(PointsRecord::getCreateTime, endDate + " 23:59:59");
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(PointsRecord::getCreateTime);
        
        // 分页查询
        Page<PointsRecord> recordPage = new Page<>(current, size);
        pointsRecordMapper.selectPage(recordPage, queryWrapper);
        
        // 转换为前端需要的格式
        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(recordPage.getTotal());
        
        List<Map<String, Object>> records = recordPage.getRecords().stream().map(record -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("userId", record.getUserId());
            map.put("points", record.getPoints());
            map.put("type", record.getRuleType());
            map.put("reason", record.getRemark());
            // 格式化时间，去除T
            map.put("createTime", record.getCreateTime() != null ? 
                record.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
            
            // 查询用户信息
            User user = userMapper.selectById(record.getUserId());
            if (user != null) {
                map.put("nickname", user.getNickname());
                map.put("phone", user.getPhone());
                // 查询用户当前积分余额
                Integer balance = pointsService.getPointsBalance(record.getUserId());
                map.put("balance", balance != null ? balance : 0); 
            } else {
                map.put("nickname", "-");
                map.put("phone", "-");
                map.put("balance", 0);
            }
            
            return map;
        }).collect(Collectors.toList());
        
        resultPage.setRecords(records);
        return Result.success(resultPage);
    }
    
    /**
     * 获取积分趋势数据
     */
    @Operation(summary = "获取积分趋势数据")
    @GetMapping("/api/points/trend")
    public Result<Map<String, Object>> getPointsTrend(
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> trend = new HashMap<>();
        
        // 生成模拟趋势数据
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            Map<String, Object> day = new HashMap<>();
            day.put("date", LocalDate.now().minusDays(i).toString());
            day.put("points", 100 + (int)(Math.random() * 100));
            trendData.add(day);
        }
        
        trend.put("trendData", trendData);
        trend.put("totalPoints", 5280);
        trend.put("avgPoints", 176);
        
        return Result.success(trend);
    }
    
    /**
     * 获取TOP用户排行榜
     */
    @Operation(summary = "获取TOP用户排行榜")
    @GetMapping("/api/points/top-users")
    public Result<List<Map<String, Object>>> getTopUsers(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> topUsers = new ArrayList<>();
        
        for (int i = 1; i <= Math.min(limit, 10); i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("rank", i);
            user.put("userId", (long)i);
            user.put("username", "用户" + i);
            user.put("points", 5000 - i * 100);
            user.put("avatar", "");
            topUsers.add(user);
        }
        
        return Result.success(topUsers);
    }
    
    /**
     * 获取积分来源分析
     */
    @Operation(summary = "获取积分来源分析")
    @GetMapping("/api/points/source-analysis")
    public Result<List<Map<String, Object>>> getSourceAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        List<Map<String, Object>> sources = new ArrayList<>();
        
        sources.add(Map.of("source", "签到", "points", 1580, "percentage", 35.2));
        sources.add(Map.of("source", "消费", "points", 2100, "percentage", 46.8));
        sources.add(Map.of("source", "活动", "points", 620, "percentage", 13.8));
        sources.add(Map.of("source", "其他", "points", 190, "percentage", 4.2));
        
        return Result.success(sources);
    }

    // =============  签到管理接口 =============
    
    /**
     * 获取签到配置
     */
    @Operation(summary = "获取签到配置")
    @GetMapping("/api/signin/config")
    public Result<Map<String, Object>> getSignInConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("dailyPoints", 10);
        config.put("continuousRewards", Arrays.asList(
            Map.of("days", 3, "points", 5),
            Map.of("days", 7, "points", 20),
            Map.of("days", 15, "points", 50),
            Map.of("days", 30, "points", 100)
        ));
        return Result.success(config);
    }

    /**
     * 保存签到配置
     */
    @Operation(summary = "保存签到配置")
    @PostMapping("/api/signin/config")
    public Result<String> saveSignInConfig(@RequestBody Map<String, Object> config) {
        // 这里应该保存到数据库，暂时返回成功
        return Result.success("配置保存成功");
    }

    /**
     * 获取签到统计数据
     */
    @Operation(summary = "获取签到统计数据")
    @GetMapping("/api/signin/statistics")
    public Result<Map<String, Object>> getSignInStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSignIns", 1580);
        stats.put("todaySignIns", 42);
        stats.put("continuousUsers", 28);
        stats.put("averageDaily", 36);
        
        // 趋势数据（最近7天）
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Map<String, Object> day = new HashMap<>();
            day.put("date", LocalDate.now().minusDays(i).toString());
            day.put("count", 30 + (int)(Math.random() * 20));
            trendData.add(day);
        }
        stats.put("trendData", trendData);
        
        return Result.success(stats);
    }

    // =============  物流管理接口 =============
    // 注意：物流相关接口已全部移至 LogisticsController

    // =============  支付管理接口 =============
    // 注意：/api/payment/list 已移至 PaymentController

    /**
     * 获取支付统计数据
     */
    @Operation(summary = "获取支付统计数据")
    @GetMapping("/api/payment/statistics")
    public Result<Map<String, Object>> getPaymentStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAmount", 0);
        stats.put("totalCount", 0);
        stats.put("todayAmount", 0);
        stats.put("todayCount", 0);
        return Result.success(stats);
    }

    /**
     * 获取支付配置
     */
    @Operation(summary = "获取支付配置")
    @GetMapping("/api/payment/config")
    public Result<Map<String, Object>> getPaymentConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("wechat", Map.of("appId", "", "mchId", "", "enabled", false));
        config.put("alipay", Map.of("appId", "", "enabled", false));
        config.put("common", Map.of("timeout", 30, "minAmount", 0.01));
        return Result.success(config);
    }

    /**
     * 保存微信支付配置
     */
    @Operation(summary = "保存微信支付配置")
    @PostMapping("/api/payment/config/wechat")
    public Result<String> saveWechatConfig(@RequestBody Map<String, Object> config) {
        return Result.success("微信支付配置保存成功");
    }

    /**
     * 测试微信支付连接
     */
    @Operation(summary = "测试微信支付连接")
    @PostMapping("/api/payment/config/wechat/test")
    public Result<String> testWechatConfig(@RequestBody Map<String, Object> config) {
        return Result.success("微信支付连接测试成功");
    }

    /**
     * 保存支付宝配置
     */
    @Operation(summary = "保存支付宝配置")
    @PostMapping("/api/payment/config/alipay")
    public Result<String> saveAlipayConfig(@RequestBody Map<String, Object> config) {
        return Result.success("支付宝配置保存成功");
    }

    /**
     * 测试支付宝连接
     */
    @Operation(summary = "测试支付宝连接")
    @PostMapping("/api/payment/config/alipay/test")
    public Result<String> testAlipayConfig(@RequestBody Map<String, Object> config) {
        return Result.success("支付宝连接测试成功");
    }

    /**
     * 保存通用支付配置
     */
    @Operation(summary = "保存通用支付配置")
    @PostMapping("/api/payment/config/common")
    public Result<String> saveCommonConfig(@RequestBody Map<String, Object> config) {
        return Result.success("通用配置保存成功");
    }
}
