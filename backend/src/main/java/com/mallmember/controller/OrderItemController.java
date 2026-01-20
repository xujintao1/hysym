package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.entity.OrderItem;
import com.mallmember.service.IOrderItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单项管理控制器
 */
@Tag(name = "订单项管理", description = "订单项相关接口")
@RestController
@RequestMapping("/api/order-item")
public class OrderItemController {

    @Autowired
    private IOrderItemService orderItemService;

    @Operation(summary = "根据订单ID查询订单项列表")
    @GetMapping("/order/{orderId}")
    public Result<List<OrderItem>> getItemsByOrderId(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        List<OrderItem> orderItems = orderItemService.getItemsByOrderId(orderId);
        return Result.success(orderItems);
    }

    @Operation(summary = "获取订单项详情")
    @GetMapping("/{id}")
    public Result<OrderItem> getById(@Parameter(description = "订单项ID") @PathVariable Long id) {
        OrderItem orderItem = orderItemService.getById(id);
        return Result.success(orderItem);
    }

    @Operation(summary = "根据商品ID统计销售数量")
    @GetMapping("/sales-count/{productId}")
    public Result<Integer> getSaleCountByProductId(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        Integer count = orderItemService.getSaleCountByProductId(productId);
        return Result.success(count);
    }

    @Operation(summary = "批量创建订单项")
    @PostMapping("/batch")
    public Result<Boolean> batchCreateOrderItems(@RequestBody List<OrderItem> orderItems) {
        boolean result = orderItemService.batchCreateOrderItems(orderItems);
        return Result.success(result);
    }

    @Operation(summary = "删除订单的所有订单项")
    @DeleteMapping("/order/{orderId}")
    public Result<Boolean> deleteByOrderId(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean result = orderItemService.deleteByOrderId(orderId);
        return Result.success(result);
    }
}
