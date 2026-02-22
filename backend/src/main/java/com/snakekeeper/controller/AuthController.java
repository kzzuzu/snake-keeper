package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "認證", description = "使用者登入 / 登出")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "使用者登入", description = "驗證帳號密碼，回傳 JWT Token")
    @SecurityRequirements   // 登入不需要 Bearer Token
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            log.info("使用者登入成功: {}", request.getUsername());
            return ApiResponse.success("登入成功", response);
        } catch (RuntimeException e) {
            log.warn("登入失敗: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        }
    }

    @Operation(summary = "使用者登出", description = "將目前 JWT Token 加入黑名單使其失效")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        String token = authHeader.substring(7);
        authService.logout(token);
        log.info("使用者登出，token 已加入黑名單");
        return ApiResponse.success("登出成功", null);
    }
}
