package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 訂單品項 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "訂單品項資料")
public class OrderItemDTO {

    @Schema(description = "品項 ID")
    private Long id;

    @Schema(description = "訂單 ID")
    private Long orderId;

    @Schema(description = "蛇的 ID")
    private Long snakeId;

    @Schema(description = "蛇的代碼")
    private String snakeCode;

    @Schema(description = "蛇的品系（英文優先，無英文才顯示中文）")
    private String snakeMorph;

    @PositiveOrZero(message = "原價不能為負數")
    @Schema(description = "原價")
    private BigDecimal originalPrice;

    @PositiveOrZero(message = "品項折扣不能為負數")
    @Schema(description = "品項折扣金額")
    private BigDecimal discountAmount;

    @Schema(description = "品項折扣備註")
    private String discountNotes;

    @PositiveOrZero(message = "實際售價不能為負數")
    @Schema(description = "實際售價")
    private BigDecimal actualPrice;

    @Schema(description = "品項狀態：ACTIVE/RETURNED/CANCELLED")
    private String status;

    @Schema(description = "品項狀態（中文）")
    private String statusLabel;

    @Schema(description = "退貨原因：DEAD/SICK/OTHER")
    private String returnReason;

    @Schema(description = "退貨原因（中文）")
    private String returnReasonLabel;

    @Schema(description = "退貨備註")
    private String returnNotes;

    @Schema(description = "建立時間")
    private LocalDateTime createdAt;

    @Schema(description = "更新時間")
    private LocalDateTime updatedAt;

}
