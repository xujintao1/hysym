package com.mallmember.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 抽奖服务
 */
@Slf4j
@Service
public class LotteryService {
    
    @Autowired
    private LotteryConfigMapper configMapper;
    
    @Autowired
    private LotteryPrizeMapper prizeMapper;
    
    @Autowired
    private LotteryRecordMapper recordMapper;
    
    @Autowired
    private MemberUserMapper userMapper;
    
    @Autowired
    private PointsService pointsService;
    
    @Autowired
    private IUserCouponService userCouponService;
    
    @Autowired
    private CouponMapper couponMapper;
    
    /**
     * 获取当前可用的抽奖活动
     */
    public LotteryConfig getActiveLottery() {
        LambdaQueryWrapper<LotteryConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryConfig::getStatus, 1)
               .and(w -> w.isNull(LotteryConfig::getStartTime)
                         .or()
                         .le(LotteryConfig::getStartTime, LocalDateTime.now()))
               .and(w -> w.isNull(LotteryConfig::getEndTime)
                         .or()
                         .ge(LotteryConfig::getEndTime, LocalDateTime.now()))
               .orderByDesc(LotteryConfig::getId)
               .last("LIMIT 1");
        return configMapper.selectOne(wrapper);
    }
    
    /**
     * 获取抽奖活动的奖品列表
     */
    public List<LotteryPrize> getPrizeList(Long lotteryId) {
        LambdaQueryWrapper<LotteryPrize> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryPrize::getLotteryId, lotteryId)
               .eq(LotteryPrize::getStatus, 1)
               .orderByAsc(LotteryPrize::getSortOrder);
        return prizeMapper.selectList(wrapper);
    }
    
    /**
     * 获取用户今日剩余抽奖次数
     */
    public int getRemainingTimes(Long userId, Long lotteryId, int dailyLimit) {
        int todayCount = recordMapper.countTodayByUser(userId, lotteryId);
        return Math.max(0, dailyLimit - todayCount);
    }
    
    /**
     * 获取用户总剩余抽奖次数
     */
    public int getRemainingTotalTimes(Long userId, Long lotteryId, int totalLimit) {
        int totalCount = recordMapper.countTotalByUser(userId, lotteryId);
        return Math.max(0, totalLimit - totalCount);
    }
    
    /**
     * 执行抽奖
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> doLottery(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 获取当前活动
        LotteryConfig config = getActiveLottery();
        if (config == null) {
            result.put("success", false);
            result.put("message", "暂无可参与的抽奖活动");
            return result;
        }
        
        // 2. 检查总抽奖次数限制（每人只能抽奖N次）
        if (config.getTotalLimit() != null && config.getTotalLimit() > 0) {
            int totalCount = recordMapper.countTotalByUser(userId, config.getId());
            if (totalCount >= config.getTotalLimit()) {
                result.put("success", false);
                result.put("message", "您已达到本活动抽奖次数上限");
                return result;
            }
        }
        
        // 3. 检查今日抽奖次数
        int todayCount = recordMapper.countTodayByUser(userId, config.getId());
        if (config.getDailyLimit() != null && config.getDailyLimit() > 0 && todayCount >= config.getDailyLimit()) {
            result.put("success", false);
            result.put("message", "今日抽奖次数已用完，明天再来吧");
            return result;
        }
        
        // 4. 检查用户积分并扣除（免费抽奖时跳过）
        MemberUser user = userMapper.selectById(userId);
        if (config.getCostPoints() != null && config.getCostPoints() > 0) {
            if (user == null || user.getPoints() < config.getCostPoints()) {
                result.put("success", false);
                result.put("message", "积分不足，需要" + config.getCostPoints() + "积分");
                return result;
            }
            
            // 扣除积分
            try {
                pointsService.deductPoints(userId, config.getCostPoints(), "LOTTERY", "抽奖消耗积分");
            } catch (Exception e) {
                result.put("success", false);
                result.put("message", "积分扣除失败：" + e.getMessage());
                return result;
            }
        }
        
        // 5. 获取奖品列表并抽奖
        List<LotteryPrize> prizes = getPrizeList(config.getId());
        LotteryPrize wonPrize = drawPrize(prizes);
        
        // 6. 记录抽奖结果
        LotteryRecord record = new LotteryRecord();
        record.setUserId(userId);
        record.setLotteryId(config.getId());
        record.setCostPoints(config.getCostPoints());
        record.setCreatedAt(LocalDateTime.now());
        
        if (wonPrize != null) {
            record.setPrizeId(wonPrize.getId());
            record.setPrizeName(wonPrize.getName());
            record.setPrizeType(wonPrize.getType());
            record.setPrizeValue(wonPrize.getValue());
            
            // 更新奖品已发放数量
            prizeMapper.incrementUsedCount(wonPrize.getId());
            
            // 根据奖品类型发放奖励
            deliverPrize(userId, wonPrize, record);
        } else {
            record.setPrizeName("谢谢参与");
            record.setPrizeType(LotteryPrize.TYPE_THANKS);
            record.setStatus(LotteryRecord.STATUS_RECEIVED);
        }
        
        recordMapper.insert(record);
        
        // 7. 返回结果 - 计算奖品在prizes数组中的实际索引
        int prizeIndex = -1;
        if (wonPrize != null) {
            for (int i = 0; i < prizes.size(); i++) {
                if (prizes.get(i).getId().equals(wonPrize.getId())) {
                    prizeIndex = i;
                    break;
                }
            }
        }
        
        result.put("success", true);
        result.put("prizeIndex", prizeIndex);
        result.put("prize", wonPrize);
        result.put("record", record);
        result.put("remainingTimes", config.getDailyLimit() - todayCount - 1);
        
        log.info("🎰 用户 {} 抽奖结果: {}", userId, wonPrize != null ? wonPrize.getName() : "谢谢参与");
        
        return result;
    }
    
    /**
     * 根据概率抽取奖品
     */
    private LotteryPrize drawPrize(List<LotteryPrize> prizes) {
        if (prizes == null || prizes.isEmpty()) {
            return null;
        }
        
        // 计算总概率
        BigDecimal totalProbability = BigDecimal.ZERO;
        List<LotteryPrize> availablePrizes = new ArrayList<>();
        
        for (LotteryPrize prize : prizes) {
            // 检查奖品自身库存
            if (prize.getStock() != null && prize.getStock() > 0 && prize.getUsedCount() >= prize.getStock()) {
                log.debug("奖品 {} 库存已用完，跳过", prize.getName());
                continue;
            }
            
            // 检查关联优惠券的库存
            if (LotteryPrize.TYPE_COUPON.equals(prize.getType()) && prize.getCouponId() != null) {
                Coupon coupon = couponMapper.selectById(prize.getCouponId());
                if (coupon == null) {
                    log.warn("奖品 {} 关联的优惠券不存在，跳过", prize.getName());
                    continue;
                }
                // 检查优惠券库存
                if (coupon.getTotalCount() != null && coupon.getTotalCount() > 0) {
                    Integer received = coupon.getReceivedCount() != null ? coupon.getReceivedCount() : 0;
                    if (received >= coupon.getTotalCount()) {
                        log.debug("奖品 {} 关联的优惠券库存已用完，跳过", prize.getName());
                        continue;
                    }
                }
            }
            
            availablePrizes.add(prize);
            totalProbability = totalProbability.add(prize.getProbability());
        }
        
        if (availablePrizes.isEmpty()) {
            return null;
        }
        
        // 生成随机数（使用100%作为基准，确保概率是绝对值）
        Random random = new Random();
        // 使用100作为基准，而不是totalProbability，确保1%就是1%的绝对概率
        double baseValue = Math.max(100.0, totalProbability.doubleValue());
        double randomValue = random.nextDouble() * baseValue;
        
        // 根据概率选择奖品
        double currentSum = 0;
        for (LotteryPrize prize : availablePrizes) {
            currentSum += prize.getProbability().doubleValue();
            if (randomValue <= currentSum) {
                // 谢谢参与返回null
                if (LotteryPrize.TYPE_THANKS.equals(prize.getType())) {
                    return null;
                }
                return prize;
            }
        }
        
        return null;
    }
    
    /**
     * 发放奖品
     */
    private void deliverPrize(Long userId, LotteryPrize prize, LotteryRecord record) {
        switch (prize.getType()) {
            case LotteryPrize.TYPE_POINTS:
                // 发放积分
                pointsService.addPoints(userId, prize.getValue(), "LOTTERY_WIN", "抽奖获得" + prize.getValue() + "积分", null);
                record.setStatus(LotteryRecord.STATUS_RECEIVED);
                record.setReceiveTime(LocalDateTime.now());
                break;
                
            case LotteryPrize.TYPE_COUPON:
                // 发放优惠券
                if (prize.getCouponId() != null) {
                    try {
                        boolean success = userCouponService.receiveCoupon(prize.getCouponId(), userId, "LOTTERY");
                        if (success) {
                            record.setStatus(LotteryRecord.STATUS_RECEIVED);
                            record.setReceiveTime(LocalDateTime.now());
                            log.info("抽奖发放优惠券成功: userId={}, couponId={}", userId, prize.getCouponId());
                        } else {
                            log.warn("抽奖发放优惠券失败: userId={}, couponId={}", userId, prize.getCouponId());
                            record.setStatus(LotteryRecord.STATUS_PENDING);
                        }
                    } catch (Exception e) {
                        log.error("抽奖发放优惠券异常: userId={}, couponId={}, error={}", userId, prize.getCouponId(), e.getMessage());
                        record.setStatus(LotteryRecord.STATUS_PENDING);
                    }
                } else {
                    log.warn("优惠券奖品未配置couponId: prizeId={}", prize.getId());
                    record.setStatus(LotteryRecord.STATUS_RECEIVED);
                    record.setReceiveTime(LocalDateTime.now());
                }
                break;
                
            case LotteryPrize.TYPE_GIFT:
                // 实物奖品生成核销码，待领取
                record.setStatus(LotteryRecord.STATUS_PENDING);
                record.setVerifyCode(generateVerifyCode());
                break;
                
            default:
                record.setStatus(LotteryRecord.STATUS_RECEIVED);
        }
    }
    
    /**
     * 获取用户抽奖记录（带奖品图片）
     */
    public List<Map<String, Object>> getUserRecords(Long userId, int page, int size) {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getUserId, userId)
               .orderByDesc(LotteryRecord::getCreatedAt)
               .last("LIMIT " + (page - 1) * size + ", " + size);
        List<LotteryRecord> records = recordMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (LotteryRecord record : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            item.put("prizeName", record.getPrizeName());
            item.put("prizeType", record.getPrizeType());
            item.put("prizeValue", record.getPrizeValue());
            item.put("costPoints", record.getCostPoints());
            item.put("status", record.getStatus());
            item.put("verifyCode", record.getVerifyCode());
            item.put("createdAt", record.getCreatedAt());
            
            // 查询奖品图片和说明
            if (record.getPrizeId() != null) {
                LotteryPrize prize = prizeMapper.selectById(record.getPrizeId());
                if (prize != null) {
                    if (prize.getImage() != null) {
                        item.put("prizeImage", prize.getImage());
                    }
                    if (prize.getDescription() != null) {
                        item.put("prizeDescription", prize.getDescription());
                    }
                }
            }
            result.add(item);
        }
        return result;
    }
    
    /**
     * 获取最近中奖记录（用于滚动展示）
     */
    public List<Map<String, Object>> getRecentWinners(int limit) {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(LotteryRecord::getPrizeId)
               .ne(LotteryRecord::getPrizeType, LotteryPrize.TYPE_THANKS)
               .orderByDesc(LotteryRecord::getCreatedAt)
               .last("LIMIT " + limit);
        
        List<LotteryRecord> records = recordMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (LotteryRecord record : records) {
            MemberUser user = userMapper.selectById(record.getUserId());
            Map<String, Object> item = new HashMap<>();
            item.put("nickname", user != null ? maskNickname(user.getNickname()) : "神秘用户");
            item.put("prizeName", record.getPrizeName());
            item.put("time", record.getCreatedAt());
            result.add(item);
        }
        
        return result;
    }
    
    /**
     * 隐藏昵称中间部分
     */
    private String maskNickname(String nickname) {
        if (nickname == null || nickname.length() <= 2) {
            return nickname + "**";
        }
        return nickname.substring(0, 1) + "**" + nickname.substring(nickname.length() - 1);
    }
    
    /**
     * 生成核销码（6位数字）
     */
    private String generateVerifyCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    /**
     * 核销奖品
     */
    public Map<String, Object> verifyPrize(String verifyCode, Long verifyUserId) {
        Map<String, Object> result = new HashMap<>();
        
        // 查找核销记录
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getVerifyCode, verifyCode)
               .eq(LotteryRecord::getStatus, LotteryRecord.STATUS_PENDING);
        LotteryRecord record = recordMapper.selectOne(wrapper);
        
        if (record == null) {
            result.put("success", false);
            result.put("message", "核销码无效或已核销");
            return result;
        }
        
        // 更新核销状态
        record.setStatus(LotteryRecord.STATUS_RECEIVED);
        record.setVerifyTime(LocalDateTime.now());
        record.setVerifyUserId(verifyUserId);
        record.setReceiveTime(LocalDateTime.now());
        recordMapper.updateById(record);
        
        // 获取用户信息
        MemberUser user = userMapper.selectById(record.getUserId());
        
        result.put("success", true);
        result.put("message", "核销成功");
        result.put("prizeName", record.getPrizeName());
        result.put("prizeValue", record.getPrizeValue());
        result.put("userName", user != null ? user.getNickname() : "未知用户");
        result.put("verifyTime", record.getVerifyTime());
        
        return result;
    }
    
    /**
     * 查询核销码信息
     */
    public Map<String, Object> queryVerifyCode(String verifyCode) {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getVerifyCode, verifyCode);
        LotteryRecord record = recordMapper.selectOne(wrapper);
        
        if (record == null) {
            return null;
        }
        
        // 获取用户信息
        MemberUser user = userMapper.selectById(record.getUserId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("prizeName", record.getPrizeName());
        result.put("prizeValue", record.getPrizeValue());
        result.put("verifyCode", record.getVerifyCode());
        result.put("status", record.getStatus());
        result.put("createdAt", record.getCreatedAt());
        result.put("verifyTime", record.getVerifyTime());
        result.put("userName", user != null ? user.getNickname() : "未知用户");
        
        return result;
    }
    
    /**
     * 获取核销统计
     */
    public Map<String, Object> getVerifyStats(Long verifyUserId) {
        Map<String, Object> result = new HashMap<>();
        
        if (verifyUserId == null) {
            result.put("todayCount", 0);
            result.put("totalCount", 0);
            return result;
        }
        
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        
        // 今日核销数
        LambdaQueryWrapper<LotteryRecord> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(LotteryRecord::getVerifyUserId, verifyUserId)
                    .ge(LotteryRecord::getVerifyTime, today);
        Long todayCount = recordMapper.selectCount(todayWrapper);
        
        // 总核销数
        LambdaQueryWrapper<LotteryRecord> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(LotteryRecord::getVerifyUserId, verifyUserId)
                    .isNotNull(LotteryRecord::getVerifyTime);
        Long totalCount = recordMapper.selectCount(totalWrapper);
        
        result.put("todayCount", todayCount);
        result.put("totalCount", totalCount);
        return result;
    }
    
    /**
     * 获取今日核销记录
     */
    public List<Map<String, Object>> getTodayVerifyRecords(Long verifyUserId) {
        if (verifyUserId == null) {
            return new ArrayList<>();
        }
        
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getVerifyUserId, verifyUserId)
               .ge(LotteryRecord::getVerifyTime, today)
               .orderByDesc(LotteryRecord::getVerifyTime);
        
        List<LotteryRecord> records = recordMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (LotteryRecord record : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            item.put("verifyCode", record.getVerifyCode());
            item.put("prizeName", record.getPrizeName());
            item.put("prizeValue", record.getPrizeValue());
            item.put("verifyTime", record.getVerifyTime());
            result.add(item);
        }
        
        return result;
    }
    
    /**
     * 获取待核销奖品数量
     */
    public int getPendingPrizeCount() {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getPrizeType, LotteryPrize.TYPE_GIFT)
               .eq(LotteryRecord::getStatus, LotteryRecord.STATUS_PENDING)
               .isNotNull(LotteryRecord::getVerifyCode);
        return Math.toIntExact(recordMapper.selectCount(wrapper));
    }
    
    /**
     * 管理员直接核销（通过记录ID）
     */
    public boolean adminVerifyPrize(Long recordId, Long verifyUserId) {
        LotteryRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            return false;
        }
        
        // 检查是否是实物奖品且待核销状态
        if (!LotteryPrize.TYPE_GIFT.equals(record.getPrizeType())) {
            return false;
        }
        if (record.getStatus() != LotteryRecord.STATUS_PENDING) {
            return false;
        }
        
        // 更新为已核销
        record.setStatus(LotteryRecord.STATUS_RECEIVED);
        record.setVerifyTime(LocalDateTime.now());
        record.setVerifyUserId(verifyUserId);
        return recordMapper.updateById(record) > 0;
    }
}
