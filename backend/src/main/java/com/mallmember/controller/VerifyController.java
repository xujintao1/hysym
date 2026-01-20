package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.mallmember.common.Result;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.ActivitySignupRecord;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.ActivitySignupRecordMapper;
import com.mallmember.mapper.PromotionMapper;
import com.mallmember.entity.Promotion;
import com.mallmember.context.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 核销管理Controller - 使用现有的activity_signup_record表
 */
@Slf4j
@RestController
@RequestMapping("/api/verify")
@CrossOrigin
public class VerifyController {

    @Autowired
    private ActivitySignupRecordMapper signupMapper;
    
    @Autowired
    private MemberUserMapper userMapper;
    
    @Autowired
    private PromotionMapper promotionMapper;

    /**
     * 检查当前用户是否有核销权限
     */
    @GetMapping("/check-permission")
    public Result<Map<String, Object>> checkPermission() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录");
        }
        
        MemberUser user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Map<String, Object> data = new HashMap<>();
        String role = user.getRole();
        boolean hasPermission = "verifier".equals(role) || "admin".equals(role);
        data.put("hasPermission", hasPermission);
        data.put("role", role);
        
        return Result.success(data);
    }

    /**
     * 扫码获取报名信息
     */
    @GetMapping("/scan/{voucherCode}")
    public Result<Map<String, Object>> scanQrCode(@PathVariable String voucherCode) {
        // 检查核销权限
        Long verifierId = UserContext.getUserId();
        MemberUser verifier = userMapper.selectById(verifierId);
        if (verifier == null || (!"verifier".equals(verifier.getRole()) && !"admin".equals(verifier.getRole()))) {
            return Result.error("无核销权限");
        }
        
        // 查询报名信息
        ActivitySignupRecord signup = signupMapper.selectByVoucherCode(voucherCode);
        if (signup == null) {
            return Result.error("无效的二维码");
        }
        
        // 补充用户信息
        MemberUser user = userMapper.selectById(signup.getUserId());
        if (user != null) {
            signup.setUserName(user.getNickname());
            signup.setUserPhone(user.getPhone());
        }
        
        // 添加是否可核销的判断
        boolean canVerify = "approved".equals(signup.getSignupStatus()) && 
                           (signup.getIsCheckedIn() == null || !signup.getIsCheckedIn());
        
        // 通过临时Map返回额外字段（或在返回后前端处理）
        Map<String, Object> result = new HashMap<>();
        result.put("id", signup.getId());
        result.put("activityId", signup.getActivityId());
        result.put("activityTitle", signup.getActivityTitle());
        result.put("userId", signup.getUserId());
        result.put("userName", signup.getUserName());
        result.put("userPhone", signup.getUserPhone());
        result.put("voucherCode", signup.getVoucherCode());
        result.put("signupStatus", signup.getSignupStatus());
        result.put("isCheckedIn", signup.getIsCheckedIn());
        result.put("checkInTime", signup.getCheckInTime());
        result.put("pointsDeducted", signup.getPointsDeducted());
        result.put("createdAt", signup.getCreatedAt());
        result.put("canVerify", canVerify);
        if (!canVerify) {
            if (signup.getIsCheckedIn() != null && signup.getIsCheckedIn()) {
                result.put("reason", "该券码已核销");
            } else if ("cancelled".equals(signup.getSignupStatus())) {
                result.put("reason", "该报名已取消");
            } else {
                result.put("reason", "报名状态异常");
            }
        }
        
        return Result.success(result);
    }

    /**
     * 执行核销
     */
    @PostMapping("/confirm")
    public Result<String> confirmVerify(@RequestBody Map<String, Object> params) {
        Long signupId = Long.valueOf(params.get("signupId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        
        // 检查核销权限
        Long verifierId = UserContext.getUserId();
        MemberUser verifier = userMapper.selectById(verifierId);
        if (verifier == null || (!"verifier".equals(verifier.getRole()) && !"admin".equals(verifier.getRole()))) {
            return Result.error("无核销权限");
        }
        
        // 查询报名信息
        ActivitySignupRecord signup = signupMapper.selectById(signupId);
        if (signup == null) {
            return Result.error("报名信息不存在");
        }
        
        // 检查报名状态
        if (!"approved".equals(signup.getSignupStatus())) {
            return Result.error("该报名状态异常，无法核销（状态：" + signup.getSignupStatus() + "）");
        }
        
        // 检查是否已核销
        if (signup.getIsCheckedIn() != null && signup.getIsCheckedIn()) {
            return Result.error("该报名已核销，请勿重复操作");
        }
        
        // 执行核销
        UpdateWrapper<ActivitySignupRecord> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", signupId)
               .set("is_checked_in", 1)
               .set("check_in_time", LocalDateTime.now())
               .set("checked_by", verifierId)
               .set("remark", remark);
        
        int result = signupMapper.update(null, wrapper);
        
        if (result > 0) {
            log.info("✅ 核销成功 - 报名ID: {}, 核销人: {}", signupId, verifier.getNickname());
            return Result.success("核销成功");
        } else {
            return Result.error("核销失败");
        }
    }

    /**
     * 获取核销员今日统计
     */
    @GetMapping("/stats/today")
    public Result<Map<String, Object>> getTodayStats() {
        Long verifierId = UserContext.getUserId();
        
        int todayCount = signupMapper.countTodayCheckedIn(verifierId);
        
        // 统计累计核销数
        QueryWrapper<ActivitySignupRecord> totalWrapper = new QueryWrapper<>();
        totalWrapper.eq("is_checked_in", 1).eq("checked_by", verifierId);
        Long totalCount = signupMapper.selectCount(totalWrapper);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("todayVerified", todayCount);
        stats.put("totalVerified", totalCount != null ? totalCount : 0);
        
        return Result.success(stats);
    }
    
    /**
     * 获取有报名的活动列表（用于筛选）
     */
    @GetMapping("/activities")
    public Result<List<Promotion>> getActivities() {
        // 查询所有有报名记录的活动
        QueryWrapper<Promotion> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1)  // 只显示已上架的活动
               .orderByDesc("created_at");
        
        List<Promotion> list = promotionMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    /**
     * 获取待核销列表
     */
    @GetMapping("/pending-list")
    public Result<List<ActivitySignupRecord>> getPendingList(
            @RequestParam(required = false) Long activityId
    ) {
        // 检查核销权限
        Long verifierId = UserContext.getUserId();
        MemberUser verifier = userMapper.selectById(verifierId);
        if (verifier == null || (!"verifier".equals(verifier.getRole()) && !"admin".equals(verifier.getRole()))) {
            return Result.error("无核销权限");
        }
        
        QueryWrapper<ActivitySignupRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("is_checked_in", 0)
               .eq("signup_status", "approved");  // 只显示已通过的报名
        
        if (activityId != null) {
            wrapper.eq("activity_id", activityId);
        }
        
        wrapper.orderByDesc("created_at");
        
        List<ActivitySignupRecord> list = signupMapper.selectList(wrapper);
        
        // 补充用户信息和活动信息
        for (ActivitySignupRecord signup : list) {
            MemberUser user = userMapper.selectById(signup.getUserId());
            if (user != null) {
                signup.setUserName(user.getNickname());
                signup.setUserPhone(user.getPhone());
            }
            // 活动标题通过关联查询获取
            ActivitySignupRecord withTitle = signupMapper.selectByVoucherCode(signup.getVoucherCode());
            if (withTitle != null) {
                signup.setActivityTitle(withTitle.getActivityTitle());
            }
        }
        
        return Result.success(list);
    }
    
    /**
     * 获取核销记录（核销员自己的）
     */
    @GetMapping("/my-records")
    public Result<Map<String, Object>> getMyRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size
    ) {
        Long verifierId = UserContext.getUserId();
        if (verifierId == null) {
            return Result.error("未登录");
        }
        
        QueryWrapper<ActivitySignupRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("is_checked_in", 1)
               .eq("checked_by", verifierId)
               .orderByDesc("check_in_time");
        
        // 简单分页
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<ActivitySignupRecord> records = signupMapper.selectList(wrapper);
        
        // 补充信息
        for (ActivitySignupRecord signup : records) {
            MemberUser user = userMapper.selectById(signup.getUserId());
            if (user != null) {
                signup.setUserName(user.getNickname());
                signup.setUserPhone(user.getPhone());
            }
            ActivitySignupRecord withTitle = signupMapper.selectByVoucherCode(signup.getVoucherCode());
            if (withTitle != null) {
                signup.setActivityTitle(withTitle.getActivityTitle());
            }
        }
        
        // 统计数据
        int todayCount = signupMapper.countTodayCheckedIn(verifierId);
        
        QueryWrapper<ActivitySignupRecord> totalWrapper = new QueryWrapper<>();
        totalWrapper.eq("is_checked_in", 1).eq("checked_by", verifierId);
        Long totalCount = signupMapper.selectCount(totalWrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("todayCount", todayCount);
        result.put("totalCount", totalCount);
        
        return Result.success(result);
    }
}
