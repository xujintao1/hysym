package com.mallmember.context;

/**
 * 用户上下文 - 使用ThreadLocal存储当前请求的用户信息
 * 避免在每个方法中传递userId参数
 */
public class UserContext {
    
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();
    
    /**
     * 设置当前用户ID
     */
    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }
    
    /**
     * 获取当前用户ID
     */
    public static Long getUserId() {
        return userIdHolder.get();
    }
    
    /**
     * 清除当前用户ID
     * 重要：请求结束后必须清除，避免内存泄漏
     */
    public static void clear() {
        userIdHolder.remove();
    }
    
    /**
     * 检查是否已登录
     */
    public static boolean isLoggedIn() {
        return userIdHolder.get() != null;
    }
}
