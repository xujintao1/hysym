package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.ReceiveCouponDTO;
import com.mallmember.service.IUserCouponService;
import com.mallmember.vo.UserCouponVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户优惠券控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user-coupon")
public class UserCouponController {
    
    @Autowired
    private IUserCouponService userCouponService;

    /**
     * 领取优惠券
     */
    @PostMapping("/receive")
    public Result<String> receiveCoupon(@Valid @RequestBody ReceiveCouponDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            userCouponService.receiveCoupon(dto.getCouponId(), userId);
            return Result.success("领取成功");
        } catch (Exception e) {
            log.error("领取优惠券失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 我的优惠券列表
     */
    @GetMapping("/my-list")
    public Result<List<UserCouponVO>> getMyCoupons(
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            List<UserCouponVO> list = userCouponService.getMyCoupons(userId, status);
            return Result.success(list);
        } catch (Exception e) {
            log.error("查询我的优惠券失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取可用优惠券
     * @param orderAmount 订单金额
     * @param shopIds 店铺ID列表（逗号分隔），用于筛选店铺券
     */
    @GetMapping("/available")
    public Result<List<UserCouponVO>> getAvailableCoupons(
            @RequestParam BigDecimal orderAmount,
            @RequestParam(required = false) String shopIds,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            List<UserCouponVO> list = userCouponService.getAvailableCoupons(userId, orderAmount, shopIds);
            return Result.success(list);
        } catch (Exception e) {
            log.error("查询可用优惠券失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取领券中心已领取优惠券计数
     * 只统计从领券中心领取的（排除积分兑换），用于判断是否达到限领上限
     */
    @GetMapping("/center-received-count")
    public Result<Map<Long, Integer>> getCenterReceivedCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            Map<Long, Integer> countMap = userCouponService.getCenterReceivedCount(userId);
            return Result.success(countMap);
        } catch (Exception e) {
            log.error("查询领券中心已领取计数失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 通过会员ID获取优惠券列表（用于管理后台）
     */
    @GetMapping("/member/{userId}")
    public Result<List<UserCouponVO>> getMemberCoupons(
            @PathVariable Long userId,
            @RequestParam(required = false) String status) {
        try {
            // 将status字符串转换为Integer
            Integer statusCode = null;
            if (status != null && !status.isEmpty()) {
                if ("available".equals(status)) {
                    statusCode = 0; // 未使用
                } else if ("used".equals(status)) {
                    statusCode = 1; // 已使用
                } else if ("expired".equals(status)) {
                    statusCode = 2; // 已过期
                }
            }
            List<UserCouponVO> list = userCouponService.getMyCoupons(userId, statusCode);
            return Result.success(list);
        } catch (Exception e) {
            log.error("查询会员优惠券失败", e);
            return Result.error(e.getMessage());
        }
    }
}
