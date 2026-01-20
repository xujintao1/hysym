package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.AddCartDTO;
import com.mallmember.dto.UpdateCartDTO;
import com.mallmember.entity.ShoppingCart;
import com.mallmember.service.IShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 购物车控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/cart")
public class ShoppingCartController {

    @Autowired
    private IShoppingCartService shoppingCartService;

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<String> addToCart(@Valid @RequestBody AddCartDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean success = shoppingCartService.addToCart(userId, dto.getProductId(), dto.getQuantity());
        if (success) {
            return Result.success("添加成功");
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public Result<List<ShoppingCart>> getCartList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ShoppingCart> cartList = shoppingCartService.getCartList(userId);
        return Result.success(cartList);
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update")
    public Result<String> updateQuantity(@Valid @RequestBody UpdateCartDTO dto) {
        boolean success = shoppingCartService.updateQuantity(dto.getCartId(), dto.getQuantity());
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/remove")
    public Result<String> removeItems(@RequestParam List<Long> ids) {
        boolean success = shoppingCartService.removeItems(ids);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 更新选中状态
     */
    @PutMapping("/select")
    public Result<String> updateSelected(@RequestParam List<Long> ids, @RequestParam Integer selected) {
        boolean success = shoppingCartService.updateSelected(ids, selected);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<String> clearCart(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean success = shoppingCartService.clearCart(userId);
        if (success) {
            return Result.success("清空成功");
        } else {
            return Result.error("清空失败");
        }
    }

    /**
     * 获取购物车商品数量
     */
    @GetMapping("/count")
    public Result<Integer> getCartCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        int count = shoppingCartService.getCartCount(userId);
        return Result.success(count);
    }

    /**
     * 获取购物车统计数据
     */
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> getCartStatistics() {
        try {
            // 获取所有购物车数据进行统计
            List<ShoppingCart> allCarts = shoppingCartService.list();
            
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("totalItems", allCarts.size());
            stats.put("totalUsers", allCarts.stream()
                .map(ShoppingCart::getUserId)
                .distinct()
                .count());
            stats.put("totalQuantity", allCarts.stream()
                .mapToInt(ShoppingCart::getQuantity)
                .sum());
            stats.put("selectedItems", allCarts.stream()
                .filter(cart -> cart.getSelected() != null && cart.getSelected() == 1)
                .count());
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取购物车统计失败", e);
            return Result.error(e.getMessage());
        }
    }
}
