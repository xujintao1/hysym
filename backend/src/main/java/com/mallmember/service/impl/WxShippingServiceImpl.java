package com.mallmember.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 微信发货信息服务
 * 用于解决微信商户平台显示"待发货"问题
 * 
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/order-shipping/order-shipping.html
 */
@Slf4j
@Service
public class WxShippingServiceImpl {

    @Value("${wx.miniapp.appid}")
    private String appId;

    @Value("${wx.miniapp.secret}")
    private String appSecret;
    
    @Value("${wx.pay.mchId}")
    private String mchId;

    private final StringRedisTemplate redisTemplate;

    // Redis中存储access_token的key
    private static final String ACCESS_TOKEN_KEY = "wx:miniapp:access_token";

    public WxShippingServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取微信小程序access_token
     * 带缓存，有效期2小时
     */
    public String getAccessToken() {
        // 先从Redis获取
        String accessToken = redisTemplate.opsForValue().get(ACCESS_TOKEN_KEY);
        if (accessToken != null && !accessToken.isEmpty()) {
            log.debug("从Redis获取access_token");
            return accessToken;
        }

        // Redis中没有，调用微信API获取
        String url = String.format(
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
            appId, appSecret
        );

        try {
            String response = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(response);
            
            if (json.containsKey("access_token")) {
                accessToken = json.getStr("access_token");
                int expiresIn = json.getInt("expires_in", 7200);
                
                // 存入Redis，提前5分钟过期
                redisTemplate.opsForValue().set(ACCESS_TOKEN_KEY, accessToken, expiresIn - 300, TimeUnit.SECONDS);
                log.info("✅ 获取access_token成功，有效期{}秒", expiresIn);
                return accessToken;
            } else {
                log.error("❌ 获取access_token失败: {}", response);
                return null;
            }
        } catch (Exception e) {
            log.error("❌ 获取access_token异常: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 上报发货信息
     * 
     * @param transactionId 微信支付订单号
     * @param openid 用户openid
     * @param logisticsType 物流类型：1-快递 3-自提 4-虚拟商品
     * @param itemDesc 商品描述
     * @return 是否成功
     */
    public boolean uploadShippingInfo(String transactionId, String openid, int logisticsType, String itemDesc) {
        log.info("📦 开始上报发货信息: transactionId={}, openid={}, logisticsType={}", 
                transactionId, openid, logisticsType);

        if (transactionId == null || transactionId.isEmpty()) {
            log.warn("transactionId为空，跳过发货信息上报");
            return false;
        }
        
        // 开发模式的订单跳过
        if (transactionId.startsWith("MOCK_")) {
            log.info("开发模式订单，跳过发货信息上报");
            return true;
        }

        // 延迟3秒后上报，等待微信系统同步支付信息
        try {
            log.info("⏳ 等待3秒后上报发货信息，确保微信系统同步完成...");
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String accessToken = getAccessToken();
        if (accessToken == null) {
            log.error("❌ 获取access_token失败，无法上报发货信息");
            return false;
        }

        String url = "https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info?access_token=" + accessToken;

        try {
            // 构建请求参数
            Map<String, Object> requestBody = new HashMap<>();
            
            // order_key - 订单标识（使用mchid + transaction_id模式）
            Map<String, Object> orderKey = new HashMap<>();
            orderKey.put("order_number_type", 2); // 2-微信支付订单号
            orderKey.put("mchid", mchId);  // 必须传商户号
            orderKey.put("transaction_id", transactionId);
            requestBody.put("order_key", orderKey);
            
            // logistics_type - 物流类型
            requestBody.put("logistics_type", logisticsType);
            
            // delivery_mode - 发货模式
            requestBody.put("delivery_mode", "UNIFIED_DELIVERY");
            
            // shipping_list - 物流信息
            Map<String, Object> shippingItem = new HashMap<>();
            shippingItem.put("item_desc", itemDesc != null ? itemDesc : "商品");
            requestBody.put("shipping_list", new Object[]{shippingItem});
            
            // upload_time - 上传时间
            String uploadTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "+08:00";
            requestBody.put("upload_time", uploadTime);
            
            // payer - 支付者信息
            Map<String, Object> payer = new HashMap<>();
            payer.put("openid", openid);
            requestBody.put("payer", payer);

            String requestJson = JSONUtil.toJsonStr(requestBody);
            log.debug("发货信息上报请求: {}", requestJson);

            // 发送请求
            String response = HttpUtil.post(url, requestJson);
            JSONObject json = JSONUtil.parseObj(response);
            
            int errcode = json.getInt("errcode", -1);
            if (errcode == 0) {
                log.info("✅ 发货信息上报成功: transactionId={}", transactionId);
                return true;
            } else {
                String errmsg = json.getStr("errmsg", "未知错误");
                log.error("❌ 发货信息上报失败: errcode={}, errmsg={}", errcode, errmsg);
                
                // 特殊处理各种错误码
                if (errcode == 10060002 || errmsg.contains("already")) {
                    log.info("订单已发货，无需重复上报");
                    return true;
                }
                
                // 10060001: 支付单不存在
                if (errcode == 10060001) {
                    log.warn("💡 提示：支付单不存在可能原因：");
                    log.warn("   1. 小程序未开通「发货信息管理服务」");
                    log.warn("   2. 微信后台 → 功能 → 订单中心 → 发货信息管理服务");
                    log.warn("   3. 支付订单还未同步到微信系统，稍后会自动重试");
                }
                
                return false;
            }
        } catch (Exception e) {
            log.error("❌ 发货信息上报异常: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 上报虚拟商品发货（会员卡充值等）
     */
    public boolean uploadVirtualGoodsShipping(String transactionId, String openid, String itemDesc) {
        return uploadShippingInfo(transactionId, openid, 4, itemDesc); // 4=虚拟商品
    }

    /**
     * 上报用户自提发货（到店核销商品）
     */
    public boolean uploadPickupShipping(String transactionId, String openid, String itemDesc) {
        return uploadShippingInfo(transactionId, openid, 3, itemDesc); // 3=用户自提
    }
}
