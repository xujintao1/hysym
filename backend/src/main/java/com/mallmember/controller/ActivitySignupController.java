package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.ActivitySignupRecord;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.ActivitySignupRecordMapper;
import com.mallmember.mapper.MemberUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.*;

/**
 * 活动报名管理Controller - 后台管理系统使用
 */
@Slf4j
@RestController
@RequestMapping("/api/activity-signup")
@CrossOrigin
public class ActivitySignupController {

    @Autowired
    private ActivitySignupRecordMapper signupMapper;
    
    @Autowired
    private MemberUserMapper userMapper;

    /**
     * 分页查询报名记录
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getSignupList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long verifierId,
            @RequestParam(required = false) Integer isCheckedIn,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String voucherCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        Page<ActivitySignupRecord> page = new Page<>(current, size);
        QueryWrapper<ActivitySignupRecord> wrapper = new QueryWrapper<>();
        
        // 活动筛选
        if (activityId != null) {
            wrapper.eq("activity_id", activityId);
        }
        
        // 核销员筛选
        if (verifierId != null) {
            wrapper.eq("checked_by", verifierId);
        }
        
        // 核销状态筛选
        if (isCheckedIn != null) {
            wrapper.eq("is_checked_in", isCheckedIn);
        }
        
        // 券码筛选
        if (voucherCode != null && !voucherCode.isEmpty()) {
            wrapper.like("voucher_code", voucherCode);
        }
        
        // 日期范围
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge("created_at", startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le("created_at", endDate + " 23:59:59");
        }
        
        wrapper.orderByDesc("created_at");
        
        Page<ActivitySignupRecord> result = signupMapper.selectPage(page, wrapper);
        
        // 补充用户信息和核销员信息
        for (ActivitySignupRecord record : result.getRecords()) {
            // 用户信息
            MemberUser user = userMapper.selectById(record.getUserId());
            if (user != null) {
                record.setUserName(user.getNickname());
                record.setUserPhone(user.getPhone());
            }
            
            // 核销员信息
            if (record.getCheckedBy() != null) {
                MemberUser verifier = userMapper.selectById(record.getCheckedBy());
                if (verifier != null) {
                    record.setVerifierName(verifier.getNickname());
                }
            }
            
            // 活动标题
            ActivitySignupRecord withTitle = signupMapper.selectByVoucherCode(record.getVoucherCode());
            if (withTitle != null) {
                record.setActivityTitle(withTitle.getActivityTitle());
            }
        }
        
        // 关键词搜索（用户名/手机号）- 后端过滤
        if (keyword != null && !keyword.isEmpty()) {
            List<ActivitySignupRecord> filtered = new ArrayList<>();
            for (ActivitySignupRecord record : result.getRecords()) {
                if ((record.getUserName() != null && record.getUserName().contains(keyword)) ||
                    (record.getUserPhone() != null && record.getUserPhone().contains(keyword))) {
                    filtered.add(record);
                }
            }
            result.setRecords(filtered);
            result.setTotal(filtered.size());
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    /**
     * 获取报名统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getSignupStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 累计报名
        Long totalSignups = signupMapper.selectCount(null);
        stats.put("totalSignups", totalSignups);
        
        // 待核销
        QueryWrapper<ActivitySignupRecord> pendingWrapper = new QueryWrapper<>();
        pendingWrapper.eq("is_checked_in", 0);
        Long pendingVerify = signupMapper.selectCount(pendingWrapper);
        stats.put("pendingVerify", pendingVerify);
        
        // 已核销
        QueryWrapper<ActivitySignupRecord> verifiedWrapper = new QueryWrapper<>();
        verifiedWrapper.eq("is_checked_in", 1);
        Long verified = signupMapper.selectCount(verifiedWrapper);
        stats.put("verified", verified);
        
        // 今日报名
        QueryWrapper<ActivitySignupRecord> todayWrapper = new QueryWrapper<>();
        todayWrapper.ge("created_at", LocalDate.now().atStartOfDay());
        Long todaySignups = signupMapper.selectCount(todayWrapper);
        stats.put("todaySignups", todaySignups);
        
        return Result.success(stats);
    }

    /**
     * 获取核销统计数据
     */
    @GetMapping("/verify-stats")
    public Result<Map<String, Object>> getVerifyStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        
        // 今日核销
        QueryWrapper<ActivitySignupRecord> todayWrapper = new QueryWrapper<>();
        todayWrapper.eq("is_checked_in", 1)
                   .ge("check_in_time", todayStart);
        Long todayVerified = signupMapper.selectCount(todayWrapper);
        stats.put("todayVerified", todayVerified);
        
