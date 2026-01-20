package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Coupon;
import com.mallmember.entity.Shop;
import com.mallmember.service.ICouponService;
import com.mallmember.service.ShopService;
import com.mallmember.mapper.UserCouponMapper;
import com.mallmember.entity.UserCoupon;
import com.mallmember.context.UserContext;
import com.mallmember.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.stream.Collectors;

import java.util.HashMap;
import java.util.Map;

/**
 * 优惠券管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/coupon")
@CrossOrigin
public class CouponController {

    @Autowired
    private ICouponService couponService;
    
    @Autowired
    private ShopService shopService;
    
    @Autowired
    private UserCouponMapper userCouponMapper;
    
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category) {
        
        Page<Coupon> page = couponService.listCoupons(current, size, name, type, status, category);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    @GetMapping(value = "/{id:\\d+}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Coupon coupon = couponService.getById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", coupon);
        return result;
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody Coupon coupon) {
        if (coupon.getUsedCount() == null) {
            coupon.setUsedCount(0);
        }
        if (coupon.getReceivedCount() == null) {
            coupon.setReceivedCount(0);
        }
        
        // 自动生成唯一的优惠券代码（如果未提供）
        if (coupon.getCouponCode() == null || coupon.getCouponCode().trim().isEmpty()) {
            coupon.setCouponCode(generateUniqueCouponCode());
        }
        
        // 如果是店铺券，且shopName为空，根据shopId查询并填充
        if ("SHOP".equals(coupon.getCouponCategory()) && coupon.getShopId() != null) {
            if (coupon.getShopName() == null || coupon.getShopName().trim().isEmpty()) {
                com.mallmember.entity.Shop shop = shopService.getById(coupon.getShopId());
                if (shop != null) {
                    coupon.setShopName(shop.getShopName());
                    coupon.setShopLocation(shop.getLocation());
                }
            }
        }
        
        boolean success = couponService.save(coupon);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success);
        return result;
    }
    
    /**
     * 生成唯一的优惠券代码
     */
    private String generateUniqueCouponCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder();
        java.util.Random random = new java.util.Random();
        
        // 生成格式：XXXX-XXXX-XXXX-XXXX
        for (int i = 0; i < 4; i++) {
            if (i > 0) {
                code.append("-");
            }
            for (int j = 0; j < 4; j++) {
                code.append(chars.charAt(random.nextInt(chars.length())));
            }
        }
        
        // 添加时间戳确保唯一性
        code.append("-").append(System.currentTimeMillis() % 10000);
        
        return code.toString();
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody Coupon coupon) {
        return doUpdate(coupon);
    }
    
    @PutMapping("/{id:\\d+}")
    public Map<String, Object> updateById(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        return doUpdate(coupon);
    }
    
    private Map<String, Object> doUpdate(Coupon coupon) {
        // 如果是店铺券，且shopName为空，根据shopId查询并填充
        if ("SHOP".equals(coupon.getCouponCategory()) && coupon.getShopId() != null) {
            if (coupon.getShopName() == null || coupon.getShopName().trim().isEmpty()) {
                com.mallmember.entity.Shop shop = shopService.getById(coupon.getShopId());
                if (shop != null) {
                    coupon.setShopName(shop.getShopName());
                    coupon.setShopLocation(shop.getLocation());
                }
            }
        }
        
        boolean success = couponService.updateById(coupon);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    @DeleteMapping(value = "/{id:\\d+}")
    public Map<String, Object> delete(@PathVariable Long id) {
        // ✅ 级联删除：先删除用户已领取的记录，再删除优惠券
        boolean success = couponService.deleteCouponCascade(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }

    @PutMapping(value = "/{id:\\d+}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = couponService.updateStatus(id, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "状态更新成功" : "状态更新失败");
        result.put("data", success);
        return result;
    }

    /**
     * 小程序领券中心接口
     * GET /api/coupon/center/list?category=CATEGORY|BRAND|SHOP|UNIVERSAL
     * 只返回启用且在领券中心展示的优惠券
     */
    @GetMapping("/center/list")
    public Map<String, Object> centerList(@RequestParam(required = false) String category, HttpServletRequest request) {
        Page<Coupon> page = new Page<>(1, 100);
        
        // 构建查询条件
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        
        wrapper.eq(Coupon::getStatus, 1)       // 只查询启用的
               .eq(Coupon::getIsShown, 1)      // 只查询在领券中心展示的
               .and(w -> w
                   // RELATIVE类型：领取后生效，不需要检查时间
                   .eq(Coupon::getValidityType, "RELATIVE")
                   .or()
                   // FIXED类型：固定日期，需要检查开始和结束时间
                   .nested(fw -> fw
                       .eq(Coupon::getValidityType, "FIXED")
                       .le(Coupon::getStartTime, now)
                       .ge(Coupon::getEndTime, now)
                   )
                   .or()
                   // 兼容旧数据：validityType为空但有时间范围的
                   .nested(fw -> fw
                       .isNull(Coupon::getValidityType)
                       .and(nw -> nw
                           .isNull(Coupon::getStartTime)
                           .or()
                           .le(Coupon::getStartTime, now)
                       )
                       .and(nw -> nw
                           .isNull(Coupon::getEndTime)
                           .or()
                           .ge(Coupon::getEndTime, now)
                       )
                   )
               );
        
        // 如果传入了category参数且不为空，则按分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Coupon::getCouponCategory, category.toUpperCase());
        }
        
        // 排序：优先级降序，排序号升序
        wrapper.orderByDesc(Coupon::getPriority)
               .orderByAsc(Coupon::getSortOrder);
        
        Page<Coupon> result = couponService.page(page, wrapper);
        
        // ✅ 添加用户已领取数量信息，供前端判断
        Long userId = getUserIdFromRequest(request);
        result.getRecords().forEach(coupon -> {
            // ✅ 查询店铺地址（店铺券）
            if (coupon.getShopId() != null) {
                Shop shop = shopService.getById(coupon.getShopId());
                if (shop != null) {
                    coupon.setShopAddress(shop.getAddress());
                }
            }
            
            // 查询用户已领取该优惠券的数量
            if (userId != null && coupon.getLimitPerUser() != null && coupon.getLimitPerUser() > 0) {
                LambdaQueryWrapper<UserCoupon> countWrapper = new LambdaQueryWrapper<>();
                countWrapper.eq(UserCoupon::getUserId, userId)
                           .eq(UserCoupon::getCouponId, coupon.getId());
                Long receivedCount = userCouponMapper.selectCount(countWrapper);
                // 设置到coupon对象中（前端可根据 receivedCount 和 limitPerUser 判断是否可领取）
                coupon.setReceivedCount(receivedCount.intValue());
            }
        });
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", result);
        response.putAll(Map.of(
            "records", result.getRecords(),
            "total", result.getTotal(),
            "size", result.getSize(),
            "current", result.getCurrent()
        ));
        return response;
    }

    /**
     * 批量更新优惠券展示状态
     */
    @PutMapping("/batch-show")
    public Map<String, Object> batchUpdateShow(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        java.util.List<Long> ids = (java.util.List<Long>) params.get("ids");
        Integer isShown = (Integer) params.get("isShown");
        
        boolean success = couponService.batchUpdateShow(ids, isShown);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "批量更新成功" : "批量更新失败");
        result.put("data", success);
        return result;
    }

    /**
     * 获取优惠券统计信息
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = couponService.getStats();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", stats);
        return result;
    }

    /**
     * 获取优惠券领取趋势数据
     * @param days 天数（默认7天）
     */
    @GetMapping("/trend")
    public Map<String, Object> getCouponTrend(@RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> result = new HashMap<>();
        try {
            java.util.List<Map<String, Object>> trendData = couponService.getCouponReceiveTrend(days);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", trendData);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取趋势数据失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取店铺优惠券（小程序端使用）
     * GET /api/coupon/shop/{shopId}
     * 返回：店铺券（该店铺）+ 品类券（店铺所属品类）+ 通用券
     */
    @GetMapping("/shop/{shopId}")
    public Map<String, Object> getShopCoupons(@PathVariable Long shopId) {
        try {
            // 1. 查询店铺信息，获取店铺的categoryId
            com.mallmember.entity.Shop shop = shopService.getById(shopId);
            if (shop == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("code", 404);
                response.put("message", "店铺不存在");
                response.put("data", new java.util.ArrayList<>());
                return response;
            }
            
            Long shopCategoryId = shop.getCategoryId();
            
            // 2. 构建查询条件
            Page<Coupon> page = new Page<>(1, 20);
            
            // 使用多个查询条件组合：店铺券 OR 品类券 OR 通用券
            Page<Coupon> result = couponService.lambdaQuery()
                    .eq(Coupon::getStatus, 1)  // 启用状态
                    .le(Coupon::getStartTime, java.time.LocalDateTime.now())  // 已开始
                    .ge(Coupon::getEndTime, java.time.LocalDateTime.now())   // 未结束
                    .apply("total_count > received_count")  // 有库存
                    .nested(wrapper -> wrapper
                        // 店铺券：匹配当前店铺ID
                        .eq(Coupon::getShopId, shopId)
                        // 或品类券：匹配店铺的品类ID（如果存在）
                        .or(shopCategoryId != null).eq(shopCategoryId != null, Coupon::getCategoryId, shopCategoryId)
                        // 或通用券
                        .or().eq(Coupon::getCouponCategory, "UNIVERSAL")
                    )
                    .orderByDesc(Coupon::getPriority)  // 优先级高的在前
                    .orderByDesc(Coupon::getAmount)     // 金额大的在前
                    .page(page);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", result.getRecords());
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
            response.put("data", new java.util.ArrayList<>());
            return response;
        }
    }
    
    /**
     * 从请求头中解析JWT获取用户ID
     * 用于公开接口需要可选获取用户信息的场景
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    return jwtUtil.getUserIdFromToken(token);
                }
            } catch (Exception e) {
                log.debug("解析Token失败: {}", e.getMessage());
            }
        }
        return null;
    }

    /**
     * 核销优惠券（商户端使用）
     * POST /api/coupon/verify
     */
    @PostMapping("/verify")
    public Map<String, Object> verifyCoupon(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userCouponId = Long.valueOf(params.get("userCouponId").toString());
            Long shopId = params.get("shopId") != null ? Long.valueOf(params.get("shopId").toString()) : null;
            
            // 查询用户优惠券
            UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
            if (userCoupon == null) {
                result.put("code", 404);
                result.put("message", "优惠券不存在");
                return result;
            }
            
            // 检查状态
            if (userCoupon.getStatus() != 0) {
                result.put("code", 400);
                result.put("message", userCoupon.getStatus() == 1 ? "优惠券已使用" : "优惠券已过期");
                return result;
            }
            
            // 检查是否过期
            if (userCoupon.getExpireTime() != null && userCoupon.getExpireTime().isBefore(java.time.LocalDateTime.now())) {
                result.put("code", 400);
                result.put("message", "优惠券已过期");
                return result;
            }
            
            // 查询优惠券信息，检查是否是店铺券
            Coupon coupon = couponService.getById(userCoupon.getCouponId());
            if (coupon != null && "SHOP".equals(coupon.getCouponCategory())) {
                // 店铺券需要验证商户
                if (coupon.getShopId() != null && !coupon.getShopId().equals(shopId)) {
                    result.put("code", 403);
                    result.put("message", "该优惠券只能在指定店铺使用");
                    return result;
                }
            }
            
            // 执行核销
            userCoupon.setStatus(1);  // 已使用
            userCoupon.setUseTime(java.time.LocalDateTime.now());
            userCoupon.setVerifyTime(java.time.LocalDateTime.now());
            userCoupon.setVerifyShopId(shopId);
            
            userCouponMapper.updateById(userCoupon);
            
            // 更新优惠券使用计数
            if (coupon != null) {
                coupon.setUsedCount(coupon.getUsedCount() + 1);
                couponService.updateById(coupon);
            }
            
            log.info("优惠券核销成功: userCouponId={}, shopId={}", userCouponId, shopId);
            
            result.put("code", 200);
            result.put("message", "核销成功");
            result.put("data", true);
        } catch (Exception e) {
            log.error("优惠券核销失败", e);
            result.put("code", 500);
            result.put("message", "核销失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取商户核销历史（商户端使用）
     * GET /api/coupon/verify-history?shopId=xxx
     */
    @GetMapping("/verify-history")
    public Map<String, Object> getVerifyHistory(@RequestParam Long shopId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询今日该商户核销的优惠券
            java.time.LocalDateTime todayStart = java.time.LocalDate.now().atStartOfDay();
            
            LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserCoupon::getVerifyShopId, shopId)
                   .ge(UserCoupon::getVerifyTime, todayStart)
                   .orderByDesc(UserCoupon::getVerifyTime);
            
            List<UserCoupon> records = userCouponMapper.selectList(wrapper);
            
            // 补充优惠券信息
            List<Map<String, Object>> historyList = records.stream().map(uc -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", uc.getId());
                item.put("verifyTime", uc.getVerifyTime());
                
                // 查询优惠券详情
                Coupon coupon = couponService.getById(uc.getCouponId());
                if (coupon != null) {
                    item.put("couponName", coupon.getName());
                    item.put("amount", coupon.getAmount());
                }
                return item;
            }).collect(Collectors.toList());
            
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", historyList);
        } catch (Exception e) {
            log.error("获取核销历史失败", e);
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }
}
