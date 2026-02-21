package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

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

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        String token = authHeader.substring(7);
        authService.logout(token);
        log.info("使用者登出，token 已加入黑名單");
        return ApiResponse.success("登出成功", null);
    }
}