        // 本周核销
        LocalDate weekStart = today.with(WeekFields.of(Locale.CHINA).dayOfWeek(), 1);
        QueryWrapper<ActivitySignupRecord> weekWrapper = new QueryWrapper<>();
        weekWrapper.eq("is_checked_in", 1)
                  .ge("check_in_time", weekStart.atStartOfDay());
        Long weekVerified = signupMapper.selectCount(weekWrapper);
        stats.put("weekVerified", weekVerified);
        
        // 本月核销
        LocalDate monthStart = today.withDayOfMonth(1);
        QueryWrapper<ActivitySignupRecord> monthWrapper = new QueryWrapper<>();
        monthWrapper.eq("is_checked_in", 1)
                   .ge("check_in_time", monthStart.atStartOfDay());
        Long monthVerified = signupMapper.selectCount(monthWrapper);
        stats.put("monthVerified", monthVerified);
        
        // 累计核销
        QueryWrapper<ActivitySignupRecord> totalWrapper = new QueryWrapper<>();
        totalWrapper.eq("is_checked_in", 1);
        Long totalVerified = signupMapper.selectCount(totalWrapper);
        stats.put("totalVerified", totalVerified);
        
        return Result.success(stats);
    }

    /**
     * 获取报名&核销趋势数据
     */
    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrendData(
            @RequestParam(defaultValue = "7") Integer days
    ) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> signupData = new ArrayList<>();
        List<Long> verifyData = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.getMonthValue() + "/" + date.getDayOfMonth());
            
            // 当天报名数
            QueryWrapper<ActivitySignupRecord> signupWrapper = new QueryWrapper<>();
            signupWrapper.ge("created_at", date.atStartOfDay())
                        .lt("created_at", date.plusDays(1).atStartOfDay());
            Long signupCount = signupMapper.selectCount(signupWrapper);
            signupData.add(signupCount);
            
            // 当天核销数
            QueryWrapper<ActivitySignupRecord> verifyWrapper = new QueryWrapper<>();
            verifyWrapper.eq("is_checked_in", 1)
                        .ge("check_in_time", date.atStartOfDay())
                        .lt("check_in_time", date.plusDays(1).atStartOfDay());
            Long verifyCount = signupMapper.selectCount(verifyWrapper);
            verifyData.add(verifyCount);
        }
        
        result.put("dates", dates);
        result.put("signupData", signupData);
        result.put("verifyData", verifyData);
        
        return Result.success(result);
    }

    /**
     * 获取核销员绩效排行
     */
    @GetMapping("/verifier-rank")
    public Result<List<Map<String, Object>>> getVerifierRank() {
        List<Map<String, Object>> rankList = new ArrayList<>();
        
        // 获取所有核销员
        QueryWrapper<MemberUser> verifierWrapper = new QueryWrapper<>();
        verifierWrapper.eq("role", "verifier").or().eq("role", "admin");
        List<MemberUser> verifiers = userMapper.selectList(verifierWrapper);
        
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(WeekFields.of(Locale.CHINA).dayOfWeek(), 1);
        LocalDate monthStart = today.withDayOfMonth(1);
        
        for (MemberUser verifier : verifiers) {
            Map<String, Object> rank = new HashMap<>();
            rank.put("verifierId", verifier.getId());
            rank.put("verifierName", verifier.getNickname() != null ? verifier.getNickname() : verifier.getPhone());
            
            // 今日
            QueryWrapper<ActivitySignupRecord> todayWrapper = new QueryWrapper<>();
            todayWrapper.eq("checked_by", verifier.getId())
                       .eq("is_checked_in", 1)
                       .ge("check_in_time", today.atStartOfDay());
            rank.put("todayCount", signupMapper.selectCount(todayWrapper));
            
            // 本周
            QueryWrapper<ActivitySignupRecord> weekWrapper = new QueryWrapper<>();
            weekWrapper.eq("checked_by", verifier.getId())
                      .eq("is_checked_in", 1)
                      .ge("check_in_time", weekStart.atStartOfDay());
            rank.put("weekCount", signupMapper.selectCount(weekWrapper));
            
            // 本月
            QueryWrapper<ActivitySignupRecord> monthWrapper = new QueryWrapper<>();
            monthWrapper.eq("checked_by", verifier.getId())
                       .eq("is_checked_in", 1)
                       .ge("check_in_time", monthStart.atStartOfDay());
            rank.put("monthCount", signupMapper.selectCount(monthWrapper));
            
            // 累计
            QueryWrapper<ActivitySignupRecord> totalWrapper = new QueryWrapper<>();
            totalWrapper.eq("checked_by", verifier.getId())
                       .eq("is_checked_in", 1);
            rank.put("totalCount", signupMapper.selectCount(totalWrapper));
            
            rankList.add(rank);
        }
        
        // 按本月核销数排序
        rankList.sort((a, b) -> {
            Long countA = (Long) a.get("monthCount");
            Long countB = (Long) b.get("monthCount");
            return countB.compareTo(countA);
        });
        
        return Result.success(rankList);
    }
}
