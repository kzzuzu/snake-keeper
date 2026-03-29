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
    private static final String SESSION_PREFIX   = "jwt:session:";

    private final StringRedisTemplate stringRedisTemplate;

    public void addSession(String username, String role, long ttlMs) {
        try {
            String loginAt = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String value = String.format(
                    "{\"username\":\"%s\",\"role\":\"%s\",\"loginAt\":\"%s\"}",
                    username, role, loginAt);
            stringRedisTemplate.opsForValue().set(SESSION_PREFIX + username, value, ttlMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.error("[Redis] 無法連線，Session 白名單寫入失敗", e);
        }
    }

    public void removeSession(String username) {
        try {
            stringRedisTemplate.delete(SESSION_PREFIX + username);
        } catch (Exception e) {
            log.error("[Redis] 無法連線，Session 白名單刪除失敗", e);
        }
    }

    public void addToBlacklist(String token, String username, long ttlMs) {
        String key = BLACKLIST_PREFIX + token;
        try {
            String logoutAt = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String value = String.format(
                    "{\"username\":\"%s\",\"logoutAt\":\"%s\"}",
                    username, logoutAt);
            stringRedisTemplate.opsForValue().set(key, value, ttlMs, TimeUnit.MILLISECONDS);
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
