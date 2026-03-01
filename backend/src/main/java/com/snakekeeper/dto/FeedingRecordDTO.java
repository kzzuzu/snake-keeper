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

    @Schema(description = "記錄 ID (feeding_records.id)", example = "1")
    private Long id;

    @Schema(description = "飼料項目 ID (feeding_record_items.id)", example = "1")
    private Long feedingRecordItemId;

    @Schema(description = "飼料產品 ID", example = "2")
    private Integer feederProductId;

    @Schema(description = "蛇隻代號", example = "MBP2200001")
    private String snakeCode;

    @Schema(description = "性別", example = "M")
    private String gender;

    @Schema(description = "性別中文標籤", example = "公")
    private String genderLabel;

    @Schema(description = "品種", example = "Ball Python")
    private String species;

    @Schema(description = "品系", example = "Enchi")
    private String morph;

    @Schema(description = "階段", example = "ADULT")
    private String growthStage;

    @Schema(description = "階段中文標籤", example = "成體")
    private String growthStageLabel;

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

