package com.mallmember.service.impl;

import com.mallmember.entity.SignInRecord;
import com.mallmember.mapper.SignInRecordMapper;
import com.mallmember.service.PointsService;
import com.mallmember.service.SignInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 签到服务实现类
 */
@Service
public class SignInServiceImpl implements SignInService {
    
    @Autowired
    private SignInRecordMapper signInRecordMapper;
    
    @Autowired
    private PointsService pointsService;
    
    @Override
    @Transactional
    public Map<String, Object> signIn(Long userId) {
        LocalDate today = LocalDate.now();
        
        // 1. 检查今日是否已签到
        SignInRecord todayRecord = signInRecordMapper.selectByUserIdAndDate(userId, today);
        if (todayRecord != null) {
            throw new RuntimeException("今日已签到，请勿重复签到");
        }
        
        // 2. 获取最近一次签到记录
        SignInRecord latestRecord = signInRecordMapper.selectLatestByUserId(userId);
        
        // 3. 计算连续签到天数
        int continuousDays = 1;
        if (latestRecord != null) {
            LocalDate lastSignDate = latestRecord.getSignDate();
            long daysBetween = ChronoUnit.DAYS.between(lastSignDate, today);
            
            if (daysBetween == 1) {
                // 连续签到
                continuousDays = latestRecord.getContinuousDays() + 1;
            } else if (daysBetween > 1) {
                // 中断，重新开始
                continuousDays = 1;
            }
        }
        
        // 4. 计算奖励积分
        Integer points = calculateSignInPoints(continuousDays);
        
        // 5. 创建签到记录
        SignInRecord record = new SignInRecord();
        record.setUserId(userId);
        record.setSignDate(today);
        record.setContinuousDays(continuousDays);
        record.setPointsEarned(points);
        signInRecordMapper.insert(record);
        
        // 6. 增加积分
        String description = String.format("签到获得积分，连续签到%d天", continuousDays);
        pointsService.addPoints(userId, points, "sign", description, null);
        
        // 7. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("continuousDays", continuousDays);
        result.put("pointsEarned", points);
        result.put("message", String.format("签到成功！连续签到%d天，获得%d积分", continuousDays, points));
        
        // 连续签到7天额外奖励提示
        if (continuousDays == 7) {
            result.put("bonusMessage", "恭喜！连续签到7天，额外获得奖励积分！");
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getSignInStatus(Long userId) {
        LocalDate today = LocalDate.now();
        
        // 检查今日是否已签到
        SignInRecord todayRecord = signInRecordMapper.selectByUserIdAndDate(userId, today);
        boolean signedToday = todayRecord != null;
        
        // 获取最近签到记录
        SignInRecord latestRecord = signInRecordMapper.selectLatestByUserId(userId);
        
        // 计算连续签到天数
        int continuousDays = 0;
        if (latestRecord != null) {
            if (signedToday) {
                continuousDays = latestRecord.getContinuousDays();
            } else {
                LocalDate lastSignDate = latestRecord.getSignDate();
                long daysBetween = ChronoUnit.DAYS.between(lastSignDate, today);
                if (daysBetween == 1) {
                    continuousDays = latestRecord.getContinuousDays();
                }
            }
        }
        
        // 统计总签到天数
        int totalSignDays = signInRecordMapper.countByUserId(userId);
        
        Map<String, Object> status = new HashMap<>();
        status.put("signedToday", signedToday);
        status.put("continuousDays", continuousDays);
        status.put("totalSignDays", totalSignDays);
        
        if (!signedToday) {
            int nextPoints = calculateSignInPoints(continuousDays + 1);
            status.put("nextPoints", nextPoints);
            status.put("message", String.format("今日未签到，签到可获得%d积分", nextPoints));
        } else {
            status.put("message", String.format("今日已签到，连续签到%d天", continuousDays));
        }
        
        return status;
    }
    
    @Override
    public Map<String, Object> getSignInRecords(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<SignInRecord> records = signInRecordMapper.selectByUserId(userId, offset, pageSize);
        int total = signInRecordMapper.countByUserId(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        
        return result;
    }
    
    @Override
    public Integer calculateSignInPoints(Integer continuousDays) {
        // 基础签到积分
        int basePoints = 10;
        
        // 连续签到奖励
        if (continuousDays >= 7 && continuousDays % 7 == 0) {
            // 每连续签到7天，额外奖励50积分
            return basePoints + 50;
        }
        
        // 连续签到额外加成（可选）
        if (continuousDays >= 30) {
            return basePoints + 5; // 连续30天以上，每天额外5积分
        } else if (continuousDays >= 14) {
            return basePoints + 3; // 连续14天以上，每天额外3积分
        } else if (continuousDays >= 7) {
            return basePoints + 2; // 连续7天以上，每天额外2积分
        }
        
        return basePoints;
    }
}
