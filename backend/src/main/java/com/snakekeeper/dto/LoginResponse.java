package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "登入回應")
public class LoginResponse {

    @Schema(description = "JWT Token")
    private String token;

    @Schema(description = "帳號", example = "admin")
    private String username;

    @Schema(description = "顯示名稱", example = "管理員")
    private String displayName;

    @Schema(description = "角色", example = "ADMIN")
    private String role;

    @Schema(description = "Token 有效秒數", example = "86400")
    private long expiresIn;
}
