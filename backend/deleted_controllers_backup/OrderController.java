package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.Order;
import com.mallmember.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单管理控制器
 */
@Tag(name = "订单管理", description = "订单相关接口")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "分页查询订单列表")
    @GetMapping("/list")
    public Result<Page<Order>> getPageList(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer orderStatus,
            @Parameter(description = "支付状态") @RequestParam(required = false) Integer payStatus) {
        
        Page<Order> page = orderService.getPageList(current, size, orderNo, userId, orderStatus, payStatus);
        return Result.success(page);
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<Order> getById(@Parameter(description = "订单ID") @PathVariable Long id) {
        Order order = orderService.getById(id);
        return Result.success(order);
    }

    @Operation(summary = "更新订单状态")
    @PostMapping("/{id}/status")
    public Result<Boolean> updateOrderStatus(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Parameter(description = "订单状态") @RequestParam Integer orderStatus) {
        boolean result = orderService.updateOrderStatus(id, orderStatus);
        return Result.success(result);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        boolean result = orderService.cancelOrder(id, reason);
        return Result.success(result);
    }

    @Operation(summary = "订单发货")
    @PostMapping("/{id}/deliver")
    public Result<Boolean> deliverOrder(@Parameter(description = "订单ID") @PathVariable Long id) {
        boolean result = orderService.deliverOrder(id);
        return Result.success(result);
    }

    @Operation(summary = "完成订单")
    @PostMapping("/{id}/finish")
    public Result<Boolean> finishOrder(@Parameter(description = "订单ID") @PathVariable Long id) {
        boolean result = orderService.finishOrder(id);
        return Result.success(result);
    }

    @Operation(summary = "获取订单统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getOrderStatistics() {
        Map<String, Object> statistics = orderService.getOrderStatistics();
        return Result.success(statistics);
    }
}
