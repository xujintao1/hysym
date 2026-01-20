package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.service.ICartService;
import com.mallmember.vo.CartItemVO;
import com.mallmember.vo.CartStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 购物车管理Controller (后台管理端)
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/cart")
@RequiredArgsConstructor
public class CartManagementController {
    
    private final ICartService cartService;
    
    /**
     * 获取购物车统计数据
     */
    @GetMapping("/statistics")
    public Result<CartStatisticsVO> getStatistics() {
        try {
            CartStatisticsVO statistics = cartService.getStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取购物车统计失败", e);
            return Result.error("获取统计数据失败");
        }
    }
    
    /**
     * 获取购物车列表(分页)
     */
    @GetMapping("/list")
    public Result<Page<CartItemVO>> getCartList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<CartItemVO> page = cartService.getCartList(current, size);
            return Result.success(page);
        } catch (Exception e) {
            log.error("获取购物车列表失败", e);
            return Result.error("获取列表失败");
        }
    }
    
    /**
     * 删除购物车项
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteCartItem(@PathVariable Long id) {
        try {
            boolean success = cartService.deleteCartItem(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除购物车项失败", e);
            return Result.error("删除失败");
        }
    }
    
    /**
     * 清理过期数据
     */
    @PostMapping("/clear-expired")
    public Result<Map<String, Object>> clearExpiredData(@RequestBody Map<String, Object> params) {
        try {
            Integer days = params.get("days") != null 
                    ? Integer.parseInt(params.get("days").toString()) 
                    : 30;
            
            int clearedCount = cartService.clearExpiredData(days);
            
            Map<String, Object> result = new HashMap<>();
            result.put("clearedCount", clearedCount);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("清理过期数据失败", e);
            return Result.error("清理失败");
        }
    }
    
    /**
     * 导出购物车数据
     * TODO: 实现Excel导出
     */
    @GetMapping("/export")
    public Result<String> exportData() {
        return Result.error("导出功能待实现");
    }
}
