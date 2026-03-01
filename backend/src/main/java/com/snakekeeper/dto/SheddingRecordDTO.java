package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "蛻皮記錄")
public class SheddingRecordDTO {

    @Schema(description = "記錄 ID", example = "1")
    private Long id;

    @Schema(description = "蛇隻 ID", example = "1")
    private Long snakeId;

    @Schema(description = "蛻皮完成日期", example = "2024-02-15")
    private LocalDate shedDate;

    @Schema(description = "藍眼期開始日期", example = "2024-02-08")
    private LocalDate bluePhaseStartDate;

    @Schema(description = "蛻皮狀態（COMPLETE=完整 / INCOMPLETE=不完整）", example = "COMPLETE",
            allowableValues = {"COMPLETE", "INCOMPLETE"})
    private String status;

    @Schema(description = "蛻皮狀態中文標籤", example = "完整")
    private String statusLabel;

    @Schema(description = "備註")
    private String notes;

}
