package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.UserCoupon;
import com.mallmember.entity.Order;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.UserCouponMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.mapper.MerchantStaffMapper;
import com.mallmember.mapper.CouponMapper;
import com.mallmember.mapper.GoodPriceMapper;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.ActivitySignupRecordMapper;
import com.mallmember.mapper.PointsExchangeRecordMapper;
import com.mallmember.entity.MerchantStaff;
import com.mallmember.entity.ActivitySignupRecord;
import com.mallmember.entity.PointsExchangeRecord;
import com.mallmember.entity.Coupon;
import com.mallmember.entity.GoodPrice;
import com.mallmember.entity.Product;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.mallmember.service.MemberUserService;
import com.mallmember.vo.UserAssetsVO;
import com.mallmember.vo.OrderStatusCountVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.hutool.core.util.StrUtil;

import java.math.BigDecimal;
import com.mallmember.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 会员用户服务实现类
 */
@Slf4j
@Service
public class MemberUserServiceImpl extends ServiceImpl<MemberUserMapper, MemberUser> implements MemberUserService {

    @Autowired
    private UserCouponMapper userCouponMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    @Autowired
    private ShopMapper shopMapper;
    
    @Autowired
    private MerchantStaffMapper merchantStaffMapper;
    
    @Autowired
    private CouponMapper couponMapper;
    
    @Autowired
    private GoodPriceMapper goodPriceMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private ActivitySignupRecordMapper activitySignupRecordMapper;
    
    @Autowired
    private PointsExchangeRecordMapper pointsExchangeRecordMapper;

    @Override
    public com.mallmember.vo.MemberStatisticsVO getStatistics() {
        com.mallmember.vo.MemberStatisticsVO statistics = new com.mallmember.vo.MemberStatisticsVO();
        
        // 会员总数（排除已注销用户 status=-1）
        QueryWrapper<MemberUser> totalWrapper = new QueryWrapper<>();
        totalWrapper.ne("status", -1);  // 排除已注销
        statistics.setTotalCount(this.count(totalWrapper));
        
        // 正常会员数
        QueryWrapper<MemberUser> normalWrapper = new QueryWrapper<>();
        normalWrapper.eq("status", 1);
        statistics.setNormalCount(this.count(normalWrapper));
        
        // 禁用会员数
        QueryWrapper<MemberUser> disabledWrapper = new QueryWrapper<>();
        disabledWrapper.eq("status", 0);
        statistics.setDisabledCount(this.count(disabledWrapper));
        
        // 微信绑定数（排除已注销）
        QueryWrapper<MemberUser> wechatWrapper = new QueryWrapper<>();
        wechatWrapper.isNotNull("openid")
                     .ne("status", -1);  // 排除已注销
        statistics.setWechatCount(this.count(wechatWrapper));
        
        // 持卡会员数（排除已注销）
        QueryWrapper<MemberUser> cardWrapper = new QueryWrapper<>();
        cardWrapper.eq("has_card", 1)
                   .ne("status", -1);  // 排除已注销
        statistics.setCardHolderCount(this.count(cardWrapper));
        
        // 非会员数（排除已注销）
        QueryWrapper<MemberUser> nonMemberWrapper = new QueryWrapper<>();
        nonMemberWrapper.eq("has_card", 0)
                        .ne("status", -1);  // 排除已注销
        statistics.setNonMemberCount(this.count(nonMemberWrapper));
        
        return statistics;
    }

    @Override
    public Page<MemberUser> getPageList(int current, int size, String nickname, String phone, Integer status, String userType, Integer hasCard) {
        Page<MemberUser> page = new Page<>(current, size);
        QueryWrapper<MemberUser> wrapper = new QueryWrapper<>();
        
        if (StrUtil.isNotBlank(nickname)) {
            wrapper.like("nickname", nickname);
        }
        if (StrUtil.isNotBlank(phone)) {
            wrapper.like("phone", phone);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        // 根据 hasCard 过滤会员状态
        if (hasCard != null) {
            wrapper.eq("has_card", hasCard);
        }
        
        // 根据用户类型过滤
        if ("normal".equals(userType)) {
            // 普通用户：shop_id 为空
            wrapper.isNull("shop_id");
        } else if ("merchant".equals(userType)) {
            // ✅ 修复：商户用户只显示店主（不显示员工）
            // 店主是shop表中owner_user_id对应的用户
            // 使用子查询：shop_id IN (SELECT id FROM shop WHERE owner_user_id = member_user.id AND deleted = 0)
            wrapper.isNotNull("shop_id")
                   .inSql("id", "SELECT owner_user_id FROM shop WHERE deleted = 0 AND owner_user_id IS NOT NULL");
        }
        
        wrapper.orderByDesc("create_time");
        Page<MemberUser> result = this.page(page, wrapper);
        
        // 为每个会员查询会员卡余额和店铺信息
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            for (MemberUser user : result.getRecords()) {
                // 查询会员卡余额
                LambdaQueryWrapper<MemberCard> cardWrapper = new LambdaQueryWrapper<>();
                cardWrapper.eq(MemberCard::getUserId, user.getId())
                           .eq(MemberCard::getStatus, 1); // 正常状态
                MemberCard card = memberCardMapper.selectOne(cardWrapper);
                
                // 设置余额（如果有会员卡，使用会员卡余额；否则为0）
                if (card != null && card.getBalance() != null) {
                    user.setBalance(card.getBalance());
                } else {
                    user.setBalance(BigDecimal.ZERO);
                }
                
                // 如果是商户用户，查询关联的店铺信息
                if (user.getShopId() != null) {
                    Shop shop = shopMapper.selectById(user.getShopId());
                    user.setShopInfo(shop);
                }
            }
        }
        
        return result;
    }

