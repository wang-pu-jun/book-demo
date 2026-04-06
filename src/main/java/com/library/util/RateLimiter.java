package com.library.util;

import com.library.config.RateLimitConfig;
import com.library.exception.RateLimitException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RateLimitConfig rateLimitConfig;

    private static final String LOGIN_FAIL_KEY = "rate:login:fail:";
    private static final String LOGIN_LOCK_KEY = "rate:login:lock:";
    private static final String REGISTER_KEY = "rate:register:";

    public void checkLoginFailLimit(String username) {
        String key = LOGIN_FAIL_KEY + username;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, rateLimitConfig.getLogin().getTimeWindow(), TimeUnit.SECONDS);
        }
        if (count != null && count > rateLimitConfig.getLogin().getMaxAttempts()) {
            log.warn("用户{}登录失败次数过多，触发限流", username);
            throw new RateLimitException("登录失败次数过多，请" + rateLimitConfig.getLogin().getLockDuration() / 60 + "分钟后再试");
        }
    }

    public void clearLoginFailCount(String username) {
        String key = LOGIN_FAIL_KEY + username;
        redisTemplate.delete(key);
    }

    public void lockAccount(String username) {
        String key = LOGIN_LOCK_KEY + username;
        redisTemplate.opsForValue().set(key, "1",
                rateLimitConfig.getLogin().getLockDuration(), TimeUnit.SECONDS);
    }

    public void checkAccountLocked(String username) {
        String key = LOGIN_LOCK_KEY + username;
        Boolean locked = redisTemplate.hasKey(key);
        if (Boolean.TRUE.equals(locked)) {
            throw new RateLimitException("账号已被锁定，请" + rateLimitConfig.getLogin().getLockDuration() / 60 + "分钟后再试");
        }
    }

    public boolean isAccountLocked(String username) {
        String key = LOGIN_LOCK_KEY + username;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void checkRegisterLimit(String ip) {
        String key = REGISTER_KEY + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, rateLimitConfig.getRegister().getTimeWindow(), TimeUnit.SECONDS);
        }
        if (count != null && count > rateLimitConfig.getRegister().getMaxAttempts()) {
            log.warn("IP {} 注册频率过高，触发限流", ip);
            throw new RateLimitException("注册过于频繁，请稍后再试");
        }
    }

    public void checkIpRequestLimit(String ip, int maxRequests, long windowSeconds) {
        String key = "rate:ip:" + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
        }
        if (count != null && count > maxRequests) {
            throw new RateLimitException("请求过于频繁，请稍后再试");
        }
    }
}
