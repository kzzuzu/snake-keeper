package com.snakekeeper.service;

import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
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

    @Test
    void login_shouldReturnToken() {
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
        when(jwtUtils.getRemainingExpiration("jwt-token")).thenReturn(86400000L);

        LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("admin");
        assertThat(response.getRole()).isEqualTo("ADMIN");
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

    @Test
    void logout_whenTokenValid_shouldBlacklist() {
        when(jwtUtils.getUsernameFromToken("valid-token")).thenReturn("admin");
        when(jwtUtils.getRemainingExpiration("valid-token")).thenReturn(3600000L);

        authService.logout("valid-token");

        verify(redisService).addToBlacklist("valid-token", "admin", 3600000L);
    }

    @Test
    void logout_whenTokenExpired_shouldNotBlacklist() {
        when(jwtUtils.getUsernameFromToken("expired-token")).thenReturn("admin");
        when(jwtUtils.getRemainingExpiration("expired-token")).thenReturn(0L);

        authService.logout("expired-token");

        verify(redisService, never()).addToBlacklist(anyString(), anyString(), anyLong());
    }
}
