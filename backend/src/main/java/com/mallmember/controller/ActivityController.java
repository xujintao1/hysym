package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.entity.ActivitySignupRecord;
import com.mallmember.entity.Promotion;
import com.mallmember.service.IActivitySignupService;
import com.mallmember.service.IPromotionService;
import com.mallmember.util.JwtUtil;
import com.mallmember.service.impl.WxShippingServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 活动报名控制器（小程序端）
 */
@Slf4j
@RestController
@RequestMapping("/api/activity")
@CrossOrigin
public class ActivityController {

    @Autowired
    private IPromotionService promotionService;

    @Autowired
    private IActivitySignupService signupService;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private WxShippingServiceImpl wxService;
    
    @Autowired
    private RestTemplate restTemplate;

    /**
     * 获取活动列表（小程序端）
     */
    @GetMapping("/list")
    public Map<String, Object> getActivityList(
            @RequestParam(required = false) String status,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            Long tempUserId = null;
            if (token != null && !token.isEmpty()) {
                try {
                    tempUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
                } catch (Exception e) {
                    log.warn("解析token失败: {}", e.getMessage());
                }
            }
            final Long userId = tempUserId;

            // 查询报名类型的活动
            LambdaQueryWrapper<Promotion> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Promotion::getType, "signup")
                    .eq(Promotion::getStatus, 1)
                    .orderByDesc(Promotion::getCreatedAt);

            List<Promotion> activities = promotionService.list(wrapper);
            
            // 分类活动：预告、进行中、往期
            LocalDateTime now = LocalDateTime.now();
            
            List<Map<String, Object>> previewActivities = activities.stream()
                    .filter(a -> a.getStartTime().isAfter(now))
                    .map(a -> buildActivityVO(a, userId))
                    .collect(Collectors.toList());
            
            List<Map<String, Object>> ongoingActivities = activities.stream()
                    .filter(a -> !a.getStartTime().isAfter(now) && !a.getEndTime().isBefore(now))
                    .map(a -> buildActivityVO(a, userId))
                    .collect(Collectors.toList());
            
