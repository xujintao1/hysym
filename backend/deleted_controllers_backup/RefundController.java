package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.ApplyRefundDTO;
import com.mallmember.entity.RefundRecord;
import com.mallmember.service.IRefundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 退款控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/refund")
public class RefundController {
    
    @Autowired
    private IRefundService refundService;

    /**
     * 申请退款
     */
    @PostMapping("/apply")
    public Result<RefundRecord> applyRefund(@Valid @RequestBody ApplyRefundDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            RefundRecord record = refundService.applyRefund(dto, userId);
            return Result.success(record);
        } catch (Exception e) {
            log.error("申请退款失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核退款
     */
    @PutMapping("/{id}/approve")
    public Result<String> approveRefund(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam String remark,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            refundService.approveRefund(id, approved, remark, userId);
            return Result.success("审核成功");
        } catch (Exception e) {
            log.error("审核退款失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 退款回调
     */
    @PostMapping("/notify")
    public String refundNotify(@RequestBody String xmlData) {
        try {
            boolean success = refundService.handleRefundNotify(xmlData);
            return success ? "SUCCESS" : "FAIL";
        } catch (Exception e) {
            log.error("退款回调处理失败", e);
            return "FAIL";
        }
    }

    /**
     * 查询退款记录列表
     */
    @GetMapping("/list/{orderId}")
    public Result<List<RefundRecord>> getRefundList(@PathVariable Long orderId) {
        try {
            List<RefundRecord> list = refundService.getRefundList(orderId);
            return Result.success(list);
        } catch (Exception e) {
            log.error("查询退款记录失败", e);
            return Result.error(e.getMessage());
        }
    }
}
