package com.snakekeeper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    private final StringRedisTemplate stringRedisTemplate;

    public void addToBlacklist(String token, long ttlMs) {
        String key = BLACKLIST_PREFIX + token;
        try {
            stringRedisTemplate.opsForValue().set(key, "1", ttlMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.error("[Redis] 無法連線，登出黑名單寫入失敗 — 請確認 Redis 服務是否啟動（預設 localhost:6379）", e);
        }
    }

    public boolean isBlacklisted(String token) {
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.hasKey(BLACKLIST_PREFIX + token));
        } catch (Exception e) {
            log.error("[Redis] 無法連線，黑名單查詢失敗，視為未登出 — 請確認 Redis 服務是否啟動（預設 localhost:6379）", e);
            return false;
        }
    }
}
