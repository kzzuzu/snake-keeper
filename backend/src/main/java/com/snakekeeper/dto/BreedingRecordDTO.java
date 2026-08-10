package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "交配紀錄")
public class BreedingRecordDTO {

    @Schema(description = "紀錄 ID", example = "1")
    private Long id;

    @NotNull(message = "公蛇不得為空")
    @Schema(description = "公蛇 ID", example = "1")
    private Long maleSnakeId;

    @Schema(description = "公蛇代號", example = "M-001")
    private String maleSnakeCode;

    @NotNull(message = "母蛇不得為空")
    @Schema(description = "母蛇 ID", example = "2")
    private Long femaleSnakeId;

    @Schema(description = "母蛇代號", example = "F-001")
    private String femaleSnakeCode;

    @NotNull(message = "交配開始日期不得為空")
    @Schema(description = "交配開始日期", example = "2024-01-10")
    private LocalDate breedingStartDate;

    @Schema(description = "交配結束日期", example = "2024-01-20")
    private LocalDate breedingEndDate;

    @Schema(description = "交配批次編號", example = "2024-B001")
    private String batchCode;

    @Schema(description = "產卵日期", example = "2024-03-15")
    private LocalDate eggLayingDate;

    @Schema(description = "孵化日期", example = "2024-05-20")
    private LocalDate hatchingDate;

    @PositiveOrZero(message = "生蛋數不能為負數")
    @Max(value = 999, message = "生蛋數不能超過 999")
    @Schema(description = "生蛋數", example = "6")
    private Integer eggCount;

    @PositiveOrZero(message = "成功存活數不能為負數")
    @Max(value = 999, message = "成功存活數不能超過 999")
    @Schema(description = "成功存活數", example = "5")
    private Integer survivalCount;

    @Schema(description = "備註", example = "第一次配對，狀況良好")
    private String notes;

}
