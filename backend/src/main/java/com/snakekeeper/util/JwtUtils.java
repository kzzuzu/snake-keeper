package com.snakekeeper.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {

    private final SecretKey key;
    private final long expiration;

    public JwtUtils(
            @Value("${jwt.secret}")
            String secret,
            @Value("${jwt.expiration}")
            long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getUsernameFromToken(String token) {
        return parseToken(token).getSubject();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public long getRemainingExpiration(String token) {
        // 解析 JWT，取出 Payload 中的過期時間（exp 欄位）
        Date expiry = parseToken(token).getExpiration();

        // expiry.getTime()：過期時間的毫秒數
        // System.currentTimeMillis()：當下時間的毫秒數
        // 相減得到剩餘有效時間，Math.max(0, ...) 防止 token 已過期時回傳負數
        return Math.max(0, expiry.getTime() - System.currentTimeMillis());

        // 用於登出時設定 Redis 黑名單的 TTL
        // TTL 設為剩餘有效時間即可，token 過期後黑名單自動清除，避免 Redis 存無用資料
    }
}
