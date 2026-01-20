package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.dto.PointsRuleDTO;
import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.PointsRule;
import com.mallmember.mapper.PointsRecordMapper;
import com.mallmember.mapper.PointsRuleMapper;
import com.mallmember.service.PointsManagementService;
import com.mallmember.vo.PointsStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

/**
 * 积分管理服务实现
 */
@Service
@RequiredArgsConstructor
public class PointsManagementServiceImpl extends ServiceImpl<PointsRuleMapper, PointsRule> 
        implements PointsManagementService {
    
    private final PointsRecordMapper pointsRecordMapper;
    
    @Override
    public Page<PointsRule> getRuleList(Integer current, Integer size, String ruleName, String ruleType) {
        Page<PointsRule> page = new Page<>(current, size);
        LambdaQueryWrapper<PointsRule> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(ruleName)) {
            wrapper.like(PointsRule::getRuleName, ruleName);
        }
        if (StringUtils.hasText(ruleType)) {
            wrapper.eq(PointsRule::getRuleType, ruleType);
        }
        
        wrapper.orderByDesc(PointsRule::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    public PointsRule getRuleById(Long id) {
        return getById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRule(PointsRuleDTO dto) {
        PointsRule rule = new PointsRule();
        BeanUtils.copyProperties(dto, rule, "extra");
        // 手动处理extra字段：将JsonNode转为JSON字符串
        if (dto.getExtra() != null) {
            rule.setExtra(dto.getExtra().toString());
        }
        save(rule);
        return rule.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRule(Long id, PointsRuleDTO dto) {
        PointsRule rule = getById(id);
        if (rule == null) {
            throw new RuntimeException("规则不存在");
        }
        BeanUtils.copyProperties(dto, rule, "extra");
        // 手动处理extra字段：将JsonNode转为JSON字符串
        if (dto.getExtra() != null) {
            rule.setExtra(dto.getExtra().toString());
        }
        rule.setId(id);
        updateById(rule);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(Long id) {
        removeById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleRuleStatus(Long id, Integer status) {
        PointsRule rule = getById(id);
        if (rule == null) {
            throw new RuntimeException("规则不存在");
        }
        rule.setStatus(status);
        updateById(rule);
    }
    
    @Override
    public PointsStatsVO getPointsStatistics() {
        PointsStatsVO vo = new PointsStatsVO();
        
        // 获取今天的开始和结束时间
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        
        // 今日发放积分（正数）
        LambdaQueryWrapper<PointsRecord> todayAddWrapper = new LambdaQueryWrapper<>();
        todayAddWrapper.gt(PointsRecord::getPoints, 0)
                      .ge(PointsRecord::getCreateTime, todayStart)
                      .lt(PointsRecord::getCreateTime, todayEnd);
        List<PointsRecord> todayAddRecords = pointsRecordMapper.selectList(todayAddWrapper);
        int todayAdd = todayAddRecords.stream().mapToInt(PointsRecord::getPoints).sum();
        
        // 今日消耗积分（负数转正）
        LambdaQueryWrapper<PointsRecord> todayReduceWrapper = new LambdaQueryWrapper<>();
        todayReduceWrapper.lt(PointsRecord::getPoints, 0)
                         .ge(PointsRecord::getCreateTime, todayStart)
                         .lt(PointsRecord::getCreateTime, todayEnd);
        List<PointsRecord> todayReduceRecords = pointsRecordMapper.selectList(todayReduceWrapper);
        int todayReduce = Math.abs(todayReduceRecords.stream().mapToInt(PointsRecord::getPoints).sum());
        
        // 当前总积分余额（所有正数减去所有负数）
        List<PointsRecord> allRecords = pointsRecordMapper.selectList(null);
        int totalBalance = allRecords.stream().mapToInt(PointsRecord::getPoints).sum();
        
        // 有积分记录的用户数（去重）
        long userCount = allRecords.stream()
                                   .map(PointsRecord::getUserId)
                                   .distinct()
                                   .count();
        
        vo.setTodayGrant(todayAdd);
        vo.setTodayConsume(todayReduce);
        vo.setTotalPoints(totalBalance);
        vo.setUserCount((int)userCount);
        
        return vo;
    }
}
