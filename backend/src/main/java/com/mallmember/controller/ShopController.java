package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.Shop;
import com.mallmember.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 店铺管理控制器
 */
@Slf4j
@Tag(name = "店铺管理", description = "店铺相关接口")
@RestController
@RequestMapping("/api/shops")
public class ShopController {

    @Autowired
    private ShopService shopService;

    @Operation(summary = "获取所有店铺（未删除）")
    @GetMapping("/all")
    public Result<java.util.List<Shop>> getAllShops() {
        // 只返回未删除的店铺（deleted=0）
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Shop> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Shop::getDeleted, 0);
        wrapper.orderByAsc(Shop::getShopName);
        java.util.List<Shop> shops = shopService.list(wrapper);
        return Result.success(shops);
    }

    @Operation(summary = "获取营业中的店铺（小程序端）")
    @GetMapping("/active")
    public Result<java.util.List<Shop>> getActiveShops() {
        java.util.List<Shop> shops = shopService.getActiveShops();
        return Result.success(shops);
    }

    @Operation(summary = "分页查询店铺列表")
    @GetMapping("/list")
    public Result<Page<Shop>> getPageList(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "店铺名称") @RequestParam(required = false) String shopName,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "楼层") @RequestParam(required = false) String floor,
            @Parameter(description = "状态") @RequestParam(required = false) String statusStr) {
        
        // 处理 undefined 字符串
        if ("undefined".equals(shopName)) {
            shopName = null;
        }
        if ("undefined".equals(category) || "全部".equals(category)) {
            category = null;
        }
        if ("undefined".equals(floor) || "全部".equals(floor)) {
            floor = null;
        }
        
        Integer status = null;
        if (statusStr != null && !"undefined".equals(statusStr)) {
            try {
                status = Integer.parseInt(statusStr);
            } catch (NumberFormatException e) {
                // 忽略无效的状态值
            }
        }
        
        Page<Shop> page = shopService.getPageList(current, size, shopName, category, floor, status);
        return Result.success(page);
    }
    
    @Operation(summary = "获取所有分类")
    @GetMapping("/categories")
    public Result<java.util.List<String>> getCategories() {
        java.util.List<String> categories = shopService.getAllCategories();
        return Result.success(categories);
    }
    
    @Operation(summary = "获取所有楼层")
    @GetMapping("/floors")
    public Result<java.util.List<String>> getFloors() {
        java.util.List<String> floors = shopService.getAllFloors();
        return Result.success(floors);
    }

    @Operation(summary = "获取店铺信息")
    @GetMapping("/info")
    public Result<Shop> getShopInfo() {
        // 获取第一个店铺信息（单店铺模式）
        java.util.List<Shop> shops = shopService.list();
        if (shops != null && !shops.isEmpty()) {
            return Result.success(shops.get(0));
        }
        return Result.error("店铺信息不存在");
    }

    @Operation(summary = "获取店铺详情")
    @GetMapping("/detail/{id}")
    public Result<Shop> getByDetailId(@Parameter(description = "店铺ID") @PathVariable Long id) {
        Shop shop = shopService.getById(id);
        return Result.success(shop);
    }

    @Operation(summary = "获取店铺详情（RESTful风格）")
    @GetMapping("/{id}")
    public Result<Shop> getById(@Parameter(description = "店铺ID") @PathVariable Long id) {
        Shop shop = shopService.getById(id);
        if (shop == null) {
            return Result.error("店铺不存在");
        }
        return Result.success(shop);
    }

    @Operation(summary = "新增店铺")
    @PostMapping
    public Result<Boolean> save(@RequestBody Shop shop) {
        boolean result = shopService.save(shop);
        return Result.success(result);
    }

    @Operation(summary = "更新店铺信息")
    @PutMapping
    public Result<Boolean> update(@RequestBody Shop shop) {
        boolean result = shopService.updateById(shop);
        return Result.success(result);
    }

    @Operation(summary = "删除前检查店铺关联数据")
    @GetMapping("/{id}/delete-check")
    public Result<Map<String, Object>> checkBeforeDelete(@Parameter(description = "店铺ID") @PathVariable Long id) {
        try {
            Map<String, Object> checkResult = shopService.checkBeforeDelete(id);
            return Result.success(checkResult);
        } catch (Exception e) {
            log.error("检查店铺关联数据失败", e);
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "删除店铺（含安全检查）")
    @DeleteMapping("/{id}")
    public Result<Map<String, Object>> delete(@Parameter(description = "店铺ID") @PathVariable Long id) {
        try {
            log.info("准备删除店铺，ID={}", id);
            
            // 1. 检查店铺是否存在
            Shop shop = shopService.getById(id);
            if (shop == null) {
                return Result.error("店铺不存在");
            }
            
            // 2. 执行删除前检查
            Map<String, Object> checkResult = shopService.checkBeforeDelete(id);
            
            // 3. 判断是否可以删除
            boolean canDelete = (boolean) checkResult.get("canDelete");
            if (!canDelete) {
                String reason = (String) checkResult.get("reason");
                log.warn("店铺ID={}删除失败：{}", id, reason);
                return Result.error(reason);
            }
            
            // 4. 执行删除
            Map<String, Object> deleteResult = shopService.deleteShopSafely(id);
            
            log.info("店铺删除成功，ID={}, 结果={}", id, deleteResult);
            return Result.success(deleteResult);
            
        } catch (Exception e) {
            log.error("删除店铺失败，ID={}", id, e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @Operation(summary = "获取店铺统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getShopStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 店铺总数（未删除）
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Shop> totalWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        totalWrapper.eq(Shop::getDeleted, 0);
        long total = shopService.count(totalWrapper);
        stats.put("total", total);
        
        // 营业中店铺
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Shop> activeWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        activeWrapper.eq(Shop::getDeleted, 0).eq(Shop::getStatus, 1);
        long active = shopService.count(activeWrapper);
        stats.put("active", active);
        
        // 已关闭店铺
        stats.put("closed", total - active);
        
        // 店主数量（等于店铺数量，每个店铺1个店主）
        stats.put("owners", total);
        
        return Result.success(stats);
    }
    
    @Autowired
    private com.mallmember.mapper.MemberUserMapper memberUserMapper;
    
    @Autowired
    private com.mallmember.mapper.ShopMapper shopMapper;
    
    @Autowired
    private com.mallmember.mapper.MerchantStaffMapper merchantStaffMapper;
    
    /**
     * 检查当前用户是否有待认领的店铺
     * 根据用户手机号匹配店铺的联系电话
     */
    @Operation(summary = "检查待认领店铺")
    @GetMapping("/check-claimable")
    public Result<java.util.List<Shop>> checkClaimableShops() {
        Long userId = com.mallmember.context.UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        // 获取当前用户信息
        com.mallmember.entity.MemberUser user = memberUserMapper.selectById(userId);
        if (user == null || user.getPhone() == null || user.getPhone().isEmpty()) {
            return Result.success(new java.util.ArrayList<>());
        }
        
        // 检查用户是否已经有店铺
        if (user.getShopId() != null) {
            return Result.success(new java.util.ArrayList<>());
        }
        
        // 查询待认领的店铺（联系电话匹配 + ownerUserId为空）
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Shop> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("contact_phone", user.getPhone())
               .isNull("owner_user_id")
               .eq("deleted", 0);
        
        java.util.List<Shop> claimableShops = shopMapper.selectList(wrapper);
        
        log.info("检查待认领店铺 - userId: {}, phone: {}, 找到: {} 个", 
                userId, user.getPhone(), claimableShops.size());
        
        return Result.success(claimableShops);
    }
    
    /**
     * 认领店铺
     */
    @Operation(summary = "认领店铺")
    @PostMapping("/{shopId}/claim")
    public Result<Void> claimShop(@PathVariable Long shopId) {
        Long userId = com.mallmember.context.UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 获取用户信息
            com.mallmember.entity.MemberUser user = memberUserMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            if (user.getShopId() != null) {
                return Result.error("您已绑定其他店铺");
            }
            
            // 获取店铺信息
            Shop shop = shopMapper.selectById(shopId);
            if (shop == null) {
                return Result.error("店铺不存在");
            }
            if (shop.getOwnerUserId() != null) {
                return Result.error("该店铺已被认领");
            }
            
            // 验证手机号是否匹配
            if (!user.getPhone().equals(shop.getContactPhone())) {
                return Result.error("您的手机号与店铺联系电话不匹配");
            }
            
            // 绑定店铺
            shop.setOwnerUserId(userId);
            shopMapper.updateById(shop);
            
            // 更新用户信息
            user.setShopId(shopId);
            user.setRole("merchant_owner");
            memberUserMapper.updateById(user);
            
            // 创建merchant_staff记录
            com.mallmember.entity.MerchantStaff staff = new com.mallmember.entity.MerchantStaff();
            staff.setShopId(shopId);
            staff.setUserId(userId);
            staff.setRole("owner");
            staff.setStatus(1);
            staff.setJoinedAt(java.time.LocalDateTime.now());
            staff.setCreatedAt(java.time.LocalDateTime.now());
            merchantStaffMapper.insert(staff);
            
            log.info("用户认领店铺成功 - userId: {}, shopId: {}, shopName: {}", 
                    userId, shopId, shop.getShopName());
            
            return Result.success();
            
        } catch (Exception e) {
            log.error("认领店铺失败 - userId: {}, shopId: {}", userId, shopId, e);
            return Result.error("认领失败：" + e.getMessage());
        }
    }
}
