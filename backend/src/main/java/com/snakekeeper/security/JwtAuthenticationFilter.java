package com.snakekeeper.security;

import com.snakekeeper.service.RedisService;
import com.snakekeeper.util.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final RedisService redisService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 從 HTTP Authorization Header 提取 JWT token
        String token = extractToken(request);

        // 三個條件都通過才設定驗證資訊：
        // 1. token 不為空
        // 2. JWT 簽名合法且未過期
        // 3. token 不在 Redis 黑名單（未被登出）
        if (StringUtils.hasText(token) && jwtUtils.validateToken(token) && !redisService.isBlacklisted(token)) {

            // 解析 JWT Payload，取出使用者資訊
            Claims claims = jwtUtils.parseToken(token);
            String username = claims.getSubject();                    // 使用者名稱
            String role = claims.get("role", String.class);           // 角色（如 ADMIN）

            // 建立 Spring Security 驗證物件
            // 參數：使用者名稱, 密碼（Filter 階段不需要故為 null）, 權限列表
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role))
            );

            // 將驗證資訊存入 Spring Security Context
            // 後續 Controller 可透過此 Context 取得當前登入使用者
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        // 無論 token 是否通過驗證，都繼續往下傳遞請求
        // 若未通過，Spring Security 會在後續自動攔截需要權限的路由
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
