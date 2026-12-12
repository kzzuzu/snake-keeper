package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 批次快速記錄請求
 */
@Data
@Schema(description = "批次快速記錄請求")
public class QuickFeedBatchRequest {

    @Valid
    @NotEmpty(message = "請至少勾選一隻蛇")
    @Size(max = 500, message = "一次最多 500 隻")
    @Schema(description = "要快速記錄的蛇隻")
    private List<Item> items;

    @Data
    @Schema(description = "單一蛇隻的快速記錄設定")
    public static class Item {

        @NotNull(message = "蛇隻不得為空")
        @Schema(description = "蛇隻 ID", example = "1")
        private Long snakeId;

        @Min(value = 1, message = "餵食週期須介於 1～255 天")
        @Max(value = 255, message = "餵食週期須介於 1～255 天")
        @Schema(description = "餵食週期（選填）：與目前生效週期不同時存成自訂週期，等於品種預設時改用品種預設", example = "10")
        private Integer feedIntervalDays;

        @Schema(description = "是否回到品種預設週期；為 true 時忽略 feedIntervalDays", example = "false")
        private Boolean resetFeedInterval;
    }
}
