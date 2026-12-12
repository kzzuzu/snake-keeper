package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 蛇隻資料 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "蛇隻資料")
public class SnakeDTO {

    @Schema(description = "蛇隻 ID", example = "1")
    private Long id;

    @NotBlank(message = "蛇隻代號不得為空")
    @Schema(description = "蛇隻代號", example = "BP001")
    private String code;

    @NotNull(message = "品種不得為空")
    @Schema(description = "品種 ID", example = "2")
    private Integer speciesId;

    @Schema(description = "品種代碼", example = "BP")
    private String speciesCode;

    @Schema(description = "品種名稱", example = "Ball Python")
    private String speciesName;

    @Schema(description = "品相（中文）", example = "香蕉")
    private String morphZh;

    @Schema(description = "品相（英文）", example = "Banana")
    private String morphEn;

    @NotBlank(message = "性別不得為空")
    @Schema(description = "性別（M=公 / F=母）", example = "M", allowableValues = {"M", "F"})
    private String gender;

    @Schema(description = "性別中文標籤", example = "公")
    private String genderLabel;

    @Schema(description = "出生日期", example = "2023-05-01")
    private LocalDate birthDate;

    @NotBlank(message = "出生年不得為空")
    @Pattern(regexp = "^\\d{2}$", message = "出生年須為兩位數字")
    @Schema(description = "出生年份（不確定確切日期時使用）", example = "2023")
    private String birthYear;

    @NotBlank(message = "生長階段不得為空")
    @Schema(description = "生長階段", example = "JUVENILE",
            allowableValues = {"JUVENILE", "SUB_ADULT", "ADULT", "BREEDER"})
    private String growthStage;

    @Schema(description = "生長階段中文標籤", example = "幼體")
    private String growthStageLabel;

    @NotBlank(message = "來源不得為空")
    @Schema(description = "來源", example = "SELF_BRED",
            allowableValues = {"SELF_BRED", "VENDOR", "EXCHANGE"})
    private String source;

    @Schema(description = "來源中文標籤", example = "自繁")
    private String sourceLabel;

    @NotNull(message = "入庫日期不得為空")
    @Schema(description = "入庫日期", example = "2023-06-15")
    private LocalDate arrivalDate;

    @Schema(description = "離場日期", example = "2024-01-10")
    private LocalDate departureDate;

    @NotBlank(message = "狀態不得為空")
    @Schema(description = "狀態", example = "IN_STOCK",
            allowableValues = {"IN_STOCK", "DEAD", "SICK", "SOLD"})
    private String status;

    @Schema(description = "狀態中文標籤", example = "在庫")
    private String statusLabel;

    @PositiveOrZero(message = "購入成本不得為負數")
    @Digits(integer = 10, fraction = 0, message = "取得成本須為整數")
    @Schema(description = "購入成本", example = "3000.00")
    private BigDecimal acquisitionCost;

    @PositiveOrZero(message = "售出價格不能為負數")
    @Digits(integer = 10, fraction = 0, message = "售出價格須為整數")
    @Schema(description = "售出價格", example = "5000.00")
    private BigDecimal salePrice;

    @Schema(description = "用途說明", example = "自繁種蛇")
    private String intendedUse;

    @Schema(description = "父蛇 ID", example = "5")
    private Long fatherId;

    @Schema(description = "父蛇代號（JOIN 欄位）", example = "BP005")
    private String fatherCode;

    @Schema(description = "母蛇 ID", example = "6")
    private Long motherId;

    @Schema(description = "母蛇代號（JOIN 欄位）", example = "BP006")
    private String motherCode;

    @Schema(description = "備註")
    private String notes;

    @Schema(description = "工作室 ID", example = "1")
    private Integer studioId;

    @Schema(description = "工作室名稱（JOIN 欄位）", example = "主工作室")
    private String studioName;

    @Schema(description = "最後餵食日期", example = "2024-02-10")
    private LocalDate lastFedDate;

    @Schema(description = "預計下次餵食日期", example = "2024-02-17")
    private LocalDate nextFeedDate;

    @Schema(description = "最後耗材更新日期", example = "2024-02-15")
    private LocalDate lastSupplyDate;

    @Schema(description = "獸醫備註（從 health_records 取得最新記錄）", example = "健康狀況良好")
    private String vetNotes;

    @Schema(description = "生效的餵食間隔天數（唯讀）：有自訂值用自訂值，否則為品種預設", example = "7")
    private Integer feedIntervalDays;

    @Min(value = 1, message = "餵食週期須介於 1～255 天")
    @Max(value = 255, message = "餵食週期須介於 1～255 天")
    @Schema(description = "自訂餵食間隔天數，null 表示沿用品種預設", example = "10")
    private Integer customFeedIntervalDays;

    @Schema(description = "品種預設餵食間隔天數（從 feeding_rules 取得，唯讀）", example = "7")
    private Integer defaultFeedIntervalDays;

    @Schema(description = "上次餵食飼料名稱（多種以頓號分隔）", example = "小白鼠 M、無毛")
    private String lastFedFeederNames;

    @Schema(description = "上一餐飼料與數量（多種以頓號分隔）", example = "無毛×2、跳跳×1")
    private String lastFedFeederSummary;

    @Schema(description = "上次餵食飼料 ID（單一飼料時才有值，多種時為 null）", example = "2")
    private Integer lastFedFeederProductId;

}
