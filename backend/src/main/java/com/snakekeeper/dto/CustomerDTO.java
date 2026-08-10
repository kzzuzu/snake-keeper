package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 客戶 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "客戶資料")
public class CustomerDTO {

    @Schema(description = "客戶 ID", example = "1")
    private Long id;

    @NotBlank(message = "姓名不得為空")
    @Schema(description = "姓名或公司名稱", example = "王小明")
    private String name;

    @Schema(description = "性別 (MALE/FEMALE/OTHER)", example = "MALE")
    private String gender;

    @Schema(description = "性別顯示文字", example = "男")
    private String genderLabel;

    @Schema(description = "生日", example = "1990-01-01")
    private LocalDate birthday;

    @Pattern(regexp = "^$|^[0-9+\\-() ]{8,15}$", message = "手機號碼格式不正確")
    @Schema(description = "手機號碼", example = "0912345678")
    private String phone;

    @Pattern(regexp = "^$|^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "Email 格式不正確")
    @Schema(description = "電子郵件", example = "user@example.com")
    private String email;

    @Schema(description = "國家", example = "台灣")
    private String country;

    @Schema(description = "地址", example = "台北市信義區信義路100號")
    private String address;

    @Pattern(regexp = "^$|^\\d{3}(\\d{3})?$", message = "郵遞區號需為 3 碼或 6 碼數字")
    @Schema(description = "郵遞區號", example = "110")
    private String postalCode;

    @Schema(description = "統一編號", example = "12345678")
    private String taxId;

    @Schema(description = "喜歡的配送時間", example = "下午")
    private String preferredDeliveryTime;

    @Schema(description = "客戶類型", example = "一般客戶")
    private String customerType;

    @Schema(description = "客戶等級", example = "VIP")
    private String customerLevel;

    @Schema(description = "是否在黑名單", example = "false")
    private boolean blacklisted;

    @Schema(description = "預設銀行名稱")
    private String bank;

    @Pattern(regexp = "^$|^\\d{5}$", message = "帳號末五碼需為 5 碼數字")
    @Schema(description = "預設帳號末五碼")
    private String accountLastFive;

    @Schema(description = "備註", example = "喜歡球蟒")
    private String notes;

    @Schema(description = "建立時間")
    private LocalDateTime createdAt;

    @Schema(description = "更新時間")
    private LocalDateTime updatedAt;

}
