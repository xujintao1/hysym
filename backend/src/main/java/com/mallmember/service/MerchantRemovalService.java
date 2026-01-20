package com.mallmember.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商户身份解除服务
 * 负责解除商户身份时的数据软删除处理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantRemovalService {
    
    private final MemberUserMapper memberUserMapper;
    private final ShopMapper shopMapper;
    private final ProductMapper productMapper;
    private final CouponMapper couponMapper;
    private final GoodPriceMapper goodPriceMapper;
    private final BannerMapper bannerMapper;
    private final OrderMapper orderMapper;
    private final UserCouponMapper userCouponMapper;
    private final JobRecruitmentMapper jobRecruitmentMapper;
    private final MerchantStaffMapper merchantStaffMapper;
    private final ShopApplyMapper shopApplyMapper;
    
    /**
     * 解除商户身份（完整版 - 包含软删除关联数据）
     * 
     * @param userId 用户ID
     * @return 处理结果详情
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> removeMerchantWithData(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 获取用户信息
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (user.getShopId() == null) {
            throw new RuntimeException("该用户不是商户，无需解除");
        }
        
        Long shopId = user.getShopId();
        log.info("📤 开始解除商户身份 - userId: {}, shopId: {}", userId, shopId);
        
        // 2. 前置检查：是否有未完成订单
        Map<String, Object> pendingCheck = checkPendingOrders(shopId);
        if ((Long) pendingCheck.get("count") > 0) {
            throw new RuntimeException("该商户还有 " + pendingCheck.get("count") + " 个未完成订单（待发货/待取货），请先处理完订单后再解除");
        }
        
        // 3. 直接清除所有关联该店铺的用户的商户身份（不依赖merchant_staff表的status）
        // 注意：只清除shop_id，不清除role（保留核销员身份）
        UpdateWrapper<MemberUser> userWrapper = new UpdateWrapper<>();
        userWrapper.eq("shop_id", shopId)
                   .set("shop_id", null);
        // ⚠️ 不清除role字段！核销员身份与商户身份是独立的
        int totalUserUpdated = memberUserMapper.update(null, userWrapper);
        result.put("userUpdated", totalUserUpdated);
        log.info("✅ 已清除所有关联该店铺的用户商户身份 - shopId: {}, 总数: {}（保留核销员身份）", shopId, totalUserUpdated);
        
        // 5. 软删除merchant_staff表中的所有员工记录
        UpdateWrapper<MerchantStaff> staffWrapper = new UpdateWrapper<>();
        staffWrapper.eq("shop_id", shopId)
                    .set("status", 0);  // 设置为禁用状态
        int staffDeleted = merchantStaffMapper.update(null, staffWrapper);
        result.put("staffDeleted", staffDeleted);
        log.info("✅ 已禁用所有员工记录 - count: {}", staffDeleted);
        
        // 4. 软删除店铺
        int shopCount = softDeleteShop(shopId);
        result.put("shopDeleted", shopCount);
        log.info("✅ 已软删除店铺 - shopId: {}", shopId);
        
        // 5. 软删除商品
        int productCount = softDeleteProducts(shopId);
        result.put("productsDeleted", productCount);
        log.info("✅ 已软删除商品 - count: {}", productCount);
        
        // 6. 软删除优惠券
        int couponCount = softDeleteCoupons(shopId);
        result.put("couponsDeleted", couponCount);
        log.info("✅ 已软删除优惠券 - count: {}", couponCount);
        
        // 7. 处理用户已领取的优惠券
        int userCouponCount = invalidateUserCoupons(shopId);
        result.put("userCouponsInvalidated", userCouponCount);
        log.info("✅ 已处理用户优惠券 - count: {}", userCouponCount);
        
        // 8. 软删除喵街好价
        int goodPriceCount = softDeleteGoodPrices(shopId);
        result.put("goodPricesDeleted", goodPriceCount);
        log.info("✅ 已软删除喵街好价 - count: {}", goodPriceCount);
        
        // 9. 软删除轮播图
        int bannerCount = softDeleteBanners(shopId);
        result.put("bannersDeleted", bannerCount);
        log.info("✅ 已软删除轮播图 - count: {}", bannerCount);
        
        // 10. 软删除招聘信息
        int recruitmentCount = softDeleteRecruitments(shopId);
        result.put("recruitmentsDeleted", recruitmentCount);
        log.info("✅ 已软删除招聘信息 - count: {}", recruitmentCount);
        
        // 11. 更新入驻申请状态为"已解除"
        int applyCount = updateShopApplyStatus(shopId);
        result.put("applyStatusUpdated", applyCount);
        log.info("✅ 已更新入驻申请状态为'已解除' - count: {}", applyCount);
        
        result.put("success", true);
        result.put("message", "已解除商户身份，用户可重新申请入驻");
        result.put("shopId", shopId);
        
        log.info("🎉 商户身份解除完成 - userId: {}, shopId: {}, result: {}", userId, shopId, result);
        
        return result;
    }
    
    /**
     * 检查是否有未完成订单
     */
    public Map<String, Object> checkPendingOrders(Long shopId) {
        Map<String, Object> result = new HashMap<>();
        
        // 未完成订单状态：1-待支付, 2-待发货/待取货, 3-已发货
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("shop_id", shopId)
               .in("order_status", Arrays.asList(1, 2, 3))
               .eq("deleted", 0);
        
        Long count = orderMapper.selectCount(wrapper);
        result.put("count", count);
        result.put("hasPending", count > 0);
        
        return result;
    }
    
    /**
     * 软删除店铺（假删除，保留历史订单数据）
     * 注意：店铺记录保留但标记为已删除，历史订单查询时仍可关联
     * 设置 deleted=1 让店铺从管理列表消失，同时保留数据完整性
     */
    private int softDeleteShop(Long shopId) {
        // ✅ 设置 deleted=1（软删除），店铺从列表消失但数据保留
        // 历史订单查询时可以用 JOIN 忽略 deleted 条件来获取店铺信息
        UpdateWrapper<Shop> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", shopId)
               .eq("deleted", 0)
               .set("deleted", 1)  // 软删除，从列表消失
               .set("status", 0)   // 同时设为停业状态
               .set("update_time", LocalDateTime.now());
        
        return shopMapper.update(null, wrapper);
    }
    
    /**
     * 软删除商品
     */
    private int softDeleteProducts(Long shopId) {
        UpdateWrapper<Product> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId)
               .eq("deleted", 0)
               .set("deleted", 1)
               .set("status", 0)  // 下架
               .set("update_time", LocalDateTime.now());
        
        return productMapper.update(null, wrapper);
    }
    
    /**
     * 软删除优惠券
     */
    private int softDeleteCoupons(Long shopId) {
        UpdateWrapper<Coupon> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId)
               .eq("deleted", 0)
               .set("deleted", 1)
               .set("status", 0)  // 停用
               .set("update_time", LocalDateTime.now());
        
        return couponMapper.update(null, wrapper);
    }
    
    /**
     * 处理用户已领取的优惠券（标记为失效）
     */
    private int invalidateUserCoupons(Long shopId) {
        // 先查询该店铺的所有优惠券ID
        QueryWrapper<Coupon> couponWrapper = new QueryWrapper<>();
        couponWrapper.eq("shop_id", shopId);
        List<Coupon> coupons = couponMapper.selectList(couponWrapper);
        
        if (coupons.isEmpty()) {
            return 0;
        }
        
        List<Long> couponIds = coupons.stream()
                .map(Coupon::getId)
                .collect(Collectors.toList());
        
        // 将用户已领取但未使用的优惠券标记为已失效
        // status: 0-未使用, 1-已使用, 2-已过期, 3-已失效（商家停业）
        UpdateWrapper<UserCoupon> wrapper = new UpdateWrapper<>();
        wrapper.in("coupon_id", couponIds)
               .eq("status", 0)  // 只处理未使用的
               .set("status", 3);  // 标记为已失效
        
        return userCouponMapper.update(null, wrapper);
    }
    
    /**
     * 软删除喵街好价
     */
    private int softDeleteGoodPrices(Long shopId) {
        UpdateWrapper<GoodPrice> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId)
               .eq("deleted", 0)
               .set("deleted", 1)
               .set("status", 0)  // 停用
               .set("update_time", LocalDateTime.now());
        
        return goodPriceMapper.update(null, wrapper);
    }
    
    /**
     * 软删除轮播图
     */
    private int softDeleteBanners(Long shopId) {
        UpdateWrapper<Banner> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId)
               .isNull("deleted").or().eq("deleted", 0)
               .set("deleted", 1)
               .set("status", 0);  // 停用
        
        return bannerMapper.update(null, wrapper);
    }
    
    /**
     * 软删除招聘信息
     */
    private int softDeleteRecruitments(Long shopId) {
        UpdateWrapper<JobRecruitment> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId)
               .eq("deleted", 0)
               .set("deleted", 1)
               .set("status", 3)  // 设置为已下架状态
               .set("updated_at", LocalDateTime.now());
        
        return jobRecruitmentMapper.update(null, wrapper);
    }
    
    /**
     * 更新入驻申请状态为"已解除"
     * 状态3表示已解除，允许用户重新申请
     */
    private int updateShopApplyStatus(Long shopId) {
        UpdateWrapper<ShopApply> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId)
               .eq("status", 1)  // 只处理已通过的申请
               .set("status", 3)  // 更新为已解除
               .set("update_time", LocalDateTime.now());
        
        return shopApplyMapper.update(null, wrapper);
    }
    
    /**
     * 仅解除商户身份（简单版 - 只清除shop_id）
     * 注意：使用 UpdateWrapper 显式设置 shop_id 为 null
     * 因为 MyBatis Plus 的 updateById 默认不更新 null 值
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean removeMerchantOnly(Long userId) {
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (user.getShopId() == null) {
            throw new RuntimeException("该用户不是商户，无需解除");
        }
        
        // 使用 UpdateWrapper 显式设置 shop_id 为 null
        UpdateWrapper<MemberUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", userId)
                     .set("shop_id", null);
        return memberUserMapper.update(null, updateWrapper) > 0;
    }
    
    /**
     * 获取商户关联数据统计（用于解除前预览）
     */
    public Map<String, Object> getMerchantDataStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        MemberUser user = memberUserMapper.selectById(userId);
        if (user == null || user.getShopId() == null) {
            stats.put("isMerchant", false);
            return stats;
        }
        
        Long shopId = user.getShopId();
        stats.put("isMerchant", true);
        stats.put("shopId", shopId);
        
        // 统计各类数据数量
        stats.put("productCount", productMapper.selectCount(
                new QueryWrapper<Product>().eq("shop_id", shopId).eq("deleted", 0)));
        
        stats.put("couponCount", couponMapper.selectCount(
                new QueryWrapper<Coupon>().eq("shop_id", shopId).eq("deleted", 0)));
        
        stats.put("goodPriceCount", goodPriceMapper.selectCount(
                new QueryWrapper<GoodPrice>().eq("shop_id", shopId).eq("deleted", 0)));
        
        stats.put("orderCount", orderMapper.selectCount(
                new QueryWrapper<Order>().eq("shop_id", shopId).eq("deleted", 0)));
        
        // 未完成订单检查
        Map<String, Object> pendingCheck = checkPendingOrders(shopId);
        stats.put("pendingOrderCount", pendingCheck.get("count"));
        stats.put("canRemove", !((Boolean) pendingCheck.get("hasPending")));
        
        return stats;
    }
}
