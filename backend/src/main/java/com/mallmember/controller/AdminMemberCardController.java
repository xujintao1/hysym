package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.dto.BatchRechargeDTO;
import com.mallmember.service.MemberCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台管理 - 会员卡管理控制器
 * 用于管理员对用户会员卡进行操作（如批量充值）
 */
@Slf4j
@Tag(name = "后台管理-会员卡管理", description = "会员卡管理相关接口（管理员使用）")
@RestController
@RequestMapping("/api/admin/member-card")
@RequiredArgsConstructor
public class AdminMemberCardController {

    private final MemberCardService memberCardService;

    /**
     * 单个用户平台充值
     */
    @Operation(summary = "单个用户平台充值", description = "给指定用户的会员卡充值（平台赠送）")
    @PostMapping("/recharge")
    public Result<Map<String, Object>> platformRecharge(
            @RequestParam Long userId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false, defaultValue = "OTHER") String type,
            @RequestParam(required = false, defaultValue = "管理员充值") String remark) {
        try {
            Long operatorId = UserContext.getUserId();
            log.info("管理员{}给用户{}平台充值{}元", operatorId, userId, amount);
            
            String transactionNo = memberCardService.platformRecharge(userId, amount, type, remark, operatorId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("transactionNo", transactionNo);
            result.put("userId", userId);
            result.put("amount", amount);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("平台充值失败: userId={}, error={}", userId, e.getMessage());
            return Result.error("充值失败：" + e.getMessage());
        }
    }

    /**
     * 批量平台充值（用于中奖用户批量发放奖励）
     */
    @Operation(summary = "批量平台充值", description = "批量给多个用户充值，用于抽奖奖励、活动奖励等场景")
    @PostMapping("/batch-recharge")
    public Result<Map<String, Object>> batchPlatformRecharge(@RequestBody BatchRechargeDTO dto) {
        try {
            Long operatorId = UserContext.getUserId();
            log.info("管理员{}发起批量充值: 用户数={}, 单人金额={}, 类型={}", 
                    operatorId, dto.getUserIds().size(), dto.getAmount(), dto.getType());
            
            // 参数校验
            if (dto.getUserIds() == null || dto.getUserIds().isEmpty()) {
                return Result.error("用户列表不能为空");
            }
            if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("充值金额必须大于0");
            }
            
            int successCount = memberCardService.batchPlatformRecharge(
                    dto.getUserIds(), 
                    dto.getAmount(), 
                    dto.getType(), 
                    dto.getRemark(), 
                    operatorId
            );
            
            int totalCount = dto.getUserIds().size();
            int failCount = totalCount - successCount;
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("totalCount", totalCount);
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("totalAmount", dto.getAmount().multiply(new BigDecimal(successCount)));
            result.put("message", String.format("批量充值完成：成功%d人，失败%d人", successCount, failCount));
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量充值失败: error={}", e.getMessage());
            return Result.error("批量充值失败：" + e.getMessage());
        }
    }
}
