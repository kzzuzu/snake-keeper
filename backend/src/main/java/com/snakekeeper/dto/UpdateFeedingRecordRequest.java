package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 更新餵食記錄請求 DTO
 * 不含 snakeId：記錄所屬的蛇隻一律以資料庫為準，不可透過編輯變更
 */
@Data
@Schema(description = "更新餵食記錄請求")
public class UpdateFeedingRecordRequest {

    @NotNull(message = "餵食日期不得為空")
    @Schema(description = "餵食日期", example = "2026-02-24", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fedDate;

    @NotBlank(message = "餵食結果不得為空")
    @Schema(description = "結果：ATE / REFUSED / SKIPPED_SHEDDING / SKIPPED_BREEDING",
            example = "ATE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String result;

    @Schema(description = "備註", example = "食慾良好")
    private String notes;

    @Valid
    @Schema(description = "飼料明細（result 為 ATE 時必填；itemId 有值為更新既有明細，無值為新增）")
    private List<CreateFeedingRecordRequest.FoodItem> items;
}
