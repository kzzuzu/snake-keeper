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

    /**
     * 使用者登入，驗證帳號密碼後發放 JWT token 並建立 Redis session。
     *
     * @param request 登入請求（帳號與密碼）
     * @return 包含 JWT token、使用者資訊與到期時間的登入結果
     * @throws AuthException 帳號不存在或密碼錯誤時
     */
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

    /**
     * 使用者登出，將 token 加入黑名單並移除 Redis session。
     * token 無效時靜默忽略，不拋出例外。
     *
     * @param token 使用者持有的 JWT token
     */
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
