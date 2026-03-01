package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 品種 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "品種資料")
public class SpeciesDTO {

    @Schema(description = "品種 ID", example = "1")
    private Integer id;

    @Schema(description = "品種代碼", example = "BP")
    private String code;

    @Schema(description = "品種中文名稱", example = "球蟒")
    private String nameZh;

    @Schema(description = "品種英文名稱", example = "Ball Python")
    private String nameEn;

}

