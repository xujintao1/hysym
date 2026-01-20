package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mallmember.dto.CashierPayDTO;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberCardTransaction;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.Order;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.MemberCardTransactionMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.service.CashierService;
import com.mallmember.service.MemberCardService;
import com.mallmember.vo.MemberCardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 收银台服务实现
 */
@Slf4j
@Service
public class CashierServiceImpl implements CashierService {

    @Autowired
    private MemberCardMapper memberCardMapper;
    
    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private MemberCardTransactionMapper transactionMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private MemberCardService memberCardService;

    @Override
    public MemberCardVO scanMemberCard(String code) {
        log.info("扫描会员卡: code={}", code);
        
        try {
            String cardNo = code;
            
            // 尝试解析二维码JSON
            if (code.startsWith("{")) {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    Map<String, Object> qrData = mapper.readValue(code, Map.class);
                    cardNo = (String) qrData.get("cardNo");
                } catch (Exception e) {
                    log.warn("解析二维码失败，使用原始code作为卡号");
                }
            }
            
            // 查询会员卡
            QueryWrapper<MemberCard> wrapper = new QueryWrapper<>();
            wrapper.eq("card_no", cardNo);
            MemberCard card = memberCardMapper.selectOne(wrapper);
            
            if (card == null) {
                throw new RuntimeException("未找到会员卡");
            }
            
            if (card.getStatus() != 1) {
                throw new RuntimeException("会员卡状态异常");
            }
            
            // 查询用户信息
            MemberUser user = memberUserMapper.selectById(card.getUserId());
            
            // 组装VO
            MemberCardVO vo = new MemberCardVO();
            BeanUtils.copyProperties(card, vo);
            if (user != null) {
                vo.setUserName(user.getNickname());
            }
            
            return vo;
        } catch (Exception e) {
            log.error("扫描会员卡失败", e);
            throw new RuntimeException("扫描会员卡失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cashierPay(CashierPayDTO payDTO) {
        log.info("收银台支付: amount={}, paymentMethod={}, cardNo={}", 
            payDTO.getAmount(), payDTO.getPaymentMethod(), payDTO.getCardNo());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            if ("CARD".equals(payDTO.getPaymentMethod())) {
                // 会员卡支付
                if (payDTO.getUserId() == null) {
                    throw new RuntimeException("用户ID不能为空");
                }
                
                // 调用会员卡消费接口
                String transactionNo = memberCardService.consume(
                    payDTO.getUserId(),
                    payDTO.getAmount(),
                    null,
                    payDTO.getRemark() != null ? payDTO.getRemark() : "收银台-会员卡支付"
                );
                
                result.put("transactionNo", transactionNo);
                result.put("paymentMethod", "CARD");
                result.put("message", "会员卡支付成功");
                
            } else if ("WECHAT".equals(payDTO.getPaymentMethod())) {
                // 微信支付（这里简化处理，实际需要调用微信支付API）
                String transactionNo = "WX" + System.currentTimeMillis();
                
                // TODO: 调用微信支付API
                
                result.put("transactionNo", transactionNo);
                result.put("paymentMethod", "WECHAT");
                result.put("message", "微信支付成功");
                
            } else {
                throw new RuntimeException("不支持的支付方式");
            }
            
            result.put("success", true);
            result.put("amount", payDTO.getAmount());
            result.put("time", DateTimeUtil.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return result;
        } catch (Exception e) {
            log.error("收银支付失败", e);
            throw new RuntimeException("支付失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> verifyPickupCode(String pickupCode) {
        log.info("核销提货码: pickupCode={}", pickupCode);
        
        try {
            // 查询订单
            QueryWrapper<Order> wrapper = new QueryWrapper<>();
            wrapper.eq("pickup_code", pickupCode);
            Order order = orderMapper.selectOne(wrapper);
            
            // 检查核销码有效期
            if (order != null && order.getPickupExpireTime() != null) {
                if (LocalDateTime.now().isAfter(order.getPickupExpireTime())) {
                    throw new RuntimeException("核销码已过期，请联系客服");
                }
            }
            
            if (order == null) {
                throw new RuntimeException("提货码不存在");
            }
            
            // 订单状态必须是待核销(2)
            if (order.getOrderStatus() != 2) {
                throw new RuntimeException("订单状态不正确，无法核销");
            }
            
            // 核销：更新订单状态为已完成
            order.setOrderStatus(4);
            order.setUpdateTime(DateTimeUtil.now());
            orderMapper.updateById(order);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("orderId", order.getId());
            result.put("orderNo", order.getOrderNo());
            result.put("amount", order.getPayAmount());
            result.put("message", "核销成功");
            
            log.info("提货码核销成功: orderId={}, pickupCode={}", order.getId(), pickupCode);
            return result;
        } catch (Exception e) {
            log.error("核销提货码失败", e);
            throw new RuntimeException("核销失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTodayStatistics() {
        try {
            LocalDate today = LocalDate.now();
            LocalDateTime startOfDay = today.atStartOfDay();
            LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
            
            // 查询今日交易记录（只统计消费类型）
            QueryWrapper<MemberCardTransaction> wrapper = new QueryWrapper<>();
            wrapper.ge("created_at", startOfDay);
            wrapper.lt("created_at", endOfDay);
            wrapper.eq("transaction_type", 2); // 只统计消费
            List<MemberCardTransaction> transactions = transactionMapper.selectList(wrapper);
            
            // 统计
            BigDecimal todayAmount = BigDecimal.ZERO;
            BigDecimal cardAmount = BigDecimal.ZERO;
            BigDecimal wechatAmount = BigDecimal.ZERO;
            int todayCount = transactions.size();
            
            for (MemberCardTransaction trans : transactions) {
                BigDecimal amount = trans.getAmount();
                todayAmount = todayAmount.add(amount);
                
                if ("CARD".equals(trans.getPaymentMethod())) {
                    cardAmount = cardAmount.add(amount);
                } else if ("WECHAT".equals(trans.getPaymentMethod())) {
                    wechatAmount = wechatAmount.add(amount);
                }
            }
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("todayAmount", todayAmount);
            statistics.put("todayCount", todayCount);
            statistics.put("cardAmount", cardAmount);
            statistics.put("wechatAmount", wechatAmount);
            
            return statistics;
        } catch (Exception e) {
            log.error("获取今日统计失败", e);
            return new HashMap<>();
        }
    }

    @Override
    public Map<String, Object> getCashierRecords(String startDate, String endDate, 
                                                  String paymentMethod, Integer page, Integer size) {
        try {
            QueryWrapper<MemberCardTransaction> wrapper = new QueryWrapper<>();
            
            // 处理日期查询 - 将日期字符串转换为LocalDateTime范围
            if (startDate != null && !startDate.isEmpty()) {
                LocalDateTime startDateTime = LocalDate.parse(startDate).atStartOfDay(); // 2025-11-28 00:00:00
                wrapper.ge("created_at", startDateTime);
            }
            if (endDate != null && !endDate.isEmpty()) {
                LocalDateTime endDateTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay(); // 2025-11-29 00:00:00
                wrapper.lt("created_at", endDateTime);
            }
            if (paymentMethod != null && !paymentMethod.isEmpty()) {
                wrapper.eq("payment_method", paymentMethod);
            }
            
            // 只查询消费类型的交易记录（transaction_type = 2）
            wrapper.eq("transaction_type", 2);
            wrapper.orderByDesc("created_at");
            
            List<MemberCardTransaction> transactions = transactionMapper.selectList(wrapper);
            
            // 关联查询会员卡号
            List<Map<String, Object>> records = new java.util.ArrayList<>();
            for (MemberCardTransaction trans : transactions) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", trans.getId());
                record.put("transactionNo", trans.getTransactionNo());
                record.put("amount", trans.getAmount());
                record.put("paymentMethod", trans.getPaymentMethod());
                record.put("createdAt", trans.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                record.put("remark", trans.getRemark());
                
                // 查询会员卡号
                if (trans.getCardId() != null) {
                    MemberCard card = memberCardMapper.selectById(trans.getCardId());
                    if (card != null) {
                        record.put("cardNo", card.getCardNo());
                    }
                }
                
                records.add(record);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", records.size());
            
            log.info("查询收银记录: startDate={}, endDate={}, 记录数={}", startDate, endDate, records.size());
            return result;
        } catch (Exception e) {
            log.error("获取收银记录失败", e);
            return new HashMap<>();
        }
    }
}
