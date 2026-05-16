package com.snakekeeper.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private static final String BLACKLIST_PREFIX      = "jwt:blacklist:";
    private static final String SESSION_PREFIX        = "jwt:session:";
    private static final String REFRESH_TOKEN_PREFIX  = "jwt:refresh:";

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 建立使用者登入 session，將帳號、角色與登入時間寫入 Redis。
     * Redis 連線失敗時僅記錄錯誤，不拋出例外。
     *
     * @param username 使用者帳號
     * @param role     使用者角色
     * @param ttlMs    存活時間（毫秒），與 JWT 到期時間一致
     */
    public void addSession(String username, String role, long ttlMs) {
        try {
            String loginAt = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String value = objectMapper.writeValueAsString(
                    Map.of("username", username, "role", role, "loginAt", loginAt));
            stringRedisTemplate.opsForValue().set(SESSION_PREFIX + username, value, ttlMs, TimeUnit.MILLISECONDS);
        } catch (JsonProcessingException e) {
            log.error("[Redis] Session 序列化失敗", e);
        } catch (Exception e) {
            log.error("[Redis] 無法連線，Session 白名單寫入失敗", e);
        }
    }

    /**
     * 刪除使用者登入 session。
     * Redis 連線失敗時僅記錄錯誤，不拋出例外。
     *
     * @param username 使用者帳號
     */
    public void removeSession(String username) {
        try {
            stringRedisTemplate.delete(SESSION_PREFIX + username);
        } catch (Exception e) {
            log.error("[Redis] 無法連線，Session 白名單刪除失敗", e);
        }
    }

    /**
     * 將 JWT token 加入黑名單，防止登出後的 token 繼續使用。
     * Redis 連線失敗時僅記錄錯誤，不拋出例外。
     *
     * @param token    要加入黑名單的 JWT token
     * @param username 對應的使用者帳號
     * @param ttlMs    存活時間（毫秒），與 token 剩餘有效期一致
     */
    public void addToBlacklist(String token, String username, long ttlMs) {
        String key = BLACKLIST_PREFIX + token;
        try {
            String logoutAt = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String value = objectMapper.writeValueAsString(
                    Map.of("username", username, "logoutAt", logoutAt));
            stringRedisTemplate.opsForValue().set(key, value, ttlMs, TimeUnit.MILLISECONDS);
        } catch (JsonProcessingException e) {
            log.error("[Redis] 黑名單序列化失敗", e);
        } catch (Exception e) {
            log.error("[Redis] 無法連線，登出黑名單寫入失敗 — 請確認 Redis 服務是否啟動（預設 localhost:6379）", e);
        }
    }

    public void addRefreshToken(String username, String token, long ttlMs) {
        try {
            stringRedisTemplate.opsForValue().set(REFRESH_TOKEN_PREFIX + username, token, ttlMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.error("[Redis] Refresh token 寫入失敗", e);
        }
    }

    public boolean isRefreshTokenValid(String username, String token) {
        try {
            String stored = stringRedisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + username);
            return token.equals(stored);
        } catch (Exception e) {
            log.error("[Redis] Refresh token 查詢失敗，視為無效", e);
            return false;
        }
    }

    public void removeRefreshToken(String username) {
        try {
            stringRedisTemplate.delete(REFRESH_TOKEN_PREFIX + username);
        } catch (Exception e) {
            log.error("[Redis] Refresh token 刪除失敗", e);
        }
    }

    /**
     * 查詢 JWT token 是否在黑名單中。
     * Redis 連線失敗時視為未登出（回傳 false），僅記錄錯誤，不拋出例外。
     *
     * @param token 要查詢的 JWT token
     * @return 在黑名單中回傳 true，否則回傳 false
     */
    public boolean isBlacklisted(String token) {
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.hasKey(BLACKLIST_PREFIX + token));
        } catch (Exception e) {
            log.error("[Redis] 無法連線，黑名單查詢失敗，視為未登出 — 請確認 Redis 服務是否啟動（預設 localhost:6379）", e);
            return false;
        }
    }
}
