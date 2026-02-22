package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "登入請求")
public class LoginRequest {

    @NotBlank
    @Schema(description = "帳號", example = "admin")
    private String username;

    @NotBlank
    @Schema(description = "密碼", example = "password")
    private String password;
}
