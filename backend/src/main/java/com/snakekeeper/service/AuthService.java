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
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new AuthException("帳號或密碼錯誤"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException("帳號或密碼錯誤");
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        long expiresIn = jwtUtils.getRemainingExpiration(token);
        redisService.addSession(user.getUsername(), user.getRole(), expiresIn);
        return new LoginResponse(token, user.getUsername(), user.getDisplayName(), user.getRole(), expiresIn);
    }

    public void logout(String token) {
        try {
            String username = jwtUtils.getUsernameFromToken(token);
            long remaining = jwtUtils.getRemainingExpiration(token);
            if (remaining > 0) {
                redisService.addToBlacklist(token, username, remaining);
            }
            redisService.removeSession(username);
        } catch (Exception ignored) {}
    }
}
