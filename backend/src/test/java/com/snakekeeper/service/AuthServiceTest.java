package com.snakekeeper.service;

import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.repository.UserJdbcRepository;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserJdbcRepository userRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_shouldReturnToken() {
        // 目前 AuthService 為測試模式，跳過帳號密碼驗證，直接以 ADMIN 角色發 token
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("password");

        when(jwtUtils.generateToken("admin", "ADMIN")).thenReturn("jwt-token");
        when(jwtUtils.getRemainingExpiration("jwt-token")).thenReturn(86400000L);

        LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("admin");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void login_bypassMode_shouldSucceedEvenWithUnknownUser() {
        // 測試模式下，任何帳號都能登入
        LoginRequest request = new LoginRequest();
        request.setUsername("unknown");
        request.setPassword("anything");

        when(jwtUtils.generateToken("unknown", "ADMIN")).thenReturn("some-token");
        when(jwtUtils.getRemainingExpiration("some-token")).thenReturn(86400000L);

        LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("some-token");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void logout_whenTokenValid_shouldBlacklist() {
        when(jwtUtils.getRemainingExpiration("valid-token")).thenReturn(3600000L);

        authService.logout("valid-token");

        verify(redisService).addToBlacklist("valid-token", 3600000L);
    }

    @Test
    void logout_whenTokenExpired_shouldNotBlacklist() {
        when(jwtUtils.getRemainingExpiration("expired-token")).thenReturn(0L);

        authService.logout("expired-token");

        verify(redisService, never()).addToBlacklist(anyString(), anyLong());
    }
}
