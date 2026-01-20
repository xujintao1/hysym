package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.ActivitySignupRecord;
import com.mallmember.entity.Promotion;
import com.mallmember.mapper.ActivitySignupRecordMapper;
import com.mallmember.service.IActivitySignupService;
import com.mallmember.service.IPromotionService;
import com.mallmember.service.PointsService;
import com.mallmember.service.MemberCardService;
import com.mallmember.util.RedisLockUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 活动报名服务实现类
 */
@Slf4j
@Service
public class ActivitySignupServiceImpl extends ServiceImpl<ActivitySignupRecordMapper, ActivitySignupRecord> implements IActivitySignupService {

    @Autowired
    private ActivitySignupRecordMapper signupRecordMapper;

    @Autowired
    private IPromotionService promotionService;

    @Autowired
    private PointsService pointsService;
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired(required = false)
    private RedisLockUtil redisLockUtil;
    
    // 是否启用Redis分布式锁（生产环境设为true）
    @Value("${app.use-redis-lock:false}")
    private boolean useRedisLock;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivitySignupRecord signupActivity(Long userId, Long activityId) {
        log.info("用户报名活动：userId={}, activityId={}", userId, activityId);

        // 1. 获取活动信息
        Promotion activity = promotionService.getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 2. 检查活动状态
        if (activity.getStatus() != 1) {
            throw new RuntimeException("活动未启用");
        }

        // 3. 检查会员限制
        // 会员等级逻辑：没开通会员卡=用户(level=1)，开通会员卡=会员(level=2)
        String memberOnly = activity.getMemberOnly();
        if (memberOnly != null && !memberOnly.isEmpty()) {
            // 检查用户是否开通会员卡
            boolean hasCard = memberCardService.hasCard(userId);
            // 用户等级：没开通会员卡=1（用户），开通会员卡=2（会员）
            int userLevel = hasCard ? 2 : 1;
            
            // memberOnly存储的是要求的最低等级（"1"表示用户，"2"表示会员）
            try {
                int requiredLevel = Integer.parseInt(memberOnly);
                if (userLevel < requiredLevel) {
                    // 获取等级名称
                    String levelName = (requiredLevel == 2) ? "会员" : "用户";
                    String currentLevelName = hasCard ? "会员" : "用户";
                    throw new RuntimeException("该活动仅限" + levelName + "及以上参与，您当前为" + currentLevelName + 
                        (requiredLevel == 2 ? "，请先开通会员卡" : ""));
                }
            } catch (NumberFormatException e) {
                // 兼容旧数据（如"会员"字符串）
                if ("会员".equals(memberOnly) && !hasCard) {
                    throw new RuntimeException("该活动仅限会员参与，请先开通会员卡");
                }
            }
        }
        
        // 4. 检查报名时间
        LocalDateTime now = LocalDateTime.now();
        if (activity.getSignupStartTime() != null && now.isBefore(activity.getSignupStartTime())) {
            throw new RuntimeException("报名尚未开始");
        }
        if (activity.getSignupEndTime() != null && now.isAfter(activity.getSignupEndTime())) {
            throw new RuntimeException("报名已结束");
        }

        // 5. 检查是否已报名
        if (hasUserSignedUp(activityId, userId)) {
            throw new RuntimeException("您已报名该活动");
        }

        // 6. 检查用户积分是否足够
        Integer signupPoints = activity.getSignupPoints();
        if (signupPoints == null) {
            signupPoints = 0;
        }
        
        if (signupPoints > 0) {
            Integer userPoints = pointsService.getPointsBalance(userId);
            if (userPoints < signupPoints) {
                throw new RuntimeException("积分不足，当前积分：" + userPoints + "，所需积分：" + signupPoints);
            }
        }
        
        // 使用分布式锁或本地锁确保名额检查和报名创建的原子性
        final Integer finalSignupPoints = signupPoints;
        final String lockKey = "activity_signup_" + activityId;
        final String requestId = UUID.randomUUID().toString();
        
        // 生产环境使用Redis分布式锁，开发环境使用synchronized
        if (useRedisLock && redisLockUtil != null) {
            // Redis分布式锁方式
            boolean locked = redisLockUtil.tryLockWithRetry(lockKey, requestId, 30, 3, 100);
            if (!locked) {
                throw new RuntimeException("系统繁忙，请稍后重试");
            }
            try {
                return doSignup(activity, userId, activityId, finalSignupPoints);
            } finally {
                redisLockUtil.unlock(lockKey, requestId);
            }
        } else {
            // 本地synchronized锁方式（单机环境）
            synchronized (lockKey.intern()) {
                return doSignup(activity, userId, activityId, finalSignupPoints);
            }
        }
    }

