package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.service.IActivitySignupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 活动核销控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/activity")
public class ActivityVerifyController {

    @Autowired
    private IActivitySignupService signupService;

    /**
     * 核销活动券码
     * @param voucherCode 券码
     * @return 核销结果
     */
    @PostMapping("/verify/{voucherCode}")
    public Result<Map<String, Object>> verifyActivity(@PathVariable String voucherCode) {
        try {
            log.info("核销活动券码：voucherCode={}", voucherCode);
            
            Map<String, Object> result = signupService.verifyVoucherCode(voucherCode);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("核销失败：voucherCode={}, error={}", voucherCode, e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询券码信息（核销前预览）
     * @param voucherCode 券码
     * @return 券码信息
     */
    @GetMapping("/verify/preview/{voucherCode}")
    public Result<Map<String, Object>> previewVoucherCode(@PathVariable String voucherCode) {
        try {
            log.info("查询券码信息：voucherCode={}", voucherCode);
            
            Map<String, Object> info = signupService.getVoucherCodeInfo(voucherCode);
            
            return Result.success(info);
        } catch (Exception e) {
            log.error("查询券码信息失败：voucherCode={}, error={}", voucherCode, e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取活动核销统计
     * @param activityId 活动ID
     * @return 核销统计数据
     */
    @GetMapping("/{activityId}/verify/stats")
    public Result<Map<String, Object>> getVerifyStats(@PathVariable Long activityId) {
        try {
            log.info("查询活动核销统计：activityId={}", activityId);
            
            Map<String, Object> stats = signupService.getActivityVerifyStats(activityId);
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("查询核销统计失败：activityId={}, error={}", activityId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
