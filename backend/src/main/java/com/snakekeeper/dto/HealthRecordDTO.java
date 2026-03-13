package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "健康記錄")
public class HealthRecordDTO {

    @Schema(description = "記錄 ID", example = "1")
    private Long id;

    @NotNull(message = "蛇隻不得為空")
    @Schema(description = "蛇隻 ID", example = "1")
    private Long snakeId;

    @NotNull(message = "記錄日期不得為空")
    @Schema(description = "記錄日期", example = "2024-02-10")
    private LocalDate recordDate;

    @NotBlank(message = "問題類型不得為空")
    @Schema(description = "問題類型", example = "RESPIRATORY")
    private String type;

    @Schema(description = "問題類型中文標籤", example = "健康檢查")
    private String typeLabel;

    @Schema(description = "症狀描述", example = "呼吸有雜音")
    private String description;

    @Schema(description = "治療方式", example = "抗生素口服")
    private String treatment;

    @Schema(description = "是否就醫", example = "true")
    private Boolean hasVetVisit;

    @Schema(description = "獸醫備註")
    private String vetNotes;

    @Schema(description = "狀態（ONGOING=治療中 / RESOLVED=已解決）", example = "RESOLVED",
            allowableValues = {"ONGOING", "RESOLVED"})
    private String status;

    @Schema(description = "備註")
    private String notes;

}
