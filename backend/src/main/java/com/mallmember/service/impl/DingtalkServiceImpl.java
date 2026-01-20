package com.mallmember.service.impl;

import com.mallmember.service.DingtalkService;
import com.mallmember.util.JwtUtil;
import com.mallmember.context.UserContext;
import com.mallmember.vo.DingtalkLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.security.MessageDigest;
import java.util.*;

/**
 * 钉钉服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DingtalkServiceImpl implements DingtalkService {

    private final RestTemplate restTemplate;
    private final JwtUtil jwtUtil;

    @Value("${dingtalk.app-key:}")
    private String appKey;

    @Value("${dingtalk.app-secret:}")
    private String appSecret;

    @Value("${dingtalk.agent-id:}")
    private String agentId;

    @Value("${dingtalk.corp-id:}")
    private String corpId;

    // 缓存access_token
    private String accessToken;
    private long tokenExpireTime;

    @Override
    public DingtalkLoginVO login(String authCode) {
        log.info("开始钉钉免登登录, authCode: {}", authCode);
        
        // 1. 获取access_token
        String token = getAccessToken();
        
        // 2. 通过授权码获取用户信息
        String userId = getUserIdByAuthCode(token, authCode);
        Map<String, Object> userDetail = getUserDetail(token, userId);
        
        // 3. 生成JWT Token
        // 使用钉钉用户ID作为唯一标识，角色设为ADMIN
        String jwtToken = jwtUtil.generateToken(Long.parseLong(userId.replaceAll("\\D", "1")), userId, null, "ADMIN");
        
        // 4. 构建返回结果
        DingtalkLoginVO vo = new DingtalkLoginVO();
        vo.setToken(jwtToken);
        vo.setDingtalkUserId(userId);
        vo.setUserInfo(userDetail);
        vo.setPermissions(Arrays.asList("*")); // 默认全部权限，实际应根据角色配置
        
        log.info("钉钉登录成功, userId: {}, name: {}", userId, userDetail.get("name"));
        return vo;
    }

    @Override
    public Map<String, Object> getCurrentUserInfo() {
        Long userId = UserContext.getUserId();
        Map<String, Object> info = new HashMap<>();
        info.put("userId", userId);
        // 可以从数据库查询更多信息
        return info;
    }

    @Override
    public String refreshToken() {
        Long userId = UserContext.getUserId();
        return jwtUtil.generateToken(userId, String.valueOf(userId), null, "ADMIN");
    }

    @Override
    public Map<String, String> getJsApiSignature(String url) {
        String token = getAccessToken();
        String ticket = getJsApiTicket(token);
        
        String nonceStr = UUID.randomUUID().toString();
        long timeStamp = System.currentTimeMillis() / 1000;
        
        String signStr = "jsapi_ticket=" + ticket + "&noncestr=" + nonceStr + 
                        "&timestamp=" + timeStamp + "&url=" + url;
        String signature = sha1(signStr);
        
        Map<String, String> result = new HashMap<>();
        result.put("corpId", corpId);
        result.put("agentId", agentId);
        result.put("timeStamp", String.valueOf(timeStamp));
        result.put("nonceStr", nonceStr);
        result.put("signature", signature);
        
        return result;
    }

    @Override
    public void sendWorkNotice(String userId, String title, String content) {
        String token = getAccessToken();
        
        String url = "https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2?access_token=" + token;
        
        Map<String, Object> msg = new HashMap<>();
        msg.put("msgtype", "text");
        Map<String, String> textContent = new HashMap<>();
        textContent.put("content", title + "\n" + content);
        msg.put("text", textContent);
        
        Map<String, Object> body = new HashMap<>();
        body.put("agent_id", agentId);
        body.put("userid_list", userId);
        body.put("msg", msg);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            log.info("发送钉钉消息结果: {}", response.getBody());
        } catch (Exception e) {
            log.error("发送钉钉消息失败", e);
        }
    }

    @Override
    public void sendOrderNotice(Long orderId, String title, String content) {
        // 查询订单关联的商户用户，发送通知
        // 这里需要根据实际业务逻辑实现
        log.info("发送订单通知: orderId={}, title={}", orderId, title);
    }

    /**
     * 获取access_token
     */
    private String getAccessToken() {
        // 检查缓存
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken;
        }
        
        String url = "https://oapi.dingtalk.com/gettoken?appkey=" + appKey + "&appsecret=" + appSecret;
        
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.get("errcode").equals(0)) {
                accessToken = (String) response.get("access_token");
                int expiresIn = (Integer) response.get("expires_in");
                tokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000L; // 提前5分钟过期
                return accessToken;
            } else {
                throw new RuntimeException("获取access_token失败: " + response);
            }
        } catch (Exception e) {
            log.error("获取钉钉access_token失败", e);
            throw new RuntimeException("获取access_token失败", e);
        }
    }

    /**
     * 通过授权码获取用户ID
     */
    private String getUserIdByAuthCode(String token, String authCode) {
        String url = "https://oapi.dingtalk.com/topapi/v2/user/getuserinfo?access_token=" + token;
        
        Map<String, String> body = new HashMap<>();
        body.put("code", authCode);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            Map<String, Object> result = response.getBody();
            
            if (result != null && result.get("errcode").equals(0)) {
                Map<String, Object> resultData = (Map<String, Object>) result.get("result");
                return (String) resultData.get("userid");
            } else {
                throw new RuntimeException("获取用户ID失败: " + result);
            }
        } catch (Exception e) {
            log.error("通过授权码获取用户ID失败", e);
            throw new RuntimeException("获取用户ID失败", e);
        }
    }

    /**
     * 获取用户详情
     */
    private Map<String, Object> getUserDetail(String token, String userId) {
        String url = "https://oapi.dingtalk.com/topapi/v2/user/get?access_token=" + token;
        
        Map<String, String> body = new HashMap<>();
        body.put("userid", userId);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            Map<String, Object> result = response.getBody();
            
            if (result != null && result.get("errcode").equals(0)) {
                Map<String, Object> resultData = (Map<String, Object>) result.get("result");
                
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", resultData.get("userid"));
                userInfo.put("name", resultData.get("name"));
                userInfo.put("nickname", resultData.get("name"));
                userInfo.put("avatar", resultData.get("avatar"));
                userInfo.put("mobile", resultData.get("mobile"));
                userInfo.put("email", resultData.get("email"));
                userInfo.put("title", resultData.get("title"));
                userInfo.put("deptIdList", resultData.get("dept_id_list"));
                
                return userInfo;
            } else {
                throw new RuntimeException("获取用户详情失败: " + result);
            }
        } catch (Exception e) {
            log.error("获取用户详情失败", e);
            throw new RuntimeException("获取用户详情失败", e);
        }
    }

    /**
     * 获取jsapi_ticket
     */
    private String getJsApiTicket(String token) {
        String url = "https://oapi.dingtalk.com/get_jsapi_ticket?access_token=" + token;
        
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.get("errcode").equals(0)) {
                return (String) response.get("ticket");
            } else {
                throw new RuntimeException("获取jsapi_ticket失败: " + response);
            }
        } catch (Exception e) {
            log.error("获取jsapi_ticket失败", e);
            throw new RuntimeException("获取jsapi_ticket失败", e);
        }
    }

    /**
     * SHA1加密
     */
    private String sha1(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] bytes = md.digest(str.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA1加密失败", e);
        }
    }
}
