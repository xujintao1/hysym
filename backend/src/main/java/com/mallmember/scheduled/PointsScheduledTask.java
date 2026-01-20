package com.mallmember.scheduled;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.PointsRecord;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.PointsRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 积分定时任务
 * 负责执行积分相关的定时任务，如年底积分清零
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PointsScheduledTask {
    
    private final MemberUserMapper memberUserMapper;
    private final PointsRecordMapper pointsRecordMapper;
    
    /**
     * 年底积分清零任务
     * 每年12月31日 23:30:00 执行
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 30 23 31 12 ?")
    @Transactional(rollbackFor = Exception.class)
    public void yearEndPointsClear() {
        log.info("========== 开始执行年底积分清零任务 ==========");
        
        try {
            // 1. 统计需要清零的积分总数
            Long totalUsers = memberUserMapper.selectCount(null);
            log.info("总用户数：{}", totalUsers);
            
            // 2. 清零所有用户的积分
            UpdateWrapper<MemberUser> wrapper = new UpdateWrapper<>();
            wrapper.set("points", 0);
            wrapper.gt("points", 0);  // 只更新积分大于0的用户
            int clearedUsers = memberUserMapper.update(null, wrapper);
            
            log.info("成功清零 {} 个用户的积分", clearedUsers);
            
            // 3. 记录清零日志
            PointsRecord clearRecord = new PointsRecord();
            clearRecord.setUserId(0L);  // 系统操作
            clearRecord.setPoints(0);
            clearRecord.setType(0);  // 0表示系统操作
            clearRecord.setRuleType("YEAR_END_CLEAR");
            clearRecord.setSource("SYSTEM");
            clearRecord.setRemark("年底积分自动清零 - 共清零" + clearedUsers + "个用户的积分 - 系统自动执行 - " + LocalDateTime.now().getYear() + "年度");
            clearRecord.setCreateTime(LocalDateTime.now());
            clearRecord.setStatus(1);
            pointsRecordMapper.insert(clearRecord);
            
            log.info("========== 年底积分清零任务执行完成 ==========");
            
        } catch (Exception e) {
            log.error("年底积分清零任务执行失败", e);
            throw e;
        }
    }
    
    /**
     * 测试任务 - 用于测试定时任务是否正常运行
     * 每天凌晨1点执行
     * 生产环境可以注释掉此方法
     */
    // @Scheduled(cron = "0 0 1 * * ?")
    public void testScheduledTask() {
        log.info("定时任务测试 - 当前时间：{}", LocalDateTime.now());
    }
}
