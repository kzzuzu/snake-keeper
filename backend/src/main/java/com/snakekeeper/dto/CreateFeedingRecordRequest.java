package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 建立餵食記錄請求 DTO
 */
@Data
@Schema(description = "建立餵食記錄請求")
public class CreateFeedingRecordRequest {

    @Schema(description = "蛇隻 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long snakeId;

    @Schema(description = "餵食日期", example = "2026-02-24", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fedDate;

    @Schema(description = "結果：ATE / REFUSED / SKIPPED_SHEDDING / SKIPPED_BREEDING",
            example = "ATE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String result;

    @Schema(description = "下次餵食日期（選填，由前端計算後傳入）", example = "2026-03-03")
    private LocalDate nextFeedDate;

    @Schema(description = "備註", example = "食慾良好")
    private String notes;

    @Schema(description = "飼料明細（result 為 ATE 時必填）")
    private List<FoodItem> items;

    @Data
    @Schema(description = "飼料明細項目")
    public static class FoodItem {

        @Schema(description = "飼料項目 ID（更新時使用，對應 feeding_record_items.id）", example = "1")
        private Long itemId;

        @Schema(description = "飼料品項 ID", example = "2")
        private Integer feederProductId;

        @Schema(description = "數量", example = "1")
        private Integer quantity;
    }
}
