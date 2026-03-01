package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 飼料品項 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "飼料品項")
public class FeederProductDTO {

    @Schema(description = "飼料 ID", example = "1")
    private Integer id;

    @Schema(description = "飼料名稱", example = "無毛")
    private String name;

    @Schema(description = "包裝數量", example = "50")
    private Integer packageQty;

    @Schema(description = "包裝價格", example = "750.00")
    private BigDecimal packagePrice;

    @Schema(description = "單隻價格", example = "15.00")
    private BigDecimal unitPrice;

}
