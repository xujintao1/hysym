package com.mallmember.service.impl;

import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.PointsRule;
import com.mallmember.mapper.PointsRecordMapper;
import com.mallmember.mapper.PointsRuleMapper;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.PointsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 积分服务实现类
 */
@Slf4j
@Service
public class PointsServiceImpl implements PointsService {
    
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    
    @Autowired
    private PointsRuleMapper pointsRuleMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    @Transactional
    public PointsRecord addPoints(Long userId, Integer points, String type, String description, Long orderId) {
        if (points <= 0) {
            throw new RuntimeException("积分必须大于0");
        }
        
        // 获取规则信息来设置有效期
        List<PointsRule> rules = getPointsRulesByType(type);
        Integer validDays = rules.isEmpty() ? 365 : rules.get(0).getValidDays();
        
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(points);
        record.setType(1); // 1-收入，2-支出
        record.setRuleType(type);
        record.setSource("SYSTEM");
        record.setRemark(description);
        record.setOrderId(orderId);
        record.setCreateTime(LocalDateTime.now());
        record.setExpireTime(LocalDateTime.now().plusDays(validDays));
        record.setStatus(1); // 1-有效
        
        // 1. 插入积分记录
        pointsRecordMapper.insert(record);
        
        // 2. 同步更新member_user表的积分
        int rows = userMapper.incrementPoints(userId, points);
        if (rows == 0) {
            log.warn("⚠️ 用户不存在或更新失败: userId={}", userId);
            throw new RuntimeException("用户不存在或积分更新失败");
        }
        log.info("✅ 积分已同步到member_user: userId={}, +{}", userId, points);
        
        return record;
    }
    
    @Override
    @Transactional
    public PointsRecord deductPoints(Long userId, Integer points, String type, String description) {
        if (points <= 0) {
            throw new RuntimeException("积分必须大于0");
        }
        
        // 检查积分余额
        Integer balance = getPointsBalance(userId);
        if (balance < points) {
            throw new RuntimeException("积分余额不足");
        }
        
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(-points); // 负数表示扣减
        record.setType(2); // 1-收入，2-支出
        record.setRuleType(type);
        record.setSource("SYSTEM");
        record.setRemark(description);
        record.setOrderId(null);
        record.setCreateTime(LocalDateTime.now());
        record.setExpireTime(null); // 扣减积分无过期时间
        record.setStatus(1); // 1-有效
        
        // 1. 插入积分记录
        pointsRecordMapper.insert(record);
        
        // 2. 同步更新member_user表的积分（扣减）
        int rows = userMapper.decrementPoints(userId, points);
        if (rows == 0) {
            log.warn("⚠️ 用户不存在或更新失败: userId={}", userId);
            throw new RuntimeException("用户不存在或积分更新失败");
        }
        log.info("✅ 积分已同步到member_user: userId={}, -{}", userId, points);
        
        return record;
    }
    
    @Override
    public Integer getPointsBalance(Long userId) {
        // 优先从member_user表直接获取（性能更好）
        com.mallmember.entity.User user = userMapper.selectById(userId);
        if (user != null && user.getPoints() != null) {
            return user.getPoints();
        }
        
        // 兜底：从points_records表实时计算
        Integer totalPoints = pointsRecordMapper.sumPointsByUserId(userId);
        return totalPoints != null ? totalPoints : 0;
    }
    
    @Override
    public Map<String, Object> getPointsRecords(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<PointsRecord> records = pointsRecordMapper.selectByUserId(userId, offset, pageSize);
        int total = pointsRecordMapper.countByUserId(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        
        return result;
    }
    
    @Override
    public List<PointsRule> getPointsRules() {
        return pointsRuleMapper.selectAllEnabled();
    }
    
    @Override
    public List<PointsRule> getPointsRulesByType(String ruleType) {
        return pointsRuleMapper.selectByType(ruleType);
    }
    
    @Override
    @Transactional
    public PointsRecord earnPointsFromOrder(Long userId, Long orderId, Double amount) {
        // 获取订单消费积分规则（修改为ORDER_CONSUME）
        List<PointsRule> rules = getPointsRulesByType("ORDER_CONSUME");
        
        if (rules.isEmpty()) {
            throw new RuntimeException("未配置订单消费积分规则");
        }
        
        // 取第一个规则
        PointsRule rule = rules.get(0);
        
        // 计算积分：每消费1元获得规则配置的积分
        int earnedPoints = (int) (amount * rule.getPoints());
        
        String description = String.format("订单消费获得积分，消费金额：%.2f元", amount);
        
        return addPoints(userId, earnedPoints, "ORDER_CONSUME", description, orderId);
    }
    
    @Override
    @Transactional
    public PointsRecord deductPointsFromRefund(Long userId, Long orderId, Double amount) {
        // 获取订单消费积分规则
        List<PointsRule> rules = getPointsRulesByType("ORDER_CONSUME");
        
        if (rules.isEmpty()) {
            throw new RuntimeException("未配置订单消费积分规则");
        }
        
        // 取第一个规则
        PointsRule rule = rules.get(0);
        
        // 计算要扣减的积分：与支付时返还的积分计算方式一致
        int deductPoints = (int) (amount * rule.getPoints());
        
        // 检查用户积分余额是否足够
        Integer balance = getPointsBalance(userId);
        if (balance < deductPoints) {
            // 如果积分不足，只扣减当前余额（不能扣成负数）
            deductPoints = balance;
            log.warn("用户积分不足，仅扣减当前余额: userId={}, orderId={}, 应扣={}, 实扣={}", 
                    userId, orderId, (int)(amount * rule.getPoints()), deductPoints);
        }
        
        if (deductPoints <= 0) {
            log.warn("用户积分余额为0，无法扣减: userId={}, orderId={}", userId, orderId);
            return null;
        }
        
        String description = String.format("订单退款扣减积分，退款金额：%.2f元", amount);
        
        return deductPoints(userId, deductPoints, "ORDER_REFUND", description);
    }
    
    @Override
    public List<Map<String, Object>> getPointsRank(int limit) {
        // TODO: 实现积分排行榜
        // 需要关联member_user表，按积分排序
        throw new RuntimeException("功能开发中");
    }
}
