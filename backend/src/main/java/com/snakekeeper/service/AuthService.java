package com.snakekeeper.service;

import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.entity.User;
import com.snakekeeper.exception.AuthException;
import com.snakekeeper.repository.UserJdbcRepository;
import com.snakekeeper.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserJdbcRepository userRepository;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final RedisService redisService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // TODO: 測試模式 — 暫時跳過帳號密碼驗證，正式上線前須恢復
        // User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new AuthException("帳號或密碼錯誤"));
        //
        // if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        //     throw new AuthException("帳號或密碼錯誤");
        // }
        //
        // String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        // long expiresIn = jwtUtils.getRemainingExpiration(token);
        // return new LoginResponse(token, user.getUsername(), user.getRole(), expiresIn);

        String token = jwtUtils.generateToken(request.getUsername(), "ADMIN");
        long expiresIn = jwtUtils.getRemainingExpiration(token);
        return new LoginResponse(token, request.getUsername(), "ADMIN", expiresIn);
    }

    public void logout(String token) {
        long remaining = jwtUtils.getRemainingExpiration(token);
        if (remaining > 0) {
            redisService.addToBlacklist(token, remaining);
        }
    }
}