            List<Map<String, Object>> pastActivities = activities.stream()
                    .filter(a -> a.getEndTime().isBefore(now))
                    .map(a -> buildActivityVO(a, userId))
                    .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            Map<String, Object> data = new HashMap<>();
            data.put("previewActivities", previewActivities);
            data.put("ongoingActivities", ongoingActivities);
            data.put("pastActivities", pastActivities);
            result.put("data", data);
            return result;
        } catch (Exception e) {
            log.error("获取活动列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取活动列表失败：" + e.getMessage());
            return result;
        }
    }

    /**
     * 获取活动详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getActivityDetail(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            Long userId = null;
            if (token != null && !token.isEmpty()) {
                try {
                    userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
                } catch (Exception e) {
                    log.warn("解析token失败: {}", e.getMessage());
                }
            }

            Promotion activity = promotionService.getById(id);
            if (activity == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 404);
                result.put("message", "活动不存在");
                return result;
            }

            Map<String, Object> activityVO = buildActivityVO(activity, userId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", activityVO);
            return result;
        } catch (Exception e) {
            log.error("获取活动详情失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取活动详情失败：" + e.getMessage());
            return result;
        }
    }

    /**
     * 用户报名活动
     */
    @PostMapping("/signup/{activityId}")
    public Map<String, Object> signupActivity(
            @PathVariable Long activityId,
            @RequestHeader("Authorization") String token) {
        
        try {
            // 从token获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            
            // 执行报名
            ActivitySignupRecord record = signupService.signupActivity(userId, activityId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "报名成功");
            result.put("data", Map.of(
                    "signupId", record.getId(),
                    "voucherCode", record.getVoucherCode(),
                    "pointsDeducted", record.getPointsDeducted()
            ));
            return result;
        } catch (Exception e) {
            log.error("报名失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", e.getMessage());
            return result;
        }
    }

    /**
     * 获取用户的报名记录
     */
    @GetMapping("/my-signups")
    public Map<String, Object> getMySignups(@RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            
            List<ActivitySignupRecord> records = signupService.getUserSignupRecords(userId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", records);
            return result;
        } catch (Exception e) {
            log.error("获取报名记录失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取报名记录失败：" + e.getMessage());
            return result;
        }
    }

    /**
     * 获取活动小程序码
     * 注意：小程序必须已发布，且页面路径必须存在于已发布版本中
     * 如果是开发/体验版，需要设置 env_version 参数
     */
    @GetMapping("/{id}/qrcode")
    public ResponseEntity<byte[]> getActivityQrCode(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "release") String envVersion) {
        try {
            log.info("开始生成活动小程序码, activityId={}, envVersion={}", id, envVersion);
            
            // 获取access_token
            String accessToken = wxService.getAccessToken();
            if (accessToken == null) {
                log.error("获取access_token失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
            }
            log.info("获取access_token成功");
            
            // 调用微信API生成小程序码
            String url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + accessToken;
            
            Map<String, Object> params = new HashMap<>();
            params.put("scene", "id=" + id);  // 活动ID（scene最大32字符）
            params.put("page", "pages/activity-detail/index");  // 活动详情页路径
            params.put("width", 430);  // 提高分辨率
            params.put("auto_color", false);
            params.put("line_color", Map.of("r", 0, "g", 0, "b", 0));
            params.put("is_hyaline", false);
            params.put("env_version", envVersion);  // release/trial/develop
            
            log.info("请求微信API参数: {}", params);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(params, headers);
            
            ResponseEntity<byte[]> response = restTemplate.postForEntity(url, entity, byte[].class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                byte[] body = response.getBody();
                // 检查返回是否是图片
                // PNG: 0x89 0x50 (‰P)
                // JPEG: 0xFF 0xD8 0xFF (ÿØÿ)
                boolean isPNG = body.length > 8 && body[0] == (byte) 0x89 && body[1] == (byte) 0x50;
                boolean isJPEG = body.length > 3 && body[0] == (byte) 0xFF && body[1] == (byte) 0xD8 && body[2] == (byte) 0xFF;
                
                if (isPNG || isJPEG) {
                    log.info("✅ 生成小程序码成功, 格式: {}, 大小: {} bytes", isPNG ? "PNG" : "JPEG", body.length);
                    HttpHeaders responseHeaders = new HttpHeaders();
                    responseHeaders.setContentType(isPNG ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG);
                    responseHeaders.set("Cache-Control", "max-age=86400");  // 缓存1天
                    return new ResponseEntity<>(body, responseHeaders, HttpStatus.OK);
                } else {
                    // 返回的是错误信息JSON
                    String errorMsg = new String(body, "UTF-8");
                    log.error("❌ 微信API返回错误: {}", errorMsg);
                    // 常见错误：
                    // 41030: page路径不存在（小程序未发布或页面不在已发布版本）
                    // 45009: 每日生成二维码数量超限
                    // 40001: access_token无效
                    // 40097: env_version不合法
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(errorMsg.getBytes("UTF-8"));
                }
            }
            log.error("微信API响应异常: status={}", response.getStatusCode());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        } catch (Exception e) {
            log.error("生成活动小程序码异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 取消报名
     */
    @PostMapping("/cancel-signup/{signupId}")
    public Map<String, Object> cancelSignup(
            @PathVariable Long signupId,
            @RequestHeader("Authorization") String token) {
        
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            
            boolean success = signupService.cancelSignup(userId, signupId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "取消成功，积分已退还" : "取消失败");
            result.put("data", success);
            return result;
        } catch (Exception e) {
            log.error("取消报名失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", e.getMessage());
            return result;
        }
    }

    /**
     * 格式化日期时间
     */
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 构建活动VO对象
     */
    private Map<String, Object> buildActivityVO(Promotion activity, Long userId) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", activity.getId());
        vo.put("title", activity.getTitle());
        vo.put("bannerTitle", activity.getBannerTitle());
        vo.put("subtitle", activity.getSubtitle());
        vo.put("description", activity.getDescription());
        vo.put("image", activity.getImage());
        vo.put("bannerImage", activity.getBannerImage());
        vo.put("startTime", formatDateTime(activity.getStartTime()));
        vo.put("endTime", formatDateTime(activity.getEndTime()));
        vo.put("signupStartTime", formatDateTime(activity.getSignupStartTime()));
        vo.put("signupEndTime", formatDateTime(activity.getSignupEndTime()));
        vo.put("maxParticipants", activity.getMaxParticipants());
        vo.put("signupPoints", activity.getSignupPoints());
        vo.put("memberOnly", activity.getMemberOnly());
        vo.put("genderLimit", activity.getGenderLimit());
        vo.put("reminder", activity.getReminder());
        vo.put("usageTime", activity.getUsageTime());
        vo.put("location", activity.getLocation());
        vo.put("notes", activity.getNotes());
        vo.put("exchangeInfo", activity.getExchangeInfo());
        vo.put("tags", activity.getTags());
        vo.put("detailTitle", activity.getDetailTitle());
        vo.put("sessions", activity.getSessions());
        vo.put("signupLimit", activity.getSignupLimit());
        vo.put("rules", activity.getRules());

        // 计算活动状态
        LocalDateTime now = LocalDateTime.now();
        String status;
        if (now.isBefore(activity.getStartTime())) {
            status = "preview";
        } else if (now.isAfter(activity.getEndTime())) {
            status = "past";
        } else {
            status = "ongoing";
        }
        vo.put("status", status);

        // 获取已报名人数
        int signupCount = signupService.getSignupCount(activity.getId());
        vo.put("signupCount", signupCount);

        // 检查用户是否已报名
        if (userId != null) {
            boolean hasSignedUp = signupService.hasUserSignedUp(activity.getId(), userId);
            vo.put("hasSignedUp", hasSignedUp);
        } else {
            vo.put("hasSignedUp", false);
        }

        return vo;
    }
}
