package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "交配紀錄")
public class BreedingRecordDTO {

    @Schema(description = "紀錄 ID")
    private Long id;

    @Schema(description = "公蛇 ID")
    private Long maleSnakeId;

    @Schema(description = "公蛇代號")
    private String maleSnakeCode;

    @Schema(description = "母蛇 ID")
    private Long femaleSnakeId;

    @Schema(description = "母蛇代號")
    private String femaleSnakeCode;

    @Schema(description = "交配開始日期")
    private LocalDate breedingStartDate;

    @Schema(description = "交配結束日期")
    private LocalDate breedingEndDate;

    @Schema(description = "交配批次編號")
    private String batchCode;

    @Schema(description = "產卵日期")
    private LocalDate eggLayingDate;

    @Schema(description = "孵化日期")
    private LocalDate hatchingDate;

    @Schema(description = "生蛋數")
    private Integer eggCount;

    @Schema(description = "成功存活數")
    private Integer survivalCount;

    @Schema(description = "備註")
    private String notes;

}
