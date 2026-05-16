package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.dto.LoginResult;
import com.snakekeeper.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "認證", description = "使用者登入 / 登出")
public class AuthController {

    private final AuthService authService;

    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    private static final String REFRESH_COOKIE_NAME = "refreshToken";
    private static final Duration REFRESH_COOKIE_MAX_AGE = Duration.ofDays(7);

    @Operation(summary = "使用者登入", description = "驗證帳號密碼，回傳 access token 並以 HttpOnly Cookie 設定 refresh token")
    @SecurityRequirements
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        try {
            LoginResult result = authService.login(request);
            setRefreshCookie(response, result.refreshToken());
            log.info("使用者登入成功: {}", request.getUsername());
            return ApiResponse.success("登入成功", result.loginResponse());
        } catch (RuntimeException e) {
            log.warn("登入失敗: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return ApiResponse.error(401, e.getMessage());
        }
    }

    @Operation(summary = "刷新 Access Token", description = "使用 HttpOnly Cookie 中的 refresh token 換取新的 access token")
    @SecurityRequirements
    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null) {
            return ApiResponse.error(401, "未登入");
        }
        try {
            LoginResult result = authService.refresh(refreshToken);
            setRefreshCookie(response, result.refreshToken());
            return ApiResponse.success("刷新成功", result.loginResponse());
        } catch (RuntimeException e) {
            clearRefreshCookie(response);
            return ApiResponse.error(401, e.getMessage());
        }
    }

    @Operation(summary = "使用者登出", description = "將 access token 加入黑名單並清除 refresh token Cookie")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader, HttpServletResponse response) {
        if (!authHeader.startsWith("Bearer ")) {
            return ApiResponse.error(400, "無效的 Authorization 格式");
        }
        String token = authHeader.substring(7);
        authService.logout(token);
        clearRefreshCookie(response);
        log.info("使用者登出，token 已加入黑名單");
        return ApiResponse.success("登出成功", null);
    }

    private void setRefreshCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth/refresh")
                .maxAge(REFRESH_COOKIE_MAX_AGE)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth/refresh")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
