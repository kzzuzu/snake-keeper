package com.snakekeeper.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "支出記錄")
public class ExpenseDTO {

    @Schema(description = "支出 ID", example = "1")
    private Long id;

    @NotNull(message = "支出日期不得為空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "支出日期", example = "2024-03-01")
    private LocalDate expenseDate;

    @NotBlank(message = "分類不得為空")
    @Schema(description = "支出分類", example = "FEED",
            allowableValues = {"FEED", "EQUIPMENT", "MEDICAL", "WATER", "ELECTRICITY", "CONSUMABLE", "SNAKE_PURCHASE", "OTHER"})
    private String category;

    @Schema(description = "支出分類中文標籤", example = "飼料費")
    private String categoryLabel;

    @NotNull(message = "金額不得為空")
    @Positive(message = "金額必須大於零")
    @Digits(integer = 10, fraction = 0, message = "金額須為整數")
    @Schema(description = "金額", example = "500.00")
    private BigDecimal amount;

    @NotBlank(message = "支出說明不得為空")
    @Schema(description = "支出說明", example = "購買小白鼠 10 隻")
    private String description;

    @Schema(description = "關聯健康記錄 ID（醫療費用時使用）", example = "3")
    private Long healthRecordId;

    @Schema(description = "備註")
    private String notes;
}
