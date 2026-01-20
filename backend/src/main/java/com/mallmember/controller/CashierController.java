package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.CashierPayDTO;
import com.mallmember.service.CashierService;
import com.mallmember.vo.MemberCardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 收银台控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/cashier")
@CrossOrigin
public class CashierController {

    @Autowired
    private CashierService cashierService;

    /**
     * 扫描会员卡二维码
     */
    @PostMapping("/scan")
    public Result<MemberCardVO> scanMemberCard(@RequestBody Map<String, String> params) {
        try {
            String code = params.get("code");
            log.info("扫描会员卡: code={}", code);
            
            if (code == null || code.isEmpty()) {
                return Result.error("请输入卡号或扫描二维码");
            }
            
            MemberCardVO cardInfo = cashierService.scanMemberCard(code);
            
            if (cardInfo == null) {
                return Result.error("未找到会员卡信息");
            }
            
            return Result.success(cardInfo);
        } catch (Exception e) {
            log.error("扫描会员卡失败", e);
            return Result.error("扫描失败: " + e.getMessage());
        }
    }

    /**
     * 收银台支付
     */
    @PostMapping("/pay")
    public Result<Map<String, Object>> cashierPay(@RequestBody CashierPayDTO payDTO) {
        try {
            log.info("收银台支付: amount={}, paymentMethod={}, cardNo={}", 
                payDTO.getAmount(), payDTO.getPaymentMethod(), payDTO.getCardNo());
            
            Map<String, Object> result = cashierService.cashierPay(payDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("收银支付失败", e);
            return Result.error("支付失败: " + e.getMessage());
        }
    }

    /**
     * 核销提货码
     */
    @PostMapping("/verify-pickup")
    public Result<Map<String, Object>> verifyPickupCode(@RequestBody Map<String, String> params) {
        try {
            String pickupCode = params.get("pickupCode");
            log.info("核销提货码: pickupCode={}", pickupCode);
            
            if (pickupCode == null || pickupCode.isEmpty()) {
                return Result.error("请输入提货码");
            }
            
            Map<String, Object> result = cashierService.verifyPickupCode(pickupCode);
            return Result.success(result);
        } catch (Exception e) {
            log.error("核销提货码失败", e);
            return Result.error("核销失败: " + e.getMessage());
        }
    }

    /**
     * 获取今日收银统计
     */
    @GetMapping("/statistics/today")
    public Result<Map<String, Object>> getTodayStatistics() {
        try {
            Map<String, Object> statistics = cashierService.getTodayStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取今日统计失败", e);
            return Result.error("获取统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取收银记录
     */
    @GetMapping("/records")
    public Result<Map<String, Object>> getCashierRecords(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        try {
            Map<String, Object> records = cashierService.getCashierRecords(
                startDate, endDate, paymentMethod, page, size);
            return Result.success(records);
        } catch (Exception e) {
            log.error("获取收银记录失败", e);
            return Result.error("获取记录失败: " + e.getMessage());
        }
    }
}
