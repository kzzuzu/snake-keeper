package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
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
@Schema(description = "體重記錄")
public class WeightRecordDTO {

    @Schema(description = "記錄 ID", example = "1")
    private Long id;

    @NotNull(message = "蛇隻不得為空")
    @Schema(description = "蛇隻 ID", example = "1")
    private Long snakeId;

    @NotNull(message = "量測日期不得為空")
    @Schema(description = "量測日期", example = "2024-02-10")
    private LocalDate weighedDate;

    @NotNull(message = "體重不得為空")
    @Positive(message = "體重必須大於零")
    @Digits(integer = 6, fraction = 1, message = "體重最多到小數點後一位")
    @Schema(description = "體重（公克）", example = "350.5")
    private BigDecimal weightG;

    @Schema(description = "備註")
    private String notes;

}
