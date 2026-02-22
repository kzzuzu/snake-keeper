package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 餵食記錄 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "餵食記錄")
public class FeedingRecordDTO {

    @Schema(description = "記錄 ID", example = "1")
    private Long id;

    @Schema(description = "餵食日期", example = "2024-02-10")
    private LocalDate fedDate;

    @Schema(description = "食物種類", example = "凍鼠")
    private String foodType;

    @Schema(description = "數量", example = "1")
    private Integer quantity;

    @Schema(description = "成本", example = "30.0")
    private Double cost;

    @Schema(description = "進食結果", example = "成功")
    private String result;

    @Schema(description = "備註")
    private String notes;

}

