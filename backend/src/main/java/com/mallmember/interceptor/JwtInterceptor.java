package com.mallmember.interceptor;

import com.mallmember.context.UserContext;
import com.mallmember.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT认证拦截器
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestURI = request.getRequestURI();
        
        // OPTIONS请求直接放行
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        log.info("请求路径: {}, Authorization header: {}", requestURI, token != null ? "存在" : "不存在");
        
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            
            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.getUserIdFromToken(token);
                // 将用户ID存入ThreadLocal，供后续使用
                UserContext.setUserId(userId);
                request.setAttribute("userId", userId);
                log.info("✅ Token验证成功，userId={}, path={}", userId, requestURI);
                return true;
            } else {
                log.warn("❌ Token验证失败(无效或过期), path={}", requestURI);
            }
        } else {
            log.warn("⚠️ Token不存在或格式错误, path={}", requestURI);
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        // 请求结束后清除ThreadLocal，避免内存泄漏
        UserContext.clear();
    }
}