    @Override
    public MemberUser getByOpenid(String openid) {
        QueryWrapper<MemberUser> wrapper = new QueryWrapper<>();
        wrapper.eq("openid", openid);
        return this.getOne(wrapper);
    }

    @Override
    public boolean updatePoints(Long userId, Integer points) {
        MemberUser user = this.getById(userId);
        if (user != null) {
            user.setPoints(user.getPoints() + points);
            return this.updateById(user);
        }
        return false;
    }

    @Override
    public boolean updateBalance(Long userId, BigDecimal amount) {
        MemberUser user = this.getById(userId);
        if (user != null) {
            user.setBalance(user.getBalance().add(amount));
            return this.updateById(user);
        }
        return false;
    }

    @Override
    public UserAssetsVO getUserAssets(Long userId) {
        MemberUser user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        UserAssetsVO assets = new UserAssetsVO();
        assets.setBalance(user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO);
        assets.setPoints(user.getPoints() != null ? user.getPoints() : 0);
        assets.setTotalConsumption(user.getTotalConsumption() != null ? user.getTotalConsumption() : BigDecimal.ZERO);
        
        // 查询优惠券数量
        Long couponCountLong = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 1) // 未使用
                .gt(UserCoupon::getExpireTime, DateTimeUtil.now())
        );
        assets.setCouponCount(couponCountLong != null ? couponCountLong.intValue() : 0);
        
        // TODO: 小金库和消费金功能后续补充
        assets.setWarehouse(BigDecimal.ZERO);
        assets.setConsumptionAmount(BigDecimal.ZERO);
        
        return assets;
    }

    @Override
    public OrderStatusCountVO getOrderStatusCount(Long userId) {
        OrderStatusCountVO count = new OrderStatusCountVO();
        
        // ========== 待付款：只有订单 ==========
        Long pendingCount = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderStatus, 1) // 待付款
        );
        count.setPending(pendingCount != null ? pendingCount.intValue() : 0);
        
        // shipped暂不使用
        count.setShipped(0);
        
        // ========== 待核销：订单+优惠券+活动+积分兑换 ==========
        // 1. 订单（待提货）
        Long orderPickupCount = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderStatus, 2)
        );
        // 2. 优惠券（未使用，排除积分兑换来源）
        Long couponPickupCount = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
                .and(w -> w.isNull(UserCoupon::getSource).or().ne(UserCoupon::getSource, "EXCHANGE"))
        );
        // 3. 活动（已通过且未核销）
        Long activityPickupCount = activitySignupRecordMapper.selectCount(
            new LambdaQueryWrapper<ActivitySignupRecord>()
                .eq(ActivitySignupRecord::getUserId, userId)
                .eq(ActivitySignupRecord::getSignupStatus, "approved")
                .eq(ActivitySignupRecord::getIsCheckedIn, false)
        );
        // 4. 积分兑换（处理中且未核销）
        Long pointsPickupCount = pointsExchangeRecordMapper.selectCount(
            new LambdaQueryWrapper<PointsExchangeRecord>()
                .eq(PointsExchangeRecord::getUserId, userId)
                .eq(PointsExchangeRecord::getStatus, 0)
                .and(w -> w.isNull(PointsExchangeRecord::getCodeStatus).or().eq(PointsExchangeRecord::getCodeStatus, 0))
        );
        int pickupTotal = (orderPickupCount != null ? orderPickupCount.intValue() : 0)
                + (couponPickupCount != null ? couponPickupCount.intValue() : 0)
                + (activityPickupCount != null ? activityPickupCount.intValue() : 0)
                + (pointsPickupCount != null ? pointsPickupCount.intValue() : 0);
        count.setPickup(pickupTotal);
        
        // ========== 已完成：订单+优惠券+活动+积分兑换 ==========
        // 1. 订单（已完成）
        Long orderCompletedCount = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderStatus, 4)
        );
        // 2. 优惠券（已使用）
        Long couponCompletedCount = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 1)
        );
        // 3. 活动（已核销）
        Long activityCompletedCount = activitySignupRecordMapper.selectCount(
            new LambdaQueryWrapper<ActivitySignupRecord>()
                .eq(ActivitySignupRecord::getUserId, userId)
                .eq(ActivitySignupRecord::getIsCheckedIn, true)
        );
        // 4. 积分兑换（已完成或已核销）
        Long pointsCompletedCount = pointsExchangeRecordMapper.selectCount(
            new LambdaQueryWrapper<PointsExchangeRecord>()
                .eq(PointsExchangeRecord::getUserId, userId)
                .and(w -> w.eq(PointsExchangeRecord::getStatus, 2).or().eq(PointsExchangeRecord::getCodeStatus, 1))
        );
        int completedTotal = (orderCompletedCount != null ? orderCompletedCount.intValue() : 0)
                + (couponCompletedCount != null ? couponCompletedCount.intValue() : 0)
                + (activityCompletedCount != null ? activityCompletedCount.intValue() : 0)
                + (pointsCompletedCount != null ? pointsCompletedCount.intValue() : 0);
        count.setCompleted(completedTotal);
        
        // ========== 退款/售后：订单+积分兑换 ==========
        // 1. 订单（已取消、退款中、已退款）
        Long orderRefundCount = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .in(Order::getOrderStatus, 5, 6, 7)
        );
        // 2. 积分兑换（已取消或已退回）
        Long pointsRefundCount = pointsExchangeRecordMapper.selectCount(
            new LambdaQueryWrapper<PointsExchangeRecord>()
                .eq(PointsExchangeRecord::getUserId, userId)
                .in(PointsExchangeRecord::getStatus, 3, 4)
        );
        int refundTotal = (orderRefundCount != null ? orderRefundCount.intValue() : 0)
                + (pointsRefundCount != null ? pointsRefundCount.intValue() : 0);
        count.setRefund(refundTotal);
        
        return count;
    }
    
    @Override
    public java.util.Map<String, Object> getMemberStatistics(Long userId) {
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();
        
        // 查询已完成订单（status=4）用于计算消费金额和平均客单价
        LambdaQueryWrapper<Order> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(Order::getUserId, userId)
                       .eq(Order::getOrderStatus, 4); // 已完成
        java.util.List<Order> completedOrders = orderMapper.selectList(completedWrapper);
        int completedOrderCount = completedOrders.size();
        
        BigDecimal totalConsume = BigDecimal.ZERO;
        for (Order order : completedOrders) {
            if (order.getActualAmount() != null) {
                totalConsume = totalConsume.add(order.getActualAmount());
            }
        }
        
        // 查询所有订单数量（用于展示）
        LambdaQueryWrapper<Order> allOrdersWrapper = new LambdaQueryWrapper<>();
        allOrdersWrapper.eq(Order::getUserId, userId);
        Long totalOrders = orderMapper.selectCount(allOrdersWrapper);
        
        // 计算平均客单价（只计算已完成订单）
        BigDecimal avgOrderAmount = BigDecimal.ZERO;
        if (completedOrderCount > 0 && totalConsume.compareTo(BigDecimal.ZERO) > 0) {
            avgOrderAmount = totalConsume.divide(
                BigDecimal.valueOf(completedOrderCount), 
                2, 
                java.math.RoundingMode.HALF_UP
            );
        }
        
        statistics.put("totalConsume", totalConsume);
        statistics.put("orderCount", totalOrders);
        statistics.put("completedOrderCount", completedOrderCount);
        statistics.put("avgOrderAmount", avgOrderAmount);
        
        // 查询用户信息（积分）
        MemberUser user = this.getById(userId);
        if (user != null) {
            statistics.put("points", user.getPoints() != null ? user.getPoints() : 0);
        } else {
            statistics.put("points", 0);
        }
        
        // 查询会员卡余额
        LambdaQueryWrapper<MemberCard> cardWrapper = new LambdaQueryWrapper<>();
        cardWrapper.eq(MemberCard::getUserId, userId)
                   .eq(MemberCard::getStatus, 1); // 正常状态
        MemberCard card = memberCardMapper.selectOne(cardWrapper);
        if (card != null && card.getBalance() != null) {
            statistics.put("balance", card.getBalance());
        } else {
            statistics.put("balance", BigDecimal.ZERO);
        }
        
        return statistics;
    }
    
    @Override
    public java.util.Map<String, Object> getMerchantStatistics() {
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();
        
        // 商户总数（shop_id不为空）
        QueryWrapper<MemberUser> totalWrapper = new QueryWrapper<>();
        totalWrapper.isNotNull("shop_id");
        long totalCount = this.count(totalWrapper);
        statistics.put("totalCount", totalCount);
        
        // 正常商户数
        QueryWrapper<MemberUser> normalWrapper = new QueryWrapper<>();
        normalWrapper.isNotNull("shop_id").eq("status", 1);
        long normalCount = this.count(normalWrapper);
        statistics.put("normalCount", normalCount);
        
        // 禁用商户数
        QueryWrapper<MemberUser> disabledWrapper = new QueryWrapper<>();
        disabledWrapper.isNotNull("shop_id").eq("status", 0);
        long disabledCount = this.count(disabledWrapper);
        statistics.put("disabledCount", disabledCount);
        
        // 微信绑定数
        QueryWrapper<MemberUser> wechatWrapper = new QueryWrapper<>();
        wechatWrapper.isNotNull("shop_id").isNotNull("openid");
        long wechatCount = this.count(wechatWrapper);
        statistics.put("wechatCount", wechatCount);
        
        return statistics;
    }
    
    @Override
    public boolean updateMemberWithShop(MemberUser memberUser) {
        // 更新用户信息
        boolean result = this.updateById(memberUser);
        
        // 如果用户是商户且修改了status，同步修改店铺状态和员工状态
        if (result && memberUser.getShopId() != null && memberUser.getStatus() != null) {
            Long shopId = memberUser.getShopId();
            
            // 1. 同步店铺状态
            Shop shop = shopMapper.selectById(shopId);
            if (shop != null) {
                // 同步店铺状态：用户禁用则店铺停业，用户启用则店铺营业
                shop.setStatus(memberUser.getStatus());
                shop.setUpdateTime(DateTimeUtil.now());
                shopMapper.updateById(shop);
                log.info("同步修改店铺状态: shopId={}, status={}", shop.getId(), memberUser.getStatus());
            }
            
            // 2. 同步员工状态
            // 注意：只同步当前活跃的员工，不恢复历史被解除的员工
            UpdateWrapper<MerchantStaff> staffWrapper = new UpdateWrapper<>();
            staffWrapper.eq("shop_id", shopId);
            
            if (memberUser.getStatus() == 0) {
                // 禁用：只禁用当前活跃的员工（status=1的）
                staffWrapper.eq("status", 1)
                           .set("status", 0);
                
                // 3. 禁用时：下架该店铺的所有商品
                UpdateWrapper<Product> productWrapper = new UpdateWrapper<>();
                productWrapper.eq("shop_id", shopId)
                             .eq("status", 1)  // 只处理上架的
                             .set("status", 0);  // 设为下架
                int productsUpdated = productMapper.update(null, productWrapper);
                log.info("禁用商户 - 下架商品: shopId={}, count={}", shopId, productsUpdated);
                
                // 4. 禁用时：停用该店铺的所有优惠券
                UpdateWrapper<Coupon> couponWrapper = new UpdateWrapper<>();
                couponWrapper.eq("shop_id", shopId)
                            .eq("status", 1)  // 只处理启用的
                            .set("status", 0);  // 设为停用
                int couponsUpdated = couponMapper.update(null, couponWrapper);
                log.info("禁用商户 - 停用优惠券: shopId={}, count={}", shopId, couponsUpdated);
                
                // 5. 禁用时：停用该店铺的所有中恒好价
                UpdateWrapper<GoodPrice> goodPriceWrapper = new UpdateWrapper<>();
                goodPriceWrapper.eq("shop_id", shopId)
                               .eq("status", 1)  // 只处理上架的
                               .set("status", 0);  // 设为下架
                int goodPricesUpdated = goodPriceMapper.update(null, goodPriceWrapper);
                log.info("禁用商户 - 停用中恒好价: shopId={}, count={}", shopId, goodPricesUpdated);
                
            } else {
                // 启用：注意这里不能恢复所有员工，否则会恢复历史被解除的
                // 只恢复最近被禁用的员工（通过检查用户的shop_id来确认）
                // 方案：只恢复 user表中shop_id=当前店铺 的员工
                staffWrapper.set("status", 1)
                           .inSql("user_id", 
                               "SELECT id FROM member_user WHERE shop_id = " + shopId);
                // 注意：启用商户时，商品/优惠券/中恒好价不会自动恢复，需要商户手动上架
                log.info("启用商户 - 商品/优惠券/中恒好价需要商户手动上架: shopId={}", shopId);
            }
            int staffUpdated = merchantStaffMapper.update(null, staffWrapper);
            log.info("同步修改员工状态: shopId={}, status={}, count={}", shopId, memberUser.getStatus(), staffUpdated);
        }
        
        return result;
    }
}
