package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.service.ShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 店铺服务实现类
 */
@Slf4j
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {

    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private CouponMapper couponMapper;

    @Override
    public Page<Shop> getPageList(int current, int size, String shopName, String category, String floor, Integer status) {
        Page<Shop> page = new Page<>(current, size);
        QueryWrapper<Shop> wrapper = new QueryWrapper<>();
        
        // 过滤已删除的店铺（解除商户身份时不删除店铺记录，只设置status=0）
        // 但为了保险，这里也过滤deleted=1的记录
        wrapper.and(w -> w.isNull("deleted").or().eq("deleted", 0));
        
        // 过滤掉 "undefined" 字符串
        if (StrUtil.isNotBlank(shopName) && !"undefined".equals(shopName)) {
            wrapper.like("shop_name", shopName);
        }
        if (StrUtil.isNotBlank(category) && !"undefined".equals(category) && !"全部".equals(category)) {
            wrapper.eq("category", category);
        }
        if (StrUtil.isNotBlank(floor) && !"undefined".equals(floor) && !"全部".equals(floor)) {
            wrapper.eq("floor", floor);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByAsc("sort_order").orderByDesc("create_time");
        return this.page(page, wrapper);
    }
    
    @Override
    public java.util.List<Shop> getActiveShops() {
        QueryWrapper<Shop> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只查询营业中的店铺
        wrapper.eq("deleted", 0); // 过滤已删除的店铺
        wrapper.orderByAsc("sort_order").orderByDesc("create_time"); // 按排序和创建时间排序
        return this.list(wrapper);
    }
    
    @Override
    public java.util.List<String> getAllCategories() {
        // 使用原生SQL查询所有不重复的分类
        return baseMapper.selectDistinctCategories();
    }
    
    @Override
    public java.util.List<String> getAllFloors() {
        // 使用原生SQL查询所有不重复的楼层
        return baseMapper.selectDistinctFloors();
    }
    
    @Override
    public Map<String, Object> checkBeforeDelete(Long shopId) {
        log.info("检查店铺ID={}的关联数据", shopId);
        
        Map<String, Object> result = new HashMap<>();
        
        // 1. 统计关联的商户用户数 🔴 阻塞项
        LambdaQueryWrapper<MemberUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(MemberUser::getShopId, shopId);
        long merchantUserCount = memberUserMapper.selectCount(userWrapper);
        result.put("merchantUserCount", merchantUserCount);
        
        // 2. 统计上架的商品数 🔴 阻塞项
        LambdaQueryWrapper<Product> activeProductWrapper = new LambdaQueryWrapper<>();
        activeProductWrapper.eq(Product::getShopId, shopId);
        activeProductWrapper.eq(Product::getStatus, 1); // status=1 为上架
        long activeProductCount = productMapper.selectCount(activeProductWrapper);
        result.put("activeProductCount", activeProductCount);
        
        // 3. 统计所有商品数（包括已下架）
        LambdaQueryWrapper<Product> allProductWrapper = new LambdaQueryWrapper<>();
        allProductWrapper.eq(Product::getShopId, shopId);
        long allProductCount = productMapper.selectCount(allProductWrapper);
        result.put("allProductCount", allProductCount);
        
        // 4. 统计待处理订单数 🔴 阻塞项
        LambdaQueryWrapper<Order> pendingOrderWrapper = new LambdaQueryWrapper<>();
        pendingOrderWrapper.eq(Order::getShopId, shopId);
        // 待支付(1), 待发货(2), 待收货(3)
        pendingOrderWrapper.in(Order::getOrderStatus, 1, 2, 3);
        long pendingOrderCount = orderMapper.selectCount(pendingOrderWrapper);
        result.put("pendingOrderCount", pendingOrderCount);
        
        // 5. 统计历史订单总数 🟡 警告项
        LambdaQueryWrapper<Order> allOrderWrapper = new LambdaQueryWrapper<>();
        allOrderWrapper.eq(Order::getShopId, shopId);
        long allOrderCount = orderMapper.selectCount(allOrderWrapper);
        result.put("allOrderCount", allOrderCount);
        
        // 6. 统计优惠券数 🟡 警告项
        LambdaQueryWrapper<Coupon> couponWrapper = new LambdaQueryWrapper<>();
        couponWrapper.eq(Coupon::getShopId, shopId);
        long couponCount = couponMapper.selectCount(couponWrapper);
        result.put("couponCount", couponCount);
        
        // 7. 统计启用的优惠券数
        LambdaQueryWrapper<Coupon> activeCouponWrapper = new LambdaQueryWrapper<>();
        activeCouponWrapper.eq(Coupon::getShopId, shopId);
        activeCouponWrapper.eq(Coupon::getStatus, 1); // status=1 为启用
        long activeCouponCount = couponMapper.selectCount(activeCouponWrapper);
        result.put("activeCouponCount", activeCouponCount);
        
        // 8. 判断是否可以删除
        boolean canDelete = true;
        StringBuilder reason = new StringBuilder();
        
        if (merchantUserCount > 0) {
            canDelete = false;
            reason.append("该店铺还有").append(merchantUserCount).append("个关联的商户用户，请先解除商户关系；");
        }
        
        if (activeProductCount > 0) {
            canDelete = false;
            reason.append("该店铺还有").append(activeProductCount).append("个上架的商品，请先下架；");
        }
        
        if (pendingOrderCount > 0) {
            canDelete = false;
            reason.append("该店铺还有").append(pendingOrderCount).append("个待处理的订单，请先处理完订单；");
        }
        
        result.put("canDelete", canDelete);
        result.put("reason", canDelete ? "可以删除" : reason.toString());
        
        log.info("店铺ID={}检查结果: {}", shopId, result);
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteShopSafely(Long shopId) {
        log.info("开始安全删除店铺ID={}", shopId);
        
        Map<String, Object> result = new HashMap<>();
        
        // 1. 获取店铺信息
        Shop shop = this.getById(shopId);
        if (shop == null) {
            throw new RuntimeException("店铺不存在");
        }
        result.put("shopName", shop.getShopName());
        
        // 2. 处理已下架的商品（软删除或标记为删除）
        LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
        productWrapper.eq(Product::getShopId, shopId);
        productWrapper.eq(Product::getStatus, 0); // 只处理已下架的
        long offlineProductCount = productMapper.selectCount(productWrapper);
        result.put("offlineProductsHandled", offlineProductCount);
        log.info("店铺ID={}有{}个已下架商品", shopId, offlineProductCount);
        
        // 3. 停用所有优惠券
        LambdaQueryWrapper<Coupon> couponWrapper = new LambdaQueryWrapper<>();
        couponWrapper.eq(Coupon::getShopId, shopId);
        couponWrapper.eq(Coupon::getStatus, 1); // 只处理启用的
        int couponsDisabled = 0;
        var coupons = couponMapper.selectList(couponWrapper);
        for (Coupon coupon : coupons) {
            coupon.setStatus(0); // 停用
            couponMapper.updateById(coupon);
            couponsDisabled++;
        }
        result.put("couponsDisabled", couponsDisabled);
        log.info("店铺ID={}停用了{}个优惠券", shopId, couponsDisabled);
        
        // 4. 删除店铺
        boolean deleteSuccess = this.removeById(shopId);
        result.put("shopDeleted", deleteSuccess);
        
        // 5. 记录保留的数据
        result.put("historicalOrdersKept", result.get("allOrderCount")); // 保留所有历史订单
        
        log.info("店铺ID={}删除成功，结果: {}", shopId, result);
        return result;
    }
}
