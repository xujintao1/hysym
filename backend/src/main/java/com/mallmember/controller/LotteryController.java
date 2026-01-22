package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.LotteryConfig;
import com.mallmember.entity.LotteryPrize;
import com.mallmember.service.LotteryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 抽奖Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/lottery")
@Tag(name = "抽奖管理", description = "抽奖相关接口")
@CrossOrigin
public class LotteryController {
    
    @Autowired
    private LotteryService lotteryService;
    
    /**
     * 获取抽奖活动信息（包含奖品列表）
     */
    @GetMapping("/info")
    @Operation(summary = "获取抽奖活动信息")
    public Result<Map<String, Object>> getLotteryInfo() {
        Long userId = UserContext.getUserId();
        
        LotteryConfig config = lotteryService.getActiveLottery();
        if (config == null) {
            return Result.error("暂无可参与的抽奖活动");
        }
        
        List<LotteryPrize> prizes = lotteryService.getPrizeList(config.getId());
        
        // 计算剩余次数（优先使用总次数限制）
        int remainingTimes;
        Integer totalLimit = config.getTotalLimit();
        Integer dailyLimit = config.getDailyLimit();
        
        if (totalLimit != null && totalLimit > 0) {
            // 有总次数限制时，返回总剩余次数
            remainingTimes = lotteryService.getRemainingTotalTimes(userId, config.getId(), totalLimit);
        } else if (dailyLimit != null && dailyLimit > 0) {
            // 只有每日限制时，返回今日剩余次数
            remainingTimes = lotteryService.getRemainingTimes(userId, config.getId(), dailyLimit);
        } else {
            remainingTimes = 999; // 无限制
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("config", config);
        data.put("prizes", prizes);
        data.put("remainingTimes", remainingTimes);
        data.put("dailyLimit", dailyLimit != null ? dailyLimit : 0);
        data.put("totalLimit", totalLimit != null ? totalLimit : 0);
        data.put("costPoints", config.getCostPoints());
        
        return Result.success(data);
    }
    
    /**
     * 执行抽奖
     */
    @PostMapping("/draw")
    @Operation(summary = "执行抽奖")
    public Result<Map<String, Object>> draw() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        Map<String, Object> result = lotteryService.doLottery(userId);
        
        if (Boolean.TRUE.equals(result.get("success"))) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }
    
    /**
     * 获取用户抽奖记录
     */
    @GetMapping("/records")
    @Operation(summary = "获取用户抽奖记录")
    public Result<List<Map<String, Object>>> getRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        List<Map<String, Object>> records = lotteryService.getUserRecords(userId, page, size);
        return Result.success(records);
    }
    
    /**
     * 获取最近中奖记录（滚动展示）
     */
    @GetMapping("/winners")
    @Operation(summary = "获取最近中奖记录")
    public Result<List<Map<String, Object>>> getRecentWinners(
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<Map<String, Object>> winners = lotteryService.getRecentWinners(limit);
        return Result.success(winners);
    }
    
    /**
     * 核销奖品（工作台核销员使用）
     */
    @PostMapping("/verify")
    @Operation(summary = "核销奖品")
    public Result<Map<String, Object>> verifyPrize(@RequestBody Map<String, String> params) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        String verifyCode = params.get("verifyCode");
        if (verifyCode == null || verifyCode.isEmpty()) {
            return Result.error("请输入核销码");
        }
        
        Map<String, Object> result = lotteryService.verifyPrize(verifyCode, userId);
        
        if (Boolean.TRUE.equals(result.get("success"))) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }
    
    /**
     * 查询核销码信息
     */
    @GetMapping("/verify/query/{verifyCode}")
    @Operation(summary = "查询核销码信息")
    public Result<Map<String, Object>> queryVerifyCode(@PathVariable String verifyCode) {
        Map<String, Object> result = lotteryService.queryVerifyCode(verifyCode);
        if (result == null) {
            return Result.error("核销码不存在");
        }
        return Result.success(result);
    }
    
    /**
     * 核销统计数据
     */
    @GetMapping("/verify/stats")
    @Operation(summary = "核销统计")
    public Result<Map<String, Object>> getVerifyStats() {
        Long userId = UserContext.getUserId();
        Map<String, Object> stats = lotteryService.getVerifyStats(userId);
        return Result.success(stats);
    }
    
    /**
     * 今日核销记录
     */
    @GetMapping("/verify/today-records")
    @Operation(summary = "今日核销记录")
    public Result<List<Map<String, Object>>> getTodayVerifyRecords() {
        Long userId = UserContext.getUserId();
        List<Map<String, Object>> records = lotteryService.getTodayVerifyRecords(userId);
        return Result.success(records);
    }
    
    /**
     * 获取待核销奖品数量（工作台统计用）
     */
    @GetMapping("/admin/pending-count")
    @Operation(summary = "待核销奖品数量")
    public Result<Map<String, Object>> getPendingPrizeCount() {
        int count = lotteryService.getPendingPrizeCount();
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
    
    /**
     * 管理员直接核销（通过记录ID）
     */
    @PostMapping("/admin/verify/{recordId}")
    @Operation(summary = "管理员核销奖品")
    public Result<String> adminVerifyPrize(@PathVariable Long recordId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        boolean success = lotteryService.adminVerifyPrize(recordId, userId);
        if (success) {
            return Result.success("核销成功");
        } else {
            return Result.error("核销失败，请检查记录状态");
        }
    }
}
