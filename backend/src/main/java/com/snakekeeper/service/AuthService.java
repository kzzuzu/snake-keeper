package com.snakekeeper.service;

import com.snakekeeper.dto.LoginRequest;
import com.snakekeeper.dto.LoginResponse;
import com.snakekeeper.dto.LoginResult;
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
     * 使用者登入，驗證帳號密碼後同時發放 access token 與 refresh token。
     *
     * @param request 登入請求（帳號與密碼）
     * @return 包含登入回應與 refresh token 的結果
     * @throws AuthException 帳號不存在或密碼錯誤時
     */
    @Transactional(readOnly = true)
    public LoginResult login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthException("帳號或密碼錯誤"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException("帳號或密碼錯誤");
        }

        String accessToken = jwtUtils.generateToken(user.getUsername(), user.getRole());
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername());
        long expiresIn = jwtUtils.getRemainingExpiration(accessToken);

        redisService.addSession(user.getUsername(), user.getRole(), expiresIn);
        redisService.addRefreshToken(user.getUsername(), refreshToken, jwtUtils.getRefreshExpiration());

        LoginResponse response = new LoginResponse(accessToken, user.getUsername(), user.getDisplayName(), user.getRole(), expiresIn);
        return new LoginResult(response, refreshToken);
    }

    /**
     * 使用 refresh token 換取新的 access token，同時輪替 refresh token。
     *
     * @param refreshToken 來自 HttpOnly Cookie 的 refresh token
     * @return 包含新登入資訊與新 refresh token 的結果
     * @throws AuthException refresh token 無效或已失效時
     */
    @Transactional(readOnly = true)
    public LoginResult refresh(String refreshToken) {
        if (!jwtUtils.validateRefreshToken(refreshToken)) {
            throw new AuthException("Refresh token 無效");
        }

        String username = jwtUtils.getUsernameFromToken(refreshToken);

        if (!redisService.isRefreshTokenValid(username, refreshToken)) {
            throw new AuthException("Refresh token 已失效，請重新登入");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("使用者不存在"));

        String newAccessToken = jwtUtils.generateToken(user.getUsername(), user.getRole());
        String newRefreshToken = jwtUtils.generateRefreshToken(user.getUsername());
        long expiresIn = jwtUtils.getRemainingExpiration(newAccessToken);

        redisService.addRefreshToken(user.getUsername(), newRefreshToken, jwtUtils.getRefreshExpiration());
        redisService.addSession(user.getUsername(), user.getRole(), expiresIn);

        LoginResponse response = new LoginResponse(newAccessToken, user.getUsername(), user.getDisplayName(), user.getRole(), expiresIn);
        return new LoginResult(response, newRefreshToken);
    }

    /**
     * 使用者登出，將 access token 加入黑名單並清除所有 session 資料。
     *
     * @param token 使用者持有的 JWT access token
     */
    public void logout(String token) {
        try {
            String username = jwtUtils.getUsernameFromToken(token);
            long remaining = jwtUtils.getRemainingExpiration(token);
            if (remaining > 0) {
                redisService.addToBlacklist(token, username, remaining);
            }
            redisService.removeSession(username);
            redisService.removeRefreshToken(username);
        } catch (Exception ignored) {}
    }
}
