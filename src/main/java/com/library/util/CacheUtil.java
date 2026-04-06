package com.library.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String USER_INFO_KEY = "user:info:";
    private static final String USER_TOKEN_KEY = "user:token:";
    private static final Long USER_INFO_TTL = 1800L;
    private static final Long TOKEN_TTL = 3600L;

    public void cacheUserInfo(Long userId, Object userInfo) {
        String key = USER_INFO_KEY + userId;
        redisTemplate.opsForValue().set(key, userInfo, USER_INFO_TTL, TimeUnit.SECONDS);
    }

    public Object getCachedUserInfo(Long userId) {
        String key = USER_INFO_KEY + userId;
        return redisTemplate.opsForValue().get(key);
    }

    public void invalidateUserInfo(Long userId) {
        String key = USER_INFO_KEY + userId;
        redisTemplate.delete(key);
    }

    public void cacheToken(String token, Long userId) {
        String key = USER_TOKEN_KEY + token;
        redisTemplate.opsForValue().set(key, userId, TOKEN_TTL, TimeUnit.SECONDS);
    }

    public Long getUserIdByToken(String token) {
        String key = USER_TOKEN_KEY + token;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        return (Long) value;
    }

    public void invalidateToken(String token) {
        String key = USER_TOKEN_KEY + token;
        redisTemplate.delete(key);
    }

    public boolean isTokenValid(String token) {
        String key = USER_TOKEN_KEY + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
