package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.Coupon;
import com.mallmember.entity.UserCoupon;
import com.mallmember.mapper.CouponMapper;
import com.mallmember.mapper.UserCouponMapper;
import com.mallmember.service.ICouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 优惠券服务实现类
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

    @Autowired
    private UserCouponMapper userCouponMapper;
    
    @Autowired
    private com.mallmember.mapper.ShopMapper shopMapper;

    @Override
    public Page<Coupon> listCoupons(int current, int size, String name, String type, Integer status) {
        Page<Coupon> page = new Page<>(current, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        
        // 过滤已删除的优惠券
        wrapper.and(w -> w.isNull(Coupon::getDeleted).or().eq(Coupon::getDeleted, 0));
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Coupon::getName, name);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Coupon::getType, type);
        }
        
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        
        wrapper.orderByDesc(Coupon::getCreateTime);
        
        Page<Coupon> result = this.page(page, wrapper);
        
        // 填充店铺地址（包括已删除的店铺）
        for (Coupon coupon : result.getRecords()) {
            if (coupon.getShopId() != null) {
                com.mallmember.entity.Shop shop = shopMapper.selectByIdIncludeDeleted(coupon.getShopId());
                if (shop != null) {
                    coupon.setShopAddress(shop.getAddress());
                }
            }
        }
        
        return result;
    }
    
    @Override
    public Page<Coupon> listCoupons(int current, int size, String name, String type, Integer status, String category) {
        Page<Coupon> page = new Page<>(current, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        
        // 过滤已删除的优惠券
        wrapper.and(w -> w.isNull(Coupon::getDeleted).or().eq(Coupon::getDeleted, 0));
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Coupon::getName, name);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Coupon::getType, type);
        }
        
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        
        // 优惠券分类过滤
        if (StringUtils.hasText(category)) {
            wrapper.eq(Coupon::getCouponCategory, category);
        }
        
        wrapper.orderByDesc(Coupon::getCreateTime);
        
        Page<Coupon> result = this.page(page, wrapper);
        
        // 填充店铺地址（包括已删除的店铺）
        for (Coupon coupon : result.getRecords()) {
            if (coupon.getShopId() != null) {
                com.mallmember.entity.Shop shop = shopMapper.selectByIdIncludeDeleted(coupon.getShopId());
                if (shop != null) {
                    coupon.setShopAddress(shop.getAddress());
                }
            }
        }
        
        return result;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        return baseMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean incrementUsedCount(Long id) {
        return baseMapper.incrementUsedCount(id) > 0;
    }
    
    @Override
    public List<Coupon> getNewbieCoupons() {
        // 获取状态为启用且在有效期内的优惠券，限制3张
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getStatus, 1);
        wrapper.le(Coupon::getStartTime, DateTimeUtil.now());
        wrapper.ge(Coupon::getEndTime, DateTimeUtil.now());
        wrapper.orderByDesc(Coupon::getCreateTime);
        wrapper.last("LIMIT 3");
        return this.list(wrapper);
    }
    
    @Override
    public Map<String, Object> getUserCoupons(Long userId, Integer status, int page, int size) {
        // 简化实现：返回所有可用优惠券
        Page<Coupon> couponPage = new Page<>(page, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getStatus, 1);
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        Page<Coupon> result = this.page(couponPage, wrapper);
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", result.getRecords());
        resultMap.put("total", result.getTotal());
        resultMap.put("current", result.getCurrent());
        resultMap.put("size", result.getSize());
        return resultMap;
    }
    
    @Override
    public boolean claimCoupon(Long userId, Long couponId) {
        // 简化实现：检查优惠券是否存在且可用
        Coupon coupon = this.getById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            return false;
        }
        
        // 增加领取数量
        if (coupon.getReceivedCount() == null) {
            coupon.setReceivedCount(0);
        }
        coupon.setReceivedCount(coupon.getReceivedCount() + 1);
        return this.updateById(coupon);
    }

    @Override
    public Page<Coupon> getCenterCoupons(String category) {
        Page<Coupon> page = new Page<>(1, 100);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        
        // 只显示启用的、在领券中心展示的优惠券
        wrapper.eq(Coupon::getStatus, 1);
        wrapper.eq(Coupon::getIsShown, 1);
        
        // 按分类筛选
        if (StringUtils.hasText(category)) {
            wrapper.eq(Coupon::getCouponCategory, category);
        }
        
        // 有效期内
        LocalDateTime now = DateTimeUtil.now();
        wrapper.le(Coupon::getStartTime, now);
        wrapper.ge(Coupon::getEndTime, now);
        
        // 按优先级和排序排序
        wrapper.orderByDesc(Coupon::getPriority);
        wrapper.orderByAsc(Coupon::getSortOrder);
        
        return this.page(page, wrapper);
    }

    @Override
    public boolean batchUpdateShow(List<Long> ids, Integer isShown) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        
        return this.lambdaUpdate()
                .in(Coupon::getId, ids)
                .set(Coupon::getIsShown, isShown)
                .update();
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总优惠券数
        long totalCount = this.count();
        stats.put("totalCount", totalCount);
        
        // 启用的优惠券数
        long enabledCount = this.lambdaQuery()
                .eq(Coupon::getStatus, 1)
                .count();
        stats.put("enabledCount", enabledCount);
        
        // 领券中心展示的优惠券数
        long shownCount = this.lambdaQuery()
                .eq(Coupon::getIsShown, 1)
                .count();
        stats.put("shownCount", shownCount);
        
        // 总领取数量
        List<Coupon> coupons = this.list();
        int totalReceived = coupons.stream()
                .mapToInt(c -> c.getReceivedCount() == null ? 0 : c.getReceivedCount())
                .sum();
        stats.put("totalReceived", totalReceived);
        
        // 总使用数量
        int totalUsed = coupons.stream()
                .mapToInt(c -> c.getUsedCount() == null ? 0 : c.getUsedCount())
                .sum();
        stats.put("totalUsed", totalUsed);
        
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCouponCascade(Long couponId) {
        // 1. 先删除用户已领取的优惠券记录
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getCouponId, couponId);
        userCouponMapper.delete(wrapper);
        
        // 2. 再删除优惠券本身
        return this.removeById(couponId);
    }

    @Override
    public List<Map<String, Object>> getCouponReceiveTrend(Integer days) {
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        // 获取最近N天的日期
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("MM/dd");
        
        // 查询每天的领取数量
        for (int i = days - 1; i >= 0; i--) {
            java.time.LocalDate date = today.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
            
            // 统计当天领取数量
            LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(UserCoupon::getReceiveTime, startOfDay)
                   .lt(UserCoupon::getReceiveTime, endOfDay);
            long count = userCouponMapper.selectCount(wrapper);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(formatter));
            dayData.put("count", count);
            result.add(dayData);
        }
        
        return result;
    }
}