    /**
     * 执行实际的报名逻辑（在锁保护下调用）
     */
    private ActivitySignupRecord doSignup(Promotion activity, Long userId, Long activityId, Integer signupPoints) {
        // 再次检查名额是否已满（双重检查）
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
            int currentCount = getSignupCount(activityId);
            if (currentCount >= activity.getMaxParticipants()) {
                throw new RuntimeException("活动名额已满（" + currentCount + "/" + activity.getMaxParticipants() + "）");
            }
        }
        
        // 扣减积分
        if (signupPoints > 0) {
            String description = String.format("报名活动【%s】", activity.getTitle());
            pointsService.deductPoints(userId, signupPoints, "ACTIVITY_SIGNUP", description);
            log.info("扣减用户积分：userId={}, points={}, activity={}", userId, signupPoints, activity.getTitle());
        }

        // 创建报名记录
        ActivitySignupRecord record = new ActivitySignupRecord();
        record.setActivityId(activityId);
        record.setUserId(userId);
        record.setPointsDeducted(signupPoints);
        record.setSignupStatus("approved"); // 自动通过
        record.setVoucherCode(generateVoucherCode());
        record.setIsCheckedIn(false);

        boolean saved = this.save(record);
        if (!saved) {
            throw new RuntimeException("报名失败，请稍后重试");
        }

