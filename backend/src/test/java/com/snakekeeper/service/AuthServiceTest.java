package com.snakekeeper.service;

import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResult;
import com.snakekeeper.entity.User;
import com.snakekeeper.exception.AuthException;
import com.snakekeeper.repository.UserJdbcRepository;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    // ── login ─────────────────────────────────────────────────────────────

    @Test
    void login_shouldReturnTokensAndWriteToRedis() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("password");

        User user = new User();
        user.setUsername("admin");
        user.setPassword("encoded-password");
        user.setDisplayName("管理員");
        user.setRole("ADMIN");

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded-password")).thenReturn(true);
        when(jwtUtils.generateToken("admin", "ADMIN")).thenReturn("jwt-token");
        when(jwtUtils.generateRefreshToken("admin")).thenReturn("refresh-token");
        when(jwtUtils.getRemainingExpiration("jwt-token")).thenReturn(86400000L);
        when(jwtUtils.getRefreshExpiration()).thenReturn(604800000L);

        LoginResult result = authService.login(request);

        assertThat(result.loginResponse().getToken()).isEqualTo("jwt-token");
        assertThat(result.loginResponse().getUsername()).isEqualTo("admin");
        assertThat(result.loginResponse().getRole()).isEqualTo("ADMIN");
        assertThat(result.refreshToken()).isEqualTo("refresh-token");
        verify(redisService).addSession("admin", "ADMIN", 86400000L);
        verify(redisService).addRefreshToken("admin", "refresh-token", 604800000L);
    }

    @Test
    void login_whenUserNotFound_shouldThrow() {
        LoginRequest request = new LoginRequest();
        request.setUsername("unknown");
        request.setPassword("password");

        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("帳號或密碼錯誤");
    }

    @Test
    void login_whenInvalidPassword_shouldThrow() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("wrong");

        User user = new User();
        user.setUsername("admin");
        user.setPassword("encoded-password");
        user.setRole("ADMIN");

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("帳號或密碼錯誤");
    }

    // ── refresh ───────────────────────────────────────────────────────────

    @Test
    void refresh_whenValidToken_shouldReturnNewTokens() {
        User user = new User();
        user.setUsername("admin");
        user.setDisplayName("管理員");
        user.setRole("ADMIN");

        when(jwtUtils.validateRefreshToken("old-refresh")).thenReturn(true);
        when(jwtUtils.getUsernameFromToken("old-refresh")).thenReturn("admin");
        when(redisService.isRefreshTokenValid("admin", "old-refresh")).thenReturn(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(jwtUtils.generateToken("admin", "ADMIN")).thenReturn("new-access");
        when(jwtUtils.generateRefreshToken("admin")).thenReturn("new-refresh");
        when(jwtUtils.getRemainingExpiration("new-access")).thenReturn(86400000L);
        when(jwtUtils.getRefreshExpiration()).thenReturn(604800000L);

        LoginResult result = authService.refresh("old-refresh");

        assertThat(result.loginResponse().getToken()).isEqualTo("new-access");
        assertThat(result.refreshToken()).isEqualTo("new-refresh");
        verify(redisService).addRefreshToken("admin", "new-refresh", 604800000L);
        verify(redisService).addSession("admin", "ADMIN", 86400000L);
    }

    @Test
    void refresh_whenInvalidJwt_shouldThrow() {
        when(jwtUtils.validateRefreshToken("bad-token")).thenReturn(false);

        assertThatThrownBy(() -> authService.refresh("bad-token"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Refresh token 無效");
    }

    @Test
    void refresh_whenTokenNotInRedis_shouldThrow() {
        when(jwtUtils.validateRefreshToken("stale-token")).thenReturn(true);
        when(jwtUtils.getUsernameFromToken("stale-token")).thenReturn("admin");
        when(redisService.isRefreshTokenValid("admin", "stale-token")).thenReturn(false);

        assertThatThrownBy(() -> authService.refresh("stale-token"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Refresh token 已失效");
    }

    // ── logout ────────────────────────────────────────────────────────────

    @Test
    void logout_whenTokenValid_shouldBlacklistAndClearSession() {
        when(jwtUtils.getUsernameFromToken("valid-token")).thenReturn("admin");
        when(jwtUtils.getRemainingExpiration("valid-token")).thenReturn(3600000L);

        authService.logout("valid-token");

        verify(redisService).addToBlacklist("valid-token", "admin", 3600000L);
        verify(redisService).removeSession("admin");
        verify(redisService).removeRefreshToken("admin");
    }

    @Test
    void logout_whenTokenExpired_shouldSkipBlacklistButClearSession() {
        when(jwtUtils.getUsernameFromToken("expired-token")).thenReturn("admin");
        when(jwtUtils.getRemainingExpiration("expired-token")).thenReturn(0L);

        authService.logout("expired-token");

        verify(redisService, never()).addToBlacklist(anyString(), anyString(), anyLong());
        verify(redisService).removeSession("admin");
        verify(redisService).removeRefreshToken("admin");
    }
}
