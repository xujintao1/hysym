package com.mallmember.service.impl;

import com.mallmember.entity.MemberUpgradeRecord;
import com.mallmember.entity.MemberUpgradeRule;
import com.mallmember.mapper.MemberUpgradeRecordMapper;
import com.mallmember.mapper.MemberUpgradeRuleMapper;
import com.mallmember.service.MemberUpgradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员升级服务实现类
 */
@Service
public class MemberUpgradeServiceImpl implements MemberUpgradeService {
    
    @Autowired
    private MemberUpgradeRuleMapper ruleMapper;
    
    @Autowired
    private MemberUpgradeRecordMapper recordMapper;
    
    // TODO: 需要注入MemberUserMapper来获取用户信息
    // @Autowired
    // private MemberUserMapper memberUserMapper;
    
    @Override
    public Map<String, Object> checkUpgradeEligibility(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        // TODO: 从member_user表获取用户当前信息
        // MemberUser user = memberUserMapper.selectById(userId);
        // Integer currentLevel = user.getMemberLevel();
        // Integer currentPoints = user.getPoints();
        // BigDecimal totalConsumption = user.getTotalConsumption();
        // Integer totalOrders = orderMapper.countByUserId(userId);
        
        // 临时模拟数据
        Integer currentLevel = 0;
        Integer currentPoints = 1500;
        BigDecimal totalConsumption = new BigDecimal("1200.00");
        Integer totalOrders = 6;
        
        // 查询下一级别的升级规则
        MemberUpgradeRule rule = ruleMapper.selectByLevels(currentLevel, currentLevel + 1);
        
        if (rule == null) {
            result.put("canUpgrade", false);
            result.put("message", "已是最高等级");
            return result;
        }
        
        // 检查是否满足升级条件
        boolean pointsOk = currentPoints >= rule.getMinPoints();
        boolean consumptionOk = totalConsumption.compareTo(rule.getMinConsumption()) >= 0;
        boolean ordersOk = totalOrders >= rule.getMinOrders();
        
        boolean canUpgrade = pointsOk && consumptionOk && ordersOk;
        
        result.put("canUpgrade", canUpgrade);
        result.put("currentLevel", currentLevel);
        result.put("nextLevel", currentLevel + 1);
        result.put("currentPoints", currentPoints);
        result.put("requiredPoints", rule.getMinPoints());
        result.put("currentConsumption", totalConsumption);
        result.put("requiredConsumption", rule.getMinConsumption());
        result.put("currentOrders", totalOrders);
        result.put("requiredOrders", rule.getMinOrders());
        result.put("pointsOk", pointsOk);
        result.put("consumptionOk", consumptionOk);
        result.put("ordersOk", ordersOk);
        
        if (canUpgrade) {
            result.put("message", "恭喜！您已满足升级条件");
        } else {
            result.put("message", "升级条件未满足");
        }
        
        return result;
    }
    
    @Override
    @Transactional
    public MemberUpgradeRecord upgradeUser(Long userId, Integer toLevel) {
        // TODO: 获取用户当前信息
        // MemberUser user = memberUserMapper.selectById(userId);
        Integer fromLevel = 0; // 临时值
        Integer currentPoints = 1500;
        BigDecimal totalConsumption = new BigDecimal("1200.00");
        Integer totalOrders = 6;
        
        // 验证升级规则
        MemberUpgradeRule rule = ruleMapper.selectByLevels(fromLevel, toLevel);
        if (rule == null) {
            throw new RuntimeException("升级规则不存在");
        }
        
        // 检查是否满足升级条件
        if (currentPoints < rule.getMinPoints()) {
            throw new RuntimeException("积分不足，需要" + rule.getMinPoints() + "积分");
        }
        if (totalConsumption.compareTo(rule.getMinConsumption()) < 0) {
            throw new RuntimeException("消费金额不足，需要" + rule.getMinConsumption() + "元");
        }
        if (totalOrders < rule.getMinOrders()) {
            throw new RuntimeException("订单数不足，需要" + rule.getMinOrders() + "笔订单");
        }
        
        // 创建升级记录
        MemberUpgradeRecord record = new MemberUpgradeRecord();
        record.setUserId(userId);
        record.setFromLevel(fromLevel);
        record.setToLevel(toLevel);
        record.setUpgradeReason("手动升级");
        record.setPointsAtUpgrade(currentPoints);
        record.setConsumptionAtUpgrade(totalConsumption);
        record.setOrdersAtUpgrade(totalOrders);
        
        recordMapper.insert(record);
        
        // TODO: 更新用户等级
        // user.setMemberLevel(toLevel);
        // memberUserMapper.update(user);
        
        return record;
    }
    
    @Override
    public List<MemberUpgradeRecord> getUserUpgradeRecords(Long userId) {
        return recordMapper.selectByUserId(userId);
    }
    
    @Override
    public List<MemberUpgradeRule> getAllRules() {
        return ruleMapper.selectAllEnabled();
    }
    
    @Override
    @Transactional
    public MemberUpgradeRule createRule(MemberUpgradeRule rule) {
        // 检查规则是否已存在
        MemberUpgradeRule existing = ruleMapper.selectByLevels(rule.getFromLevel(), rule.getToLevel());
        if (existing != null) {
            throw new RuntimeException("该升级规则已存在");
        }
        
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        
        ruleMapper.insert(rule);
        return rule;
    }
    
    @Override
    @Transactional
    public MemberUpgradeRule updateRule(MemberUpgradeRule rule) {
        MemberUpgradeRule existing = ruleMapper.selectById(rule.getId());
        if (existing == null) {
            throw new RuntimeException("规则不存在");
        }
        
        ruleMapper.update(rule);
        return ruleMapper.selectById(rule.getId());
    }
    
    @Override
    @Transactional
    public void deleteRule(Long id) {
        MemberUpgradeRule rule = ruleMapper.selectById(id);
        if (rule == null) {
            throw new RuntimeException("规则不存在");
        }
        
        ruleMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public int autoUpgradeAllUsers() {
        // TODO: 实现自动升级逻辑
        // 1. 查询所有用户
        // 2. 逐个检查是否满足升级条件
        // 3. 满足条件的自动升级
        
        int upgradedCount = 0;
        
        // List<MemberUser> users = memberUserMapper.selectAll();
        // for (MemberUser user : users) {
        //     try {
        //         Map<String, Object> check = checkUpgradeEligibility(user.getId());
        //         if ((Boolean) check.get("canUpgrade")) {
        //             Integer nextLevel = (Integer) check.get("nextLevel");
        //             upgradeUser(user.getId(), nextLevel);
        //             upgradedCount++;
        //         }
        //     } catch (Exception e) {
        //         // 记录日志，继续处理下一个用户
        //     }
        // }
        
        return upgradedCount;
    }
}
