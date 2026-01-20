package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.OrderPayRequestDTO;
import com.mallmember.dto.PaymentDTO;
import com.mallmember.dto.RechargeRequestDTO;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.Order;
import com.mallmember.entity.PaymentOrder;
import com.mallmember.entity.PaymentRecord;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.context.UserContext;
import com.mallmember.service.IPaymentService;
import com.mallmember.service.WxPaymentService;
import com.mallmember.vo.PaymentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;

/**
 * 支付控制器
 * 处理微信支付、会员卡充值、订单支付等
 */
@Slf4j
@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    
    @Autowired
    private IPaymentService paymentService;
    
    @Autowired
    private WxPaymentService wxPaymentService;
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 统一下单
     */
    @PostMapping("/unifiedorder")
    public Result<PaymentVO> unifiedOrder(@Valid @RequestBody PaymentDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            PaymentVO vo = paymentService.unifiedOrder(dto.getOrderId(), userId);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("统一下单失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 支付回调（旧接口，已废弃，转发到新接口）
     */
    @PostMapping("/notify")
    public String payNotify(@RequestBody String xmlData) {
        log.info("旧回调接口收到请求，转发到WxPaymentService");
        // 直接调用新的微信支付服务处理
        return wxPaymentService.handlePayNotify(xmlData);
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/query/{paymentNo}")
    public Result<PaymentRecord> queryPayment(@PathVariable String paymentNo) {
        try {
            PaymentRecord record = paymentService.queryPayment(paymentNo);
            return Result.success(record);
        } catch (Exception e) {
            log.error("查询支付状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 关闭订单
     */
    @PostMapping("/close/{orderId}")
    public Result<String> closeOrder(@PathVariable Long orderId) {
        try {
            paymentService.closeOrder(orderId);
            return Result.success("关闭成功");
        } catch (Exception e) {
            log.error("关闭订单失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取支付记录列表（分页）
     */
    @GetMapping("/list")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<PaymentRecord>> getPaymentList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String transactionId,
            @RequestParam(required = false) String paymentMethod) {
        try {
            // 返回空分页数据
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<PaymentRecord> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size, 0);
            page.setRecords(new java.util.ArrayList<>());
            
            return Result.success(page);
        } catch (Exception e) {
            log.error("获取支付记录列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    // ==================== 微信支付相关接口 ====================

    /**
     * 会员卡充值 - 创建微信支付订单
     */
    @PostMapping("/recharge")
    public Result<Map<String, String>> recharge(@RequestBody RechargeRequestDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 查询用户会员卡
            MemberCard memberCard = memberCardMapper.selectByUserId(userId);
            if (memberCard == null) {
                return Result.error("未找到会员卡，请先开通");
            }
            
            // 创建充值支付订单
            Map<String, String> payParams = wxPaymentService.createRechargeOrder(
                userId, 
                memberCard.getId(), 
                dto.getAmount(), 
                dto.getOpenid()
            );
            
            return Result.success(payParams);
        } catch (Exception e) {
            log.error("创建充值订单失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 订单支付 - 支持微信支付和会员卡余额支付
     */
    @PostMapping("/order/pay")
    public Result<Map<String, String>> payOrder(@RequestBody OrderPayRequestDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        try {
            // 查询订单
            Order order = orderMapper.selectById(dto.getOrderId());
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (!order.getUserId().equals(userId)) {
                return Result.error("无权操作此订单");
            }
            
            // 根据支付方式处理
            if ("BALANCE".equals(dto.getPaymentMethod())) {
                // 会员卡余额支付
                boolean success = wxPaymentService.payOrderWithBalance(
                    userId, 
                    order.getId(), 
                    order.getOrderNo(), 
                    order.getPayAmount()
                );
                if (success) {
                    Map<String, String> result = new java.util.HashMap<>();
                    result.put("status", "success");
                    result.put("message", "支付成功");
                    return Result.success(result);
                } else {
                    return Result.error("支付失败");
                }
            } else {
                // 微信支付
                Map<String, String> payParams = wxPaymentService.createOrderPayment(
                    userId, 
                    order.getId(), 
                    order.getOrderNo(), 
                    order.getPayAmount(), 
                    dto.getOpenid()
                );
                return Result.success(payParams);
            }
        } catch (Exception e) {
            log.error("订单支付失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 微信支付回调（新接口）
     */
    @PostMapping("/wx/notify")
    public String wxPayNotify(@RequestBody String xmlData) {
        log.info("收到微信支付回调");
        return wxPaymentService.handlePayNotify(xmlData);
    }

    /**
     * 微信退款回调
     */
    @PostMapping("/wx/refund/notify")
    public String wxRefundNotify(@RequestBody String xmlData) {
        log.info("收到微信退款回调");
        return wxPaymentService.handleRefundNotify(xmlData);
    }

    /**
     * 查询支付订单状态
     */
    @GetMapping("/status/{paymentNo}")
    public Result<PaymentOrder> getPaymentStatus(@PathVariable String paymentNo) {
        try {
            PaymentOrder order = wxPaymentService.getPaymentOrder(paymentNo);
            if (order == null) {
                return Result.error("支付订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            log.error("查询支付状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 申请退款（会员卡退款）
     */
    @PostMapping("/refund")
    public Result<String> refund(
            @RequestParam String paymentNo,
            @RequestParam java.math.BigDecimal amount,
            @RequestParam String reason) {
        try {
            boolean success = wxPaymentService.refund(paymentNo, amount, reason);
            if (success) {
                return Result.success("退款申请成功");
            } else {
                return Result.error("退款申请失败");
            }
        } catch (Exception e) {
            log.error("退款申请失败", e);
            return Result.error(e.getMessage());
        }
    }
}
