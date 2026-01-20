package com.mallmember.service.impl;

import com.mallmember.entity.Order;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.service.DingtalkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 钉钉消息通知服务
 * 用于发送各类业务通知到钉钉
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DingtalkNotificationServiceImpl {

    private final DingtalkService dingtalkService;
    private final ShopMapper shopMapper;
    private final MemberUserMapper memberUserMapper;

    /**
     * 发送新订单通知
     */
    public void sendNewOrderNotice(Order order) {
        try {
            // 获取店铺信息和商户钉钉用户ID
            Shop shop = shopMapper.selectById(order.getShopId());
            if (shop == null) {
                log.warn("店铺不存在: {}", order.getShopId());
                return;
            }
            
            // 获取店铺绑定的商户用户的钉钉ID
            String dingtalkUserId = getDingtalkUserIdByShopId(order.getShopId());
            if (dingtalkUserId == null) {
                log.warn("店铺未绑定钉钉用户: {}", order.getShopId());
                return;
            }
            
            String title = "【新订单】";
            String content = String.format(
                "店铺：%s\n订单号：%s\n金额：¥%.2f\n时间：%s\n\n请及时处理订单！",
                shop.getShopName(),
                order.getOrderNo(),
                order.getActualAmount(),
                order.getCreateTime()
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("新订单通知发送成功: orderId={}", order.getId());
        } catch (Exception e) {
            log.error("发送新订单通知失败: orderId={}", order.getId(), e);
        }
    }

    /**
     * 发送退款申请通知
     */
    public void sendRefundNotice(Long orderId, String orderNo, BigDecimal refundAmount, String reason) {
        try {
            // 获取超级管理员的钉钉用户ID（或店铺管理员）
            String dingtalkUserId = getSuperAdminDingtalkUserId();
            if (dingtalkUserId == null) {
                log.warn("未配置超级管理员钉钉用户");
                return;
            }
            
            String title = "【退款申请】";
            String content = String.format(
                "订单号：%s\n退款金额：¥%.2f\n退款原因：%s\n\n请及时审核处理！",
                orderNo,
                refundAmount,
                reason != null ? reason : "用户未填写"
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("退款申请通知发送成功: orderId={}", orderId);
        } catch (Exception e) {
            log.error("发送退款申请通知失败: orderId={}", orderId, e);
        }
    }

    /**
     * 发送入驻审核通知
     */
    public void sendShopApplyNotice(String shopName, String applicantName, String phone) {
        try {
            String dingtalkUserId = getSuperAdminDingtalkUserId();
            if (dingtalkUserId == null) {
                log.warn("未配置超级管理员钉钉用户");
                return;
            }
            
            String title = "【入驻申请】";
            String content = String.format(
                "店铺名称：%s\n申请人：%s\n联系电话：%s\n\n请及时审核处理！",
                shopName,
                applicantName,
                phone
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("入驻申请通知发送成功: shopName={}", shopName);
        } catch (Exception e) {
            log.error("发送入驻申请通知失败: shopName={}", shopName, e);
        }
    }

    /**
     * 发送商品审核通知
     */
    public void sendProductAuditNotice(String shopName, String productName, Long productId) {
        try {
            String dingtalkUserId = getSuperAdminDingtalkUserId();
            if (dingtalkUserId == null) {
                return;
            }
            
            String title = "【商品待审核】";
            String content = String.format(
                "店铺：%s\n商品：%s\n商品ID：%d\n\n请及时审核！",
                shopName,
                productName,
                productId
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("商品审核通知发送成功: productId={}", productId);
        } catch (Exception e) {
            log.error("发送商品审核通知失败: productId={}", productId, e);
        }
    }

    /**
     * 发送库存预警通知
     */
    public void sendStockWarningNotice(Long shopId, String productName, Integer currentStock) {
        try {
            String dingtalkUserId = getDingtalkUserIdByShopId(shopId);
            if (dingtalkUserId == null) {
                return;
            }
            
            String title = "【库存预警】";
            String content = String.format(
                "商品：%s\n当前库存：%d件\n\n请及时补货！",
                productName,
                currentStock
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("库存预警通知发送成功: productName={}", productName);
        } catch (Exception e) {
            log.error("发送库存预警通知失败: productName={}", productName, e);
        }
    }

    /**
     * 发送订单发货提醒
     */
    public void sendShipReminderNotice(Long shopId, int pendingCount) {
        try {
            String dingtalkUserId = getDingtalkUserIdByShopId(shopId);
            if (dingtalkUserId == null) {
                return;
            }
            
            String title = "【发货提醒】";
            String content = String.format(
                "您有 %d 笔订单待发货\n\n请及时处理，避免超时！",
                pendingCount
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("发货提醒通知发送成功: shopId={}, count={}", shopId, pendingCount);
        } catch (Exception e) {
            log.error("发送发货提醒通知失败: shopId={}", shopId, e);
        }
    }

    /**
     * 发送审核结果通知
     */
    public void sendAuditResultNotice(String dingtalkUserId, String type, boolean approved, String reason) {
        try {
            String title = approved ? "【审核通过】" : "【审核拒绝】";
            String content = String.format(
                "审核类型：%s\n审核结果：%s\n%s",
                type,
                approved ? "通过" : "拒绝",
                reason != null && !reason.isEmpty() ? "原因：" + reason : ""
            );
            
            dingtalkService.sendWorkNotice(dingtalkUserId, title, content);
            log.info("审核结果通知发送成功: type={}, approved={}", type, approved);
        } catch (Exception e) {
            log.error("发送审核结果通知失败: type={}", type, e);
        }
    }

    /**
     * 根据店铺ID获取关联商户的钉钉用户ID
     */
    private String getDingtalkUserIdByShopId(Long shopId) {
        // 这里需要根据实际业务逻辑实现
        // 可能需要查询member_user表中shop_id对应用户的dingtalk_user_id
        // 目前返回null，实际使用时需要完善
        return null;
    }

    /**
     * 获取超级管理员的钉钉用户ID
     */
    private String getSuperAdminDingtalkUserId() {
        // 这里需要配置超级管理员的钉钉用户ID
        // 可以从系统配置表中读取
        // 目前返回null，实际使用时需要完善
        return null;
    }
}
