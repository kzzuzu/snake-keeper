package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.dto.LoginResult;
import com.snakekeeper.exception.AuthException;
import com.snakekeeper.security.SecurityConfig;
import com.snakekeeper.service.AuthService;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.Cookie;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    // ── login ─────────────────────────────────────────────────────────────

    @Test
    void login_whenValidCredentials_shouldReturnTokenAndSetCookie() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("password");

        LoginResponse loginResponse = new LoginResponse("jwt-token", "admin", "管理員", "ADMIN", 86400000L);
        LoginResult result = new LoginResult(loginResponse, "refresh-token");
        when(authService.login(any(LoginRequest.class))).thenReturn(result);

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("登入成功"))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refreshToken=refresh-token")));
    }

    @Test
    void login_whenInvalidCredentials_shouldReturn401() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("wrong");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("帳號或密碼錯誤"));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("帳號或密碼錯誤"));
    }

    // ── refresh ───────────────────────────────────────────────────────────

    @Test
    void refresh_whenCookiePresent_shouldReturnNewToken() throws Exception {
        LoginResponse loginResponse = new LoginResponse("new-access", "admin", "管理員", "ADMIN", 86400000L);
        LoginResult result = new LoginResult(loginResponse, "new-refresh");
        when(authService.refresh("old-refresh")).thenReturn(result);

        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .cookie(new Cookie("refreshToken", "old-refresh")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("刷新成功"))
                .andExpect(jsonPath("$.data.token").value("new-access"))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refreshToken=new-refresh")));
    }

    @Test
    void refresh_whenNoCookie_shouldReturnError() throws Exception {
        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("未登入"));
    }

    @Test
    void refresh_whenTokenInvalid_shouldReturnError() throws Exception {
        when(authService.refresh("bad-token"))
                .thenThrow(new AuthException("Refresh token 無效"));

        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .cookie(new Cookie("refreshToken", "bad-token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("Refresh token 無效"));
    }

    // ── logout ────────────────────────────────────────────────────────────

    @Test
    @WithMockUser
    void logout_shouldReturnSuccess() throws Exception {
        doNothing().when(authService).logout(anyString());

        mockMvc.perform(post("/api/auth/logout")
                        .with(csrf())
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("登出成功"));
    }
}
