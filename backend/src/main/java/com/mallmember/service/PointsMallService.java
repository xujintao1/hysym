package com.mallmember.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 积分商城服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsMallService {

    private final PointsProductMapper productMapper;
    private final PointsExchangeRecordMapper exchangeRecordMapper;
    private final PointsService pointsService;
    private final IUserCouponService userCouponService;
    private final UserMapper userMapper;
    private final CouponMapper couponMapper;

    // ==================== 商品管理 ====================

    /**
     * 获取商品列表（后台管理）
     */
    public Page<PointsProduct> getProductPage(int page, int size, String category, Integer status, String keyword) {
        Page<PointsProduct> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PointsProduct> wrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(PointsProduct::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(PointsProduct::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PointsProduct::getName, keyword);
        }
        
        wrapper.orderByDesc(PointsProduct::getSortOrder)
               .orderByDesc(PointsProduct::getCreatedAt);
        
        Page<PointsProduct> result = productMapper.selectPage(pageParam, wrapper);
        // 填充优惠券实时库存
        result.getRecords().forEach(this::fillCouponRemainingStock);
        return result;
    }

    /**
     * 获取上架商品列表（小程序端）
     */
    public List<PointsProduct> getAvailableProducts(String category) {
        LambdaQueryWrapper<PointsProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsProduct::getStatus, PointsProduct.STATUS_ON);
        
        if (category != null && !category.isEmpty() && !"ALL".equals(category)) {
            wrapper.eq(PointsProduct::getCategory, category);
        }
        
        // 检查时间范围
        LocalDateTime now = DateTimeUtil.now();
        wrapper.and(w -> w
            .isNull(PointsProduct::getStartTime)
            .or()
            .le(PointsProduct::getStartTime, now)
        );
        wrapper.and(w -> w
            .isNull(PointsProduct::getEndTime)
            .or()
            .ge(PointsProduct::getEndTime, now)
        );
        
        wrapper.orderByDesc(PointsProduct::getSortOrder)
               .orderByDesc(PointsProduct::getCreatedAt);
        
        List<PointsProduct> products = productMapper.selectList(wrapper);
        // 填充优惠券实时库存
        products.forEach(this::fillCouponRemainingStock);
        return products;
    }

    /**
     * 获取商品详情
     */
    public PointsProduct getProductById(Long id) {
        PointsProduct product = productMapper.selectById(id);
        if (product != null) {
            fillCouponRemainingStock(product);
        }
        return product;
    }
    
    /**
     * 填充优惠券实时剩余库存
     */
    private void fillCouponRemainingStock(PointsProduct product) {
        log.info("fillCouponRemainingStock: category={}, couponId={}", product.getCategory(), product.getCouponId());
        if (PointsProduct.CATEGORY_COUPON.equals(product.getCategory()) && product.getCouponId() != null) {
            Coupon coupon = couponMapper.selectById(product.getCouponId());
            if (coupon != null) {
                int total = coupon.getTotalCount() != null ? coupon.getTotalCount() : 0;
                int received = coupon.getReceivedCount() != null ? coupon.getReceivedCount() : 0;
                int remaining = total - received;
                product.setCouponRemainingStock(remaining);
                log.info("设置优惠券剩余库存: couponId={}, total={}, received={}, remaining={}", 
                        product.getCouponId(), total, received, remaining);
            } else {
                log.warn("优惠券不存在: couponId={}", product.getCouponId());
            }
        }
    }

    /**
     * 创建商品
     */
    public PointsProduct createProduct(PointsProduct product) {
        product.setExchangedCount(0);
        product.setCreatedAt(DateTimeUtil.now());
        product.setUpdatedAt(DateTimeUtil.now());
        productMapper.insert(product);
        log.info("创建积分商品: id={}, name={}", product.getId(), product.getName());
        return product;
    }

    /**
     * 更新商品
     */
    public void updateProduct(PointsProduct product) {
        product.setUpdatedAt(DateTimeUtil.now());
        productMapper.updateById(product);
        log.info("更新积分商品: id={}", product.getId());
    }

    /**
     * 删除商品
     */
    public void deleteProduct(Long id) {
        productMapper.deleteById(id);
        log.info("删除积分商品: id={}", id);
    }

    /**
     * 上架/下架商品
     */
    public void updateProductStatus(Long id, Integer status) {
        PointsProduct product = productMapper.selectById(id);
        if (product != null) {
            product.setStatus(status);
            product.setUpdatedAt(DateTimeUtil.now());
            productMapper.updateById(product);
            log.info("更新商品状态: id={}, status={}", id, status);
        }
    }

    // ==================== 积分兑换 ====================

    /**
     * 兑换商品
     */
    @Transactional(rollbackFor = Exception.class)
    public PointsExchangeRecord exchangeProduct(Long userId, Long productId, Integer quantity,
                                                 String receiverName, String receiverPhone, String receiverAddress) {
        // 1. 检查商品
        PointsProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getStatus() != PointsProduct.STATUS_ON) {
            throw new RuntimeException("商品已下架");
        }
        
        // 2. 检查库存
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }
        
        // 2.1 如果是优惠券类型，额外检查优惠券库存
        if (PointsProduct.CATEGORY_COUPON.equals(product.getCategory()) && product.getCouponId() != null) {
            Coupon coupon = couponMapper.selectById(product.getCouponId());
            if (coupon == null || coupon.getStatus() != 1) {
                throw new RuntimeException("关联优惠券不存在或已下架");
            }
            int couponStock = (coupon.getTotalCount() != null ? coupon.getTotalCount() : 0) 
                            - (coupon.getReceivedCount() != null ? coupon.getReceivedCount() : 0);
            if (couponStock < quantity) {
                throw new RuntimeException("优惠券库存不足");
            }
        }
        
        // 3. 检查时间范围
        LocalDateTime now = DateTimeUtil.now();
        if (product.getStartTime() != null && now.isBefore(product.getStartTime())) {
            throw new RuntimeException("兑换活动尚未开始");
        }
        if (product.getEndTime() != null && now.isAfter(product.getEndTime())) {
            throw new RuntimeException("兑换活动已结束");
        }
        
        // 4. 检查限兑数量
        if (product.getLimitPerUser() != null && product.getLimitPerUser() > 0) {
            Integer userExchanged = exchangeRecordMapper.countUserExchanged(userId, productId);
            if (userExchanged + quantity > product.getLimitPerUser()) {
                throw new RuntimeException("已达到该商品的限兑数量");
            }
        }
        
        // 5. 计算所需积分
        int totalPoints = product.getPointsPrice() * quantity;
        
        // 6. 检查并扣减积分
        int userPoints = pointsService.getPointsBalance(userId);
        if (userPoints < totalPoints) {
            throw new RuntimeException("积分不足，需要" + totalPoints + "积分，当前仅有" + userPoints + "积分");
        }
        
        // 扣减积分
        pointsService.deductPoints(userId, Integer.valueOf(totalPoints), "EXCHANGE", "积分兑换：" + product.getName());
        
        // 7. 扣减库存，增加兑换数
        product.setStock(product.getStock() - quantity);
        product.setExchangedCount(product.getExchangedCount() + quantity);
        product.setUpdatedAt(DateTimeUtil.now());
        productMapper.updateById(product);
        
        // 8. 创建兑换记录
        PointsExchangeRecord record = new PointsExchangeRecord();
        record.setExchangeNo(generateExchangeNo());
        record.setUserId(userId);
        record.setProductId(productId);
        record.setProductName(product.getName());
        
        // 商品图片：优先使用积分商品图片，如果为空且是优惠券类型则使用优惠券封面图
        String productImage = product.getImage();
        if ((productImage == null || productImage.isEmpty()) && product.getCouponId() != null) {
            Coupon coupon = couponMapper.selectById(product.getCouponId());
            if (coupon != null && coupon.getCoverImage() != null) {
                productImage = coupon.getCoverImage();
            }
        }
        record.setProductImage(productImage);
        
        record.setPointsCost(totalPoints);
        record.setQuantity(quantity);
        record.setReceiverName(receiverName);
        record.setReceiverPhone(receiverPhone);
        record.setReceiverAddress(receiverAddress);
        record.setCreatedAt(DateTimeUtil.now());
        record.setUpdatedAt(DateTimeUtil.now());
        
        // 9. 处理虚拟商品（优惠券自动发放）
        if (PointsProduct.CATEGORY_COUPON.equals(product.getCategory()) && product.getCouponId() != null) {
            // 使用积分兑换专用方法，不检查限领数量（用积分购买不受领取限制）
            userCouponService.grantCouponForExchange(product.getCouponId(), userId);
            record.setCouponId(product.getCouponId());
            record.setStatus(PointsExchangeRecord.STATUS_COMPLETED);
            record.setRemark("优惠券已自动发放至卡包");
            log.info("优惠券自动发放成功: userId={}, couponId={}", userId, product.getCouponId());
        } else if (PointsProduct.CATEGORY_VIRTUAL.equals(product.getCategory())) {
            // 其他虚拟商品自动完成
            record.setStatus(PointsExchangeRecord.STATUS_COMPLETED);
            record.setRemark("虚拟商品已发放");
        } else if (PointsProduct.CATEGORY_GIFT.equals(product.getCategory())) {
            // 礼品类：生成兑换码，待核销
            String exchangeCode = generateExchangeCode();
            record.setExchangeCode(exchangeCode);
            record.setCodeStatus(0);  // 未核销
            record.setStatus(PointsExchangeRecord.STATUS_PENDING);
            record.setRemark("请凭兑换码到服务台领取");
            log.info("礼品兑换码生成: userId={}, productId={}, code={}", userId, productId, exchangeCode);
        } else {
            // 其他类型默认完成
            record.setStatus(PointsExchangeRecord.STATUS_COMPLETED);
            record.setRemark("兑换成功");
        }
        
        exchangeRecordMapper.insert(record);
        
        log.info("积分兑换成功: userId={}, productId={}, points={}, exchangeNo={}", 
                userId, productId, totalPoints, record.getExchangeNo());
        
        return record;
    }

    /**
     * 获取用户兑换记录
     * @param status 支持单个状态或多状态如"3,4"
     */
    public Page<PointsExchangeRecord> getUserExchangeRecords(Long userId, int page, int size, String status) {
        Page<PointsExchangeRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsExchangeRecord::getUserId, userId);
        
        if (status != null && !status.isEmpty()) {
            if (status.contains(",")) {
                // 多状态查询，如"3,4"
                String[] statuses = status.split(",");
                wrapper.in(PointsExchangeRecord::getStatus, 
                    java.util.Arrays.stream(statuses)
                        .map(Integer::parseInt)
                        .toArray());
            } else {
                // 单状态查询
                wrapper.eq(PointsExchangeRecord::getStatus, Integer.parseInt(status));
            }
        }
        
        wrapper.orderByDesc(PointsExchangeRecord::getCreatedAt);
        
        return exchangeRecordMapper.selectPage(pageParam, wrapper);
    }

    /**
     * 获取所有兑换记录（后台管理）
     */
    public Page<PointsExchangeRecord> getAllExchangeRecords(int page, int size, Integer status, String keyword) {
        Page<PointsExchangeRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(PointsExchangeRecord::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                .like(PointsExchangeRecord::getExchangeNo, keyword)
                .or()
                .like(PointsExchangeRecord::getProductName, keyword)
                .or()
                .like(PointsExchangeRecord::getReceiverName, keyword)
            );
        }
        
        wrapper.orderByDesc(PointsExchangeRecord::getCreatedAt);
        
        return exchangeRecordMapper.selectPage(pageParam, wrapper);
    }

    /**
     * 发货
     */
    public void shipExchange(Long recordId, String logisticsCompany, String logisticsNo) {
        PointsExchangeRecord record = exchangeRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("兑换记录不存在");
        }
        if (record.getStatus() != PointsExchangeRecord.STATUS_PENDING) {
            throw new RuntimeException("当前状态不允许发货");
        }
        
        record.setStatus(PointsExchangeRecord.STATUS_SHIPPED);
        record.setLogisticsCompany(logisticsCompany);
        record.setLogisticsNo(logisticsNo);
        record.setUpdatedAt(DateTimeUtil.now());
        exchangeRecordMapper.updateById(record);
        
        log.info("兑换订单发货: recordId={}, logistics={}/{}", recordId, logisticsCompany, logisticsNo);
    }

    /**
     * 确认收货
     */
    public void confirmReceive(Long recordId, Long userId) {
        PointsExchangeRecord record = exchangeRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("兑换记录不存在");
        }
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if (record.getStatus() != PointsExchangeRecord.STATUS_SHIPPED) {
            throw new RuntimeException("当前状态不允许确认收货");
        }
        
        record.setStatus(PointsExchangeRecord.STATUS_COMPLETED);
        record.setUpdatedAt(DateTimeUtil.now());
        exchangeRecordMapper.updateById(record);
        
        log.info("兑换订单确认收货: recordId={}, userId={}", recordId, userId);
    }

    /**
     * 取消兑换（退还积分）- 管理员
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelExchange(Long recordId, String reason) {
        PointsExchangeRecord record = exchangeRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("兑换记录不存在");
        }
        if (record.getStatus() == PointsExchangeRecord.STATUS_CANCELLED) {
            throw new RuntimeException("订单已取消");
        }
        
        // 如果是优惠券类型，需要删除已发放的优惠券
        if (record.getCouponId() != null) {
            userCouponService.deleteUserCouponByCouponIdAndUserId(record.getCouponId(), record.getUserId());
        }
        
        // 退还积分
        pointsService.addPoints(record.getUserId(), record.getPointsCost(), "REFUND", "积分兑换退款：" + record.getProductName(), null);
        
        // 恢复库存
        PointsProduct product = productMapper.selectById(record.getProductId());
        if (product != null) {
            product.setStock(product.getStock() + record.getQuantity());
            product.setExchangedCount(product.getExchangedCount() - record.getQuantity());
            productMapper.updateById(product);
        }
        
        // 更新记录状态
        record.setStatus(PointsExchangeRecord.STATUS_CANCELLED);
        record.setRemark("退款原因：" + reason);
        record.setUpdatedAt(DateTimeUtil.now());
        exchangeRecordMapper.updateById(record);
        
        log.info("兑换订单退款: recordId={}, points={}", recordId, record.getPointsCost());
    }

    /**
     * 用户申请退回积分
     * 校验规则：
     * 1. 订单必须存在且属于当前用户
     * 2. 订单状态必须为「已完成」
     * 3. 必须在退回有效期内（兑换后7天内）
     * 4. 优惠券必须未使用
     */
    @Transactional(rollbackFor = Exception.class)
    public void userRefundExchange(Long recordId, Long userId) {
        // 1. 校验订单是否存在
        PointsExchangeRecord record = exchangeRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("兑换记录不存在");
        }
        
        // 2. 校验是否为当前用户的订单
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        // 3. 校验订单状态（已取消和已退回的订单不能退回）
        if (record.getStatus() == PointsExchangeRecord.STATUS_CANCELLED) {
            throw new RuntimeException("订单已取消，无法退回");
        }
        if (record.getStatus() == PointsExchangeRecord.STATUS_REFUNDED) {
            throw new RuntimeException("订单已退回，请勿重复操作");
        }
        // 虚拟商品状态可能是0(待处理)或2(已完成)，都允许退回
        
        // 4. 校验是否在退回有效期内（兑换后7天内可申请）
        LocalDateTime refundDeadline = record.getCreatedAt().plusDays(PointsExchangeRecord.REFUND_VALID_DAYS);
        if (DateTimeUtil.now().isAfter(refundDeadline)) {
            throw new RuntimeException("已超过退回有效期（兑换后" + PointsExchangeRecord.REFUND_VALID_DAYS + "天内可申请）");
        }
        
        // 5. 如果是优惠券类型，检查优惠券是否已使用
        if (record.getCouponId() != null) {
            boolean canRefund = userCouponService.canRefundCoupon(record.getCouponId(), userId);
            if (!canRefund) {
                throw new RuntimeException("优惠券已使用或已过期，无法退回");
            }
            // 标记优惠券为已作废（而非删除，便于审计）
            userCouponService.invalidateCouponForRefund(record.getCouponId(), userId);
        }
        
        // 6. 退还积分（事务内操作）
        try {
            pointsService.addPoints(userId, record.getPointsCost(), "REFUND", 
                "虚拟商品退回-订单号:" + record.getExchangeNo(), null);
        } catch (Exception e) {
            log.error("积分返还失败: recordId={}, userId={}, error={}", recordId, userId, e.getMessage());
            throw new RuntimeException("积分返还失败，请联系客服");
        }
        
        // 7. 恢复商品库存
        PointsProduct product = productMapper.selectById(record.getProductId());
        if (product != null) {
            product.setStock(product.getStock() + record.getQuantity());
            product.setExchangedCount(Math.max(0, product.getExchangedCount() - record.getQuantity()));
            productMapper.updateById(product);
        }
        
        // 8. 更新记录状态为「已退回」
        record.setStatus(PointsExchangeRecord.STATUS_REFUNDED);
        record.setRemark("用户申请退回积分，" + record.getPointsCost() + "积分已返还");
        record.setUpdatedAt(DateTimeUtil.now());
        exchangeRecordMapper.updateById(record);
        
        log.info("用户退回积分成功: recordId={}, userId={}, points={}, exchangeNo={}", 
                recordId, userId, record.getPointsCost(), record.getExchangeNo());
    }

    /**
     * 核销礼品兑换码
     */
    @Transactional(rollbackFor = Exception.class)
    public PointsExchangeRecord verifyExchangeCode(String exchangeCode, Long operatorId) {
        // 查找兑换记录
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsExchangeRecord::getExchangeCode, exchangeCode);
        PointsExchangeRecord record = exchangeRecordMapper.selectOne(wrapper);
        
        if (record == null) {
            throw new RuntimeException("兑换码不存在");
        }
        if (record.getCodeStatus() != null && record.getCodeStatus() == 1) {
            throw new RuntimeException("该兑换码已被核销");
        }
        if (record.getStatus() == PointsExchangeRecord.STATUS_CANCELLED) {
            throw new RuntimeException("该兑换已取消");
        }
        if (record.getStatus() == PointsExchangeRecord.STATUS_REFUNDED) {
            throw new RuntimeException("该兑换已退回，无法核销");
        }
        
        // 执行核销
        record.setCodeStatus(1);
        record.setVerifyTime(DateTimeUtil.now());
        record.setVerifyBy(operatorId);
        record.setStatus(PointsExchangeRecord.STATUS_COMPLETED);
        record.setUpdatedAt(DateTimeUtil.now());
        record.setRemark("已核销");
        exchangeRecordMapper.updateById(record);
        
        log.info("兑换码核销成功: code={}, userId={}, operator={}", exchangeCode, record.getUserId(), operatorId);
        return record;
    }
    
    /**
     * 根据兑换码查询信息
     */
    public PointsExchangeRecord getByExchangeCode(String exchangeCode) {
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsExchangeRecord::getExchangeCode, exchangeCode);
        return exchangeRecordMapper.selectOne(wrapper);
    }
    
    /**
     * 获取待核销兑换数量
     */
    public int getPendingExchangeCount() {
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(PointsExchangeRecord::getExchangeCode)  // 有兑换码（礼品类）
               .eq(PointsExchangeRecord::getCodeStatus, 0)        // 未核销
               .ne(PointsExchangeRecord::getStatus, PointsExchangeRecord.STATUS_REFUNDED)  // 排除已退回
               .ne(PointsExchangeRecord::getStatus, PointsExchangeRecord.STATUS_CANCELLED); // 排除已取消
        Long count = exchangeRecordMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }
    
    /**
     * 获取核销统计数据（今日核销、累计核销）
     */
    public Map<String, Object> getVerifyStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 今日核销数量
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        
        LambdaQueryWrapper<PointsExchangeRecord> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.isNotNull(PointsExchangeRecord::getExchangeCode)
                    .eq(PointsExchangeRecord::getCodeStatus, 1)
                    .ge(PointsExchangeRecord::getVerifyTime, todayStart)
                    .le(PointsExchangeRecord::getVerifyTime, todayEnd);
        Long todayCount = exchangeRecordMapper.selectCount(todayWrapper);
        stats.put("todayCount", todayCount != null ? todayCount.intValue() : 0);
        
        // 累计核销数量
        LambdaQueryWrapper<PointsExchangeRecord> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.isNotNull(PointsExchangeRecord::getExchangeCode)
                    .eq(PointsExchangeRecord::getCodeStatus, 1);
        Long totalCount = exchangeRecordMapper.selectCount(totalWrapper);
        stats.put("totalCount", totalCount != null ? totalCount.intValue() : 0);
        
        return stats;
    }
    
    /**
     * 获取今日核销记录
     */
    public List<PointsExchangeRecord> getTodayVerifyRecords() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        
        LambdaQueryWrapper<PointsExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(PointsExchangeRecord::getExchangeCode)
               .eq(PointsExchangeRecord::getCodeStatus, 1)
               .ge(PointsExchangeRecord::getVerifyTime, todayStart)
               .le(PointsExchangeRecord::getVerifyTime, todayEnd)
               .orderByDesc(PointsExchangeRecord::getVerifyTime);
        
        return exchangeRecordMapper.selectList(wrapper);
    }

    /**
     * 生成兑换单号
     */
    private String generateExchangeNo() {
        String timestamp = DateTimeUtil.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "EX" + timestamp + uuid;
    }
    
    /**
     * 生成礼品兑换码（8位数字+字母）
     */
    private String generateExchangeCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";  // 去除易混淆字符
        StringBuilder sb = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 获取积分商城统计数据
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 商品总数
        long totalProducts = productMapper.selectCount(null);
        stats.put("totalProducts", totalProducts);
        
        // 上架商品数
        LambdaQueryWrapper<PointsProduct> onlineWrapper = new LambdaQueryWrapper<>();
        onlineWrapper.eq(PointsProduct::getStatus, 1);
        long onlineProducts = productMapper.selectCount(onlineWrapper);
        stats.put("onlineProducts", onlineProducts);
        
        // 总兑换数
        Long totalExchanged = productMapper.selectList(null).stream()
                .mapToLong(p -> p.getExchangedCount() != null ? p.getExchangedCount() : 0)
                .sum();
        stats.put("totalExchanged", totalExchanged);
        
        // 总消耗积分
        Long totalPoints = productMapper.selectList(null).stream()
                .mapToLong(p -> (p.getExchangedCount() != null ? p.getExchangedCount() : 0) * p.getPointsPrice())
                .sum();
        stats.put("totalPoints", totalPoints);
        
        return stats;
    }
}
