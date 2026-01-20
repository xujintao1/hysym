package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.mallmember.entity.Coupon;
import com.mallmember.entity.Shop;
import com.mallmember.entity.UserCoupon;
import com.mallmember.mapper.CouponMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.mapper.UserCouponMapper;
import com.mallmember.service.IUserCouponService;
import com.mallmember.vo.UserCouponVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户优惠券服务实现
 */
@Slf4j
@Service
public class UserCouponServiceImpl implements IUserCouponService {
    
    @Autowired
    private UserCouponMapper userCouponMapper;
    
    @Autowired
    private CouponMapper couponMapper;
    
    @Autowired
    private ShopMapper shopMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveCoupon(Long couponId, Long userId) {
        return receiveCoupon(couponId, userId, UserCoupon.SOURCE_RECEIVE);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveCoupon(Long couponId, Long userId, String source) {
        log.info("领取优惠券: couponId={}, userId={}, source={}", couponId, userId, source);
        
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券不存在或已失效");
        }
        
        // 检查优惠券是否在有效期内
        LocalDateTime now = DateTimeUtil.now();
        // 检查开始时间
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new RuntimeException("优惠券还未开始");
        }
        // 检查结束时间
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            throw new RuntimeException("优惠券已过期");
        }
        
        // 检查库存
        if (coupon.getReceivedCount() != null && coupon.getTotalCount() != null) {
            if (coupon.getReceivedCount() >= coupon.getTotalCount()) {
                throw new RuntimeException("优惠券已被领完");
            }
        }
        
        // 检查是否已领取（只统计从领券中心领取的，排除积分兑换）
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getCouponId, couponId)
               .and(w -> w
                   .isNull(UserCoupon::getSource)  // 旧数据source可能为空
                   .or()
                   .ne(UserCoupon::getSource, UserCoupon.SOURCE_EXCHANGE)  // 排除积分兑换
               );
        long count = userCouponMapper.selectCount(wrapper);
        
        Integer perLimit = coupon.getLimitPerUser() != null ? coupon.getLimitPerUser() : 1;
        if (count >= perLimit) {
            throw new RuntimeException("已达到领取上限");
        }
        
        // 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); // 未使用
        userCoupon.setReceiveTime(DateTimeUtil.now());
        
        // 计算过期时间
        LocalDateTime expireTime;
        if (coupon.getValidDays() != null && coupon.getValidDays() > 0) {
            // 使用相对有效期：领取时间 + validDays天
            expireTime = DateTimeUtil.now().plusDays(coupon.getValidDays());
        } else if (coupon.getEndTime() != null) {
            // 使用绝对有效期
            expireTime = coupon.getEndTime();
        } else {
            // 如果都没设置，默认30天后过期
            expireTime = DateTimeUtil.now().plusDays(30);
        }
        userCoupon.setExpireTime(expireTime);
        userCoupon.setSource(source != null ? source : UserCoupon.SOURCE_RECEIVE);
        
        userCouponMapper.insert(userCoupon);
        
        // 更新优惠券领取数量
        Integer receivedCount = coupon.getReceivedCount() != null ? coupon.getReceivedCount() : 0;
        coupon.setReceivedCount(receivedCount + 1);
        couponMapper.updateById(coupon);
        
        log.info("领取优惠券成功: userCouponId={}", userCoupon.getId());
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean grantCouponForExchange(Long couponId, Long userId) {
        log.info("积分兑换发放优惠券: couponId={}, userId={}", couponId, userId);
        
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券不存在或已失效");
        }
        
        // 只检查库存，不检查限领数量（积分兑换不受限领限制）
        if (coupon.getReceivedCount() != null && coupon.getTotalCount() != null) {
            if (coupon.getReceivedCount() >= coupon.getTotalCount()) {
                throw new RuntimeException("优惠券库存不足");
            }
        }
        
        // 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); // 未使用
        userCoupon.setReceiveTime(DateTimeUtil.now());
        
        // 计算过期时间
        LocalDateTime expireTime;
        if (coupon.getValidDays() != null && coupon.getValidDays() > 0) {
            expireTime = DateTimeUtil.now().plusDays(coupon.getValidDays());
        } else if (coupon.getEndTime() != null) {
            expireTime = coupon.getEndTime();
        } else {
            expireTime = DateTimeUtil.now().plusDays(30);
        }
        userCoupon.setExpireTime(expireTime);
        userCoupon.setSource(UserCoupon.SOURCE_EXCHANGE);
        
        userCouponMapper.insert(userCoupon);
        
        // 更新优惠券领取数量
        Integer receivedCount = coupon.getReceivedCount() != null ? coupon.getReceivedCount() : 0;
        coupon.setReceivedCount(receivedCount + 1);
        couponMapper.updateById(coupon);
        
        log.info("积分兑换发放优惠券成功: userCouponId={}", userCoupon.getId());
        return true;
    }

    @Override
    public List<UserCouponVO> getMyCoupons(Long userId, Integer status) {
        log.info("查询我的优惠券: userId={}, status={}", userId, status);
        
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getReceiveTime);
        
        List<UserCoupon> list = userCouponMapper.selectList(wrapper);
        // ✅ 过滤掉优惠券不存在的记录（防止显示null）
        return list.stream()
                .map(this::buildUserCouponVO)
                .filter(vo -> vo.getCouponName() != null)  // 如果coupon不存在，couponName会是null
                .collect(Collectors.toList());
    }

    @Override
    public List<UserCouponVO> getAvailableCoupons(Long userId, BigDecimal orderAmount, String shopIds) {
        log.info("查询可用优惠券: userId={}, orderAmount={}, shopIds={}", userId, orderAmount, shopIds);
        
        // 解析店铺ID列表
        List<Long> shopIdList = null;
        if (shopIds != null && !shopIds.trim().isEmpty()) {
            shopIdList = java.util.Arrays.stream(shopIds.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
        }
        
        // 先查询用户所有未使用的优惠券（用于调试）
        LambdaQueryWrapper<UserCoupon> debugWrapper = new LambdaQueryWrapper<>();
        debugWrapper.eq(UserCoupon::getUserId, userId).eq(UserCoupon::getStatus, 0);
        List<UserCoupon> allUserCoupons = userCouponMapper.selectList(debugWrapper);
        log.info("🔍 用户所有未使用优惠券数量: {}", allUserCoupons.size());
        for (UserCoupon uc : allUserCoupons) {
            Coupon c = couponMapper.selectById(uc.getCouponId());
            if (c != null) {
                log.info("🔍 优惠券详情: userCouponId={}, couponId={}, name={}, category={}, minAmount={}, couponStatus={}, expireTime={}", 
                        uc.getId(), uc.getCouponId(), c.getName(), c.getCouponCategory(), c.getMinAmount(), c.getStatus(), uc.getExpireTime());
            }
        }
        
        List<UserCoupon> list = userCouponMapper.selectAvailableCoupons(userId, orderAmount);
        log.info("📋 SQL查询到用户可用优惠券数量: {} (orderAmount={})", list.size(), orderAmount);
        
        // 构建VO并过滤
        final List<Long> finalShopIdList = shopIdList;
        List<UserCouponVO> result = list.stream()
                .map(this::buildUserCouponVO)
                .filter(vo -> vo.getCouponName() != null)
                .filter(vo -> {
                    // 获取优惠券详情
                    Coupon coupon = couponMapper.selectById(vo.getCouponId());
                    if (coupon == null) {
                        log.info("⚠️ 优惠券不存在被过滤: couponId={}", vo.getCouponId());
                        return false;
                    }
                    
                    log.info("🎫 检查优惠券: id={}, name={}, category={}, shopId={}", 
                            coupon.getId(), coupon.getName(), coupon.getCouponCategory(), coupon.getShopId());
                    
                    // ✅ 关键逻辑：根据优惠券类型判断是否可用
                    String category = coupon.getCouponCategory();
                    
                    // 通用券：全场可用
                    if ("UNIVERSAL".equals(category)) {
                        log.info("✅ 通用券可用: couponId={}", coupon.getId());
                        return true;
                    }
                    
                    // 店铺券：必须匹配订单中的店铺
                    if ("SHOP".equals(category) || coupon.getShopId() != null) {
                        if (finalShopIdList == null || finalShopIdList.isEmpty()) {
                            log.info("⚠️ 店铺券被过滤（订单无店铺信息）: couponId={}, shopId={}", 
                                    coupon.getId(), coupon.getShopId());
                            return false;
                        }
                        boolean match = finalShopIdList.contains(coupon.getShopId());
                        if (!match) {
                            log.info("⚠️ 店铺券被过滤（店铺不匹配）: couponId={}, couponShopId={}, orderShopIds={}", 
                                    coupon.getId(), coupon.getShopId(), finalShopIdList);
                        } else {
                            log.info("✅ 店铺券匹配成功: couponId={}", coupon.getId());
                        }
                        return match;
                    }
                    
                    // 品类券、品牌券：全场可用（后续可以加入商品品类/品牌匹配逻辑）
                    log.info("✅ 其他券（品类/品牌）可用: couponId={}, category={}", coupon.getId(), category);
                    return true;
                })
                .collect(Collectors.toList());
        
        log.info("📋 过滤后可用优惠券数量: {}", result.size());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean useCoupon(Long userCouponId, Long orderId) {
        log.info("使用优惠券: userCouponId={}, orderId={}", userCouponId, orderId);
        
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || userCoupon.getStatus() != 0) {
            throw new RuntimeException("优惠券不可用");
        }
        
        // 检查是否过期
        if (DateTimeUtil.now().isAfter(userCoupon.getExpireTime())) {
            userCoupon.setStatus(2); // 已过期
            userCouponMapper.updateById(userCoupon);
            throw new RuntimeException("优惠券已过期");
        }
        
        userCoupon.setStatus(1); // 已使用
        userCoupon.setUseTime(DateTimeUtil.now());
        userCoupon.setOrderId(orderId);
        userCouponMapper.updateById(userCoupon);
        
        // 更新优惠券使用数量
        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        if (coupon != null) {
            Integer usedCount = coupon.getUsedCount() != null ? coupon.getUsedCount() : 0;
            coupon.setUsedCount(usedCount + 1);
            couponMapper.updateById(coupon);
        }
        
        log.info("使用优惠券成功: userCouponId={}", userCouponId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnCoupon(Long orderId) {
        log.info("退还优惠券: orderId={}", orderId);
        
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getOrderId, orderId);
        UserCoupon userCoupon = userCouponMapper.selectOne(wrapper);
        
        if (userCoupon != null && userCoupon.getStatus() == 1) {
            // 检查是否还在有效期内
            if (DateTimeUtil.now().isBefore(userCoupon.getExpireTime())) {
                // 使用 UpdateWrapper 显式设置字段为 null
                // 因为 MyBatis Plus 的 updateById 默认不更新 null 值
                UpdateWrapper<UserCoupon> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", userCoupon.getId())
                             .set("status", 0)
                             .set("use_time", null)
                             .set("order_id", null);
                userCouponMapper.update(null, updateWrapper);
                
                // 更新优惠券使用数量
                Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
                if (coupon != null && coupon.getUsedCount() != null && coupon.getUsedCount() > 0) {
                    coupon.setUsedCount(coupon.getUsedCount() - 1);
                    couponMapper.updateById(coupon);
                }
                
                log.info("退还优惠券成功: userCouponId={}", userCoupon.getId());
            } else {
                log.info("优惠券已过期，不退还: userCouponId={}", userCoupon.getId());
            }
        }
        
        return true;
    }
    
    /**
     * 构建用户优惠券VO
     */
    private UserCouponVO buildUserCouponVO(UserCoupon userCoupon) {
        UserCouponVO vo = new UserCouponVO();
        BeanUtils.copyProperties(userCoupon, vo);
        
        // 获取优惠券信息
        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        if (coupon != null) {
            vo.setCouponName(coupon.getName());
            vo.setName(coupon.getName());  // ✅ 前端使用的name字段
            vo.setCouponType(coupon.getType());
            vo.setCouponCategory(coupon.getCouponCategory());
            vo.setAmount(coupon.getAmount());
            vo.setDiscountAmount(coupon.getAmount());
            vo.setMinAmount(coupon.getMinAmount());
            vo.setMaxDiscount(coupon.getAmount());
            vo.setDescription(coupon.getDescription());  // ✅ 优惠券描述
            vo.setStartTime(coupon.getStartTime());      // ✅ 开始时间
            vo.setEndTime(coupon.getEndTime());          // ✅ 结束时间
            
            // ✅ 添加店铺名、品牌名、品类名等字段，用于前端显示
            vo.setShopId(coupon.getShopId());
            vo.setShopName(coupon.getShopName());
            vo.setBrandName(coupon.getBrandName());
            vo.setCategoryName(coupon.getCategoryName());
            
            // ✅ 查询店铺地址（店铺券）
            if (coupon.getShopId() != null) {
                Shop shop = shopMapper.selectById(coupon.getShopId());
                if (shop != null) {
                    vo.setShopAddress(shop.getAddress());
                }
            }
        }
        
        // 设置状态文本
        vo.setStatusText(getStatusText(userCoupon.getStatus()));
        
        // 检查是否可用
        LocalDateTime now = DateTimeUtil.now();
        if (userCoupon.getStatus() == 0 && now.isBefore(userCoupon.getExpireTime())) {
            vo.setCanUse(true);
        } else {
            vo.setCanUse(false);
            if (userCoupon.getStatus() == 1) {
                vo.setUnusableReason("已使用");
            } else if (userCoupon.getStatus() == 2 || now.isAfter(userCoupon.getExpireTime())) {
                vo.setUnusableReason("已过期");
            }
        }
        
        return vo;
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        switch (status) {
            case 0: return "未使用";
            case 1: return "已使用";
            case 2: return "已过期";
            default: return "未知";
        }
    }

    @Override
    public boolean canRefundCoupon(Long couponId, Long userId) {
        // 查找用户的该优惠券，检查是否未使用
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getCouponId, couponId)
               .eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getStatus, 0);  // 未使用状态
        UserCoupon userCoupon = userCouponMapper.selectOne(wrapper);
        return userCoupon != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserCouponByCouponIdAndUserId(Long couponId, Long userId) {
        log.info("删除用户优惠券（退款）: couponId={}, userId={}", couponId, userId);
        
        // 删除用户的该优惠券（只删除未使用的）
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getCouponId, couponId)
               .eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getStatus, 0);  // 只删除未使用的
        userCouponMapper.delete(wrapper);
        
        // 恢复优惠券库存
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon != null && coupon.getReceivedCount() != null && coupon.getReceivedCount() > 0) {
            coupon.setReceivedCount(coupon.getReceivedCount() - 1);
            couponMapper.updateById(coupon);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidateCouponForRefund(Long couponId, Long userId) {
        log.info("标记优惠券为已作废（退款）: couponId={}, userId={}", couponId, userId);
        
        // 查找用户的该优惠券（未使用状态）
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getCouponId, couponId)
               .eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getStatus, 0);  // 未使用状态
        UserCoupon userCoupon = userCouponMapper.selectOne(wrapper);
        
        if (userCoupon != null) {
            // 标记为已作废（状态3表示已作废/已退回）
            userCoupon.setStatus(3);
            userCoupon.setSource("REFUNDED");  // 标记来源为退款
            userCouponMapper.updateById(userCoupon);
            
            // 恢复优惠券库存
            Coupon coupon = couponMapper.selectById(couponId);
            if (coupon != null && coupon.getReceivedCount() != null && coupon.getReceivedCount() > 0) {
                coupon.setReceivedCount(coupon.getReceivedCount() - 1);
                couponMapper.updateById(coupon);
            }
        }
    }
    
    @Override
    public java.util.Map<Long, Integer> getCenterReceivedCount(Long userId) {
        log.info("查询领券中心已领取计数: userId={}", userId);
        
        // 查询用户所有优惠券，排除积分兑换来源的
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId)
               .and(w -> w
                   .isNull(UserCoupon::getSource)  // 旧数据source可能为空
                   .or()
                   .ne(UserCoupon::getSource, UserCoupon.SOURCE_EXCHANGE)  // 排除积分兑换
               );
        
        List<UserCoupon> list = userCouponMapper.selectList(wrapper);
        
        // 统计每个couponId的领取次数
        java.util.Map<Long, Integer> countMap = new java.util.HashMap<>();
        for (UserCoupon uc : list) {
            Long couponId = uc.getCouponId();
            countMap.put(couponId, countMap.getOrDefault(couponId, 0) + 1);
        }
        
        log.info("领券中心已领取计数: {}", countMap);
        return countMap;
    }
}
