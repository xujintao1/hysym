package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 积分控制器
 * 提供用户积分相关的REST API
 */
@Slf4j
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
@Tag(name = "积分管理", description = "用户积分相关接口")
public class PointsController {

    private final PointsService pointsService;

    /**
     * 获取当前用户积分余额
     */
    @GetMapping("/balance")
    @Operation(summary = "获取用户积分余额")
    public Result<Map<String, Object>> getBalance() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            Integer balance = pointsService.getPointsBalance(userId);
            return Result.success(Map.of(
                "userId", userId,
                "balance", balance != null ? balance : 0
            ));
        } catch (Exception e) {
            log.error("获取积分余额失败: userId={}, error={}", userId, e.getMessage());
            return Result.error("获取积分余额失败：" + e.getMessage());
        }
    }

}
