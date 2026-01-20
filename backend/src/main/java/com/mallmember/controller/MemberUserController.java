package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.MemberUser;
import com.mallmember.service.MemberUserService;
import com.mallmember.service.MerchantRemovalService;
import com.mallmember.vo.UserAssetsVO;
import com.mallmember.vo.OrderStatusCountVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

/**
 * 会员用户管理控制器
 */
@Tag(name = "会员用户管理", description = "会员用户相关接口")
@RestController
@RequestMapping("/api/member")
public class MemberUserController {

    @Autowired
    private MemberUserService memberUserService;
    
    @Autowired
    private MerchantRemovalService merchantRemovalService;

    @Operation(summary = "获取会员统计数据")
    @GetMapping("/statistics")
    public Result<com.mallmember.vo.MemberStatisticsVO> getStatistics() {
        com.mallmember.vo.MemberStatisticsVO statistics = memberUserService.getStatistics();
        return Result.success(statistics);
    }
    
    @Operation(summary = "获取商户用户统计数据")
    @GetMapping("/merchant/statistics")
    public Result<java.util.Map<String, Object>> getMerchantStatistics() {
        java.util.Map<String, Object> statistics = memberUserService.getMerchantStatistics();
        return Result.success(statistics);
    }

    @Operation(summary = "分页查询会员列表")
    @GetMapping("/list")
    public Result<Page<MemberUser>> getPageList(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "昵称") @RequestParam(required = false) String nickname,
            @Parameter(description = "手机号") @RequestParam(required = false) String phone,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "用户类型: normal-普通用户, merchant-商户用户, 不传则查全部") @RequestParam(required = false) String userType,
            @Parameter(description = "是否持有会员卡") @RequestParam(required = false) Integer hasCard) {
        
        Page<MemberUser> page = memberUserService.getPageList(current, size, nickname, phone, status, userType, hasCard);
        return Result.success(page);
    }

    @Operation(summary = "获取会员详情")
    @GetMapping("/{id}")
    public Result<MemberUser> getById(@Parameter(description = "会员ID") @PathVariable Long id) {
        MemberUser user = memberUserService.getById(id);
        return Result.success(user);
    }

    @Operation(summary = "新增会员")
    @PostMapping
    public Result<Boolean> save(@RequestBody MemberUser memberUser) {
        boolean result = memberUserService.save(memberUser);
        return Result.success(result);
    }

    @Operation(summary = "更新会员信息")
    @PutMapping
    public Result<Boolean> update(@RequestBody MemberUser memberUser) {
        boolean result = memberUserService.updateMemberWithShop(memberUser);
        return Result.success(result);
    }

    @Operation(summary = "解除商户身份（软删除关联数据）")
    @DeleteMapping("/{id}")
    public Result<Map<String, Object>> delete(@Parameter(description = "会员ID") @PathVariable Long id) {
        try {
            // 调用完整版解除服务（包含软删除关联数据）
            Map<String, Object> result = merchantRemovalService.removeMerchantWithData(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取商户关联数据统计（解除前预览）")
    @GetMapping("/{id}/merchant-data-stats")
    public Result<Map<String, Object>> getMerchantDataStats(@Parameter(description = "会员ID") @PathVariable Long id) {
        Map<String, Object> stats = merchantRemovalService.getMerchantDataStats(id);
        return Result.success(stats);
    }

    @Operation(summary = "更新会员积分")
    @PostMapping("/{id}/points")
    public Result<Boolean> updatePoints(
            @Parameter(description = "会员ID") @PathVariable Long id,
            @Parameter(description = "积分变化量") @RequestParam Integer points) {
        boolean result = memberUserService.updatePoints(id, points);
        return Result.success(result);
    }

    @Operation(summary = "更新会员余额")
    @PostMapping("/{id}/balance")
    public Result<Boolean> updateBalance(
            @Parameter(description = "会员ID") @PathVariable Long id,
            @Parameter(description = "余额变化量") @RequestParam java.math.BigDecimal amount) {
        boolean result = memberUserService.updateBalance(id, amount);
        return Result.success(result);
    }

    @Operation(summary = "获取用户资产汇总")
    @GetMapping("/assets/summary")
    public Result<UserAssetsVO> getUserAssets(HttpServletRequest request) {
        // 从拦截器设置的attribute中获取用户ID
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        UserAssetsVO assets = memberUserService.getUserAssets(userId);
        return Result.success(assets);
    }

    @Operation(summary = "获取订单状态统计")
    @GetMapping("/order/status/count")
    public Result<OrderStatusCountVO> getOrderStatusCount(HttpServletRequest request) {
        // 从拦截器设置的attribute中获取用户ID
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        OrderStatusCountVO count = memberUserService.getOrderStatusCount(userId);
        return Result.success(count);
    }
    
    @Operation(summary = "获取会员消费统计")
    @GetMapping("/{id}/statistics")
    public Result<java.util.Map<String, Object>> getMemberStatistics(
            @Parameter(description = "会员ID") @PathVariable Long id) {
        java.util.Map<String, Object> statistics = memberUserService.getMemberStatistics(id);
        return Result.success(statistics);
    }
}
