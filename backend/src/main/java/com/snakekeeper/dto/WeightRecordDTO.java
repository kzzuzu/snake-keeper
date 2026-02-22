package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "蛇隻 ID", example = "1")
    private Long snakeId;

    @Schema(description = "量測日期", example = "2024-02-10")
    private LocalDate weighedDate;

    @Schema(description = "體重（公克）", example = "350.5")
    private BigDecimal weightG;

    @Schema(description = "備註")
    private String notes;

}
