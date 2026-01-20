package com.mallmember.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁工具类
 * 用于生产环境的并发控制
 */
@Slf4j
@Component
public class RedisLockUtil {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String LOCK_PREFIX = "lock:";
    private static final long DEFAULT_EXPIRE_TIME = 30; // 默认锁过期时间（秒）

    /**
     * 尝试获取锁
     * @param lockKey 锁的key
     * @param requestId 请求唯一标识（用于释放锁时验证）
     * @param expireTime 锁过期时间（秒）
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, String requestId, long expireTime) {
        String key = LOCK_PREFIX + lockKey;
        try {
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(key, requestId, expireTime, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(success)) {
                log.debug("获取锁成功: key={}, requestId={}", key, requestId);
                return true;
            }
            log.debug("获取锁失败: key={}, requestId={}", key, requestId);
            return false;
        } catch (Exception e) {
            log.error("获取锁异常: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 尝试获取锁（使用默认过期时间）
     */
    public boolean tryLock(String lockKey, String requestId) {
        return tryLock(lockKey, requestId, DEFAULT_EXPIRE_TIME);
    }

    /**
     * 释放锁
     * @param lockKey 锁的key
     * @param requestId 请求唯一标识
     * @return 是否释放成功
     */
    public boolean unlock(String lockKey, String requestId) {
        String key = LOCK_PREFIX + lockKey;
        try {
            String currentValue = redisTemplate.opsForValue().get(key);
            if (requestId.equals(currentValue)) {
                Boolean deleted = redisTemplate.delete(key);
                log.debug("释放锁: key={}, success={}", key, deleted);
                return Boolean.TRUE.equals(deleted);
            }
            log.warn("释放锁失败，requestId不匹配: key={}, expected={}, actual={}", 
                    key, requestId, currentValue);
            return false;
        } catch (Exception e) {
            log.error("释放锁异常: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 带重试的获取锁
     * @param lockKey 锁的key
     * @param requestId 请求唯一标识
     * @param expireTime 锁过期时间（秒）
     * @param retryTimes 重试次数
     * @param sleepMillis 重试间隔（毫秒）
     * @return 是否获取成功
     */
    public boolean tryLockWithRetry(String lockKey, String requestId, 
            long expireTime, int retryTimes, long sleepMillis) {
        for (int i = 0; i <= retryTimes; i++) {
            if (tryLock(lockKey, requestId, expireTime)) {
                return true;
            }
            if (i < retryTimes) {
                try {
                    Thread.sleep(sleepMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        return false;
    }
}