        log.info("报名成功：recordId={}, voucherCode={}", record.getId(), record.getVoucherCode());
        return record;
    }

    @Override
    public int getSignupCount(Long activityId) {
        return signupRecordMapper.getSignupCount(activityId);
    }

    @Override
    public int getVerifiedCount(Long activityId) {
        // 统计已核销的报名记录数量（isCheckedIn = true）
        LambdaQueryWrapper<ActivitySignupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignupRecord::getActivityId, activityId)
               .eq(ActivitySignupRecord::getIsCheckedIn, true);
        return (int) this.count(wrapper);
    }

    @Override
    public boolean hasUserSignedUp(Long activityId, Long userId) {
        int count = signupRecordMapper.checkUserSignedUp(activityId, userId);
        return count > 0;
    }

    @Override
    public List<ActivitySignupRecord> getUserSignupRecords(Long userId) {
        LambdaQueryWrapper<ActivitySignupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignupRecord::getUserId, userId)
                .orderByDesc(ActivitySignupRecord::getCreatedAt);
        List<ActivitySignupRecord> records = this.list(wrapper);
        
        // 补充活动详情信息
        records.forEach(record -> {
            Promotion activity = promotionService.getById(record.getActivityId());
            if (activity != null) {
                // 将活动信息设置到备注字段中（临时方案，或者创建VO类）
                record.setRemark(activity.getTitle() + "||" + 
                                (activity.getBannerImage() != null ? activity.getBannerImage() : "") + "||" +
                                (activity.getStartTime() != null ? activity.getStartTime().toString() : "") + "||" +
                                (activity.getEndTime() != null ? activity.getEndTime().toString() : ""));
            }
        });
        
        return records;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelSignup(Long userId, Long signupId) {
        // 1. 获取报名记录
        ActivitySignupRecord record = this.getById(signupId);
        if (record == null) {
            throw new RuntimeException("报名记录不存在");
        }

        // 2. 验证用户权限
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }

        // 3. 检查是否已核销
        if (record.getIsCheckedIn()) {
            throw new RuntimeException("已核销的报名无法取消");
        }

        // 4. 更新状态为已取消
        record.setSignupStatus("cancelled");
        boolean updated = this.updateById(record);

        // 5. 退还积分
        if (updated && record.getPointsDeducted() > 0) {
            Promotion activity = promotionService.getById(record.getActivityId());
            String description = String.format("取消报名活动【%s】，退还积分", activity != null ? activity.getTitle() : "");
            pointsService.addPoints(userId, record.getPointsDeducted(), "ACTIVITY_CANCEL", description, null);
            log.info("退还用户积分：userId={}, points={}", userId, record.getPointsDeducted());
        }

        return updated;
    }

    /**
     * 生成资格券码
     */
    private String generateVoucherCode() {
        return "ACT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    @Override
    public Map<String, Object> verifyVoucherCode(String voucherCode) {
        // 1. 查询券码对应的报名记录
        LambdaQueryWrapper<ActivitySignupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignupRecord::getVoucherCode, voucherCode);
        ActivitySignupRecord record = this.getOne(wrapper);
        
        if (record == null) {
            throw new RuntimeException("券码不存在");
        }
        
        // 2. 检查报名状态
        if (!"approved".equals(record.getSignupStatus())) {
            throw new RuntimeException("该券码未通过审核");
        }
        
        if ("cancelled".equals(record.getSignupStatus())) {
            throw new RuntimeException("该券码已取消");
        }
        
        // 3. 检查是否已核销
        if (record.getIsCheckedIn()) {
            throw new RuntimeException("该券码已核销，核销时间：" + record.getCheckInTime());
        }
        
        // 4. 核销：更新isCheckedIn=true和checkInTime
        record.setIsCheckedIn(true);
        record.setCheckInTime(LocalDateTime.now());
        boolean updated = this.updateById(record);
        
        if (!updated) {
            throw new RuntimeException("核销失败，请重试");
        }
        
        // 5. 获取活动信息
        Promotion activity = promotionService.getById(record.getActivityId());
        
        // 6. 返回核销结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "核销成功");
        result.put("signupId", record.getId());
        result.put("userId", record.getUserId());
        result.put("activityId", record.getActivityId());
        result.put("activityTitle", activity != null ? activity.getTitle() : "");
        result.put("pointsDeducted", record.getPointsDeducted());
        result.put("checkInTime", record.getCheckInTime());
        
        log.info("核销成功：voucherCode={}, signupId={}, userId={}", voucherCode, record.getId(), record.getUserId());
        
        return result;
    }
    
    @Override
    public Map<String, Object> getVoucherCodeInfo(String voucherCode) {
        // 1. 查询券码对应的报名记录
        LambdaQueryWrapper<ActivitySignupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignupRecord::getVoucherCode, voucherCode);
        ActivitySignupRecord record = this.getOne(wrapper);
        
        if (record == null) {
            throw new RuntimeException("券码不存在");
        }
        
        // 2. 获取活动信息
        Promotion activity = promotionService.getById(record.getActivityId());
        
        // 3. 返回券码信息
        Map<String, Object> info = new HashMap<>();
        info.put("voucherCode", record.getVoucherCode());
        info.put("signupStatus", record.getSignupStatus());
        info.put("isCheckedIn", record.getIsCheckedIn());
        info.put("checkInTime", record.getCheckInTime());
        info.put("userId", record.getUserId());
        info.put("activityId", record.getActivityId());
        info.put("activityTitle", activity != null ? activity.getTitle() : "");
        info.put("pointsDeducted", record.getPointsDeducted());
        info.put("signupTime", record.getCreatedAt());
        
        // 判断是否可以核销
        boolean canVerify = "approved".equals(record.getSignupStatus()) && !record.getIsCheckedIn();
        info.put("canVerify", canVerify);
        
        if (!canVerify) {
            if (record.getIsCheckedIn()) {
                info.put("reason", "已核销");
            } else if ("cancelled".equals(record.getSignupStatus())) {
                info.put("reason", "已取消");
            } else {
                info.put("reason", "未通过审核");
            }
        }
        
        return info;
    }
    
    @Override
    public Map<String, Object> getActivityVerifyStats(Long activityId) {
        // 1. 查询该活动的总报名数（已通过审核的）
        LambdaQueryWrapper<ActivitySignupRecord> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(ActivitySignupRecord::getActivityId, activityId)
                   .eq(ActivitySignupRecord::getSignupStatus, "approved");
        long totalSignups = this.count(totalWrapper);
        
        // 2. 查询已核销的数量
        LambdaQueryWrapper<ActivitySignupRecord> verifiedWrapper = new LambdaQueryWrapper<>();
        verifiedWrapper.eq(ActivitySignupRecord::getActivityId, activityId)
                      .eq(ActivitySignupRecord::getSignupStatus, "approved")
                      .eq(ActivitySignupRecord::getIsCheckedIn, true);
        long verifiedCount = this.count(verifiedWrapper);
        
        // 3. 计算待核销数量
        long pendingCount = totalSignups - verifiedCount;
        
        // 4. 返回统计数据
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSignups", totalSignups);
        stats.put("verifiedCount", verifiedCount);
        stats.put("pendingCount", pendingCount);
        
        return stats;
    }
}
