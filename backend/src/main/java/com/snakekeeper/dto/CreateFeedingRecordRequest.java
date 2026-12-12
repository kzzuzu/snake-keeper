package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 建立餵食記錄請求 DTO
 */
@Data
@Schema(description = "建立餵食記錄請求")
public class CreateFeedingRecordRequest {

    @NotNull(message = "蛇隻不得為空")
    @Schema(description = "蛇隻 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long snakeId;

    @NotNull(message = "餵食日期不得為空")
    @Schema(description = "餵食日期", example = "2026-02-24", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fedDate;

    @NotBlank(message = "餵食結果不得為空")
    @Schema(description = "結果：ATE / REFUSED / SKIPPED_SHEDDING / SKIPPED_BREEDING",
            example = "ATE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String result;

    @Schema(description = "下次餵食日期（選填，由前端計算後傳入）", example = "2026-03-03")
    private LocalDate nextFeedDate;

    @Schema(description = "備註", example = "食慾良好")
    private String notes;

    @Min(value = 1, message = "餵食週期須介於 1～255 天")
    @Max(value = 255, message = "餵食週期須介於 1～255 天")
    @Schema(description = "餵食週期（選填）：與目前生效週期不同時，存成該蛇的自訂週期", example = "10")
    private Integer feedIntervalDays;

    @Schema(description = "是否回到品種預設週期（清除自訂週期）；為 true 時忽略 feedIntervalDays", example = "false")
    private Boolean resetFeedInterval;

    @Valid
    @Schema(description = "飼料明細（result 為 ATE 時必填）")
    private List<FoodItem> items;

    @Data
    @Schema(description = "飼料明細項目")
    public static class FoodItem {

        @Schema(description = "飼料項目 ID（更新時使用，對應 feeding_record_items.id）", example = "1")
        private Long itemId;

        @NotNull(message = "飼料品項不得為空")
        @Schema(description = "飼料品項 ID", example = "2")
        private Integer feederProductId;

        @NotNull(message = "數量不得為空")
        @Positive(message = "數量必須大於零")
        @Max(value = 20, message = "數量不能超過 20")
        @Schema(description = "數量", example = "1")
        private Integer quantity;
    }
}
