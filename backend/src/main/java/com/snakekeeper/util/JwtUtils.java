package com.snakekeeper.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtUtils {

    private final SecretKey key;
    private final long expiration;
    private final long refreshExpiration;

    public JwtUtils(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.refresh-expiration}") long refreshExpiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateToken(String username, String role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("type", "access")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + refreshExpiration))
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

    /** 驗證 access token：簽名合法、未過期、且 type 不是 refresh */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return !"refresh".equals(claims.get("type", String.class));
        } catch (ExpiredJwtException e) {
            log.debug("JWT token 已過期");
        } catch (SignatureException e) {
            log.warn("JWT 簽名驗證失敗，可能遭竄改");
        } catch (MalformedJwtException e) {
            log.warn("JWT 格式錯誤");
        } catch (Exception e) {
            log.warn("JWT 驗證失敗: {}", e.getMessage());
        }
        return false;
    }

    /** 驗證 refresh token：簽名合法、未過期、且 type 必須是 refresh */
    public boolean validateRefreshToken(String token) {
        try {
            Claims claims = parseToken(token);
            return "refresh".equals(claims.get("type", String.class));
        } catch (ExpiredJwtException e) {
            log.debug("Refresh token 已過期");
        } catch (SignatureException e) {
            log.warn("Refresh token 簽名驗證失敗，可能遭竄改");
        } catch (MalformedJwtException e) {
            log.warn("Refresh token 格式錯誤");
        } catch (Exception e) {
            log.warn("Refresh token 驗證失敗: {}", e.getMessage());
        }
        return false;
    }

    public long getRemainingExpiration(String token) {
        Date expiry = parseToken(token).getExpiration();
        return Math.max(0, expiry.getTime() - System.currentTimeMillis());
    }

    public long getRefreshExpiration() {
        return refreshExpiration;
    }
}
