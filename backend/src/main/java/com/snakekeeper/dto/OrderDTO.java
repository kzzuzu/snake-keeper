package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 訂單 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "訂單資料")
public class OrderDTO {

    @Schema(description = "訂單 ID")
    private Long id;

    @NotNull(message = "客戶不得為空")
    @Schema(description = "客戶 ID")
    private Long customerId;

    @Schema(description = "客戶姓名（查詢用）")
    private String customerName;

    @NotNull(message = "訂單日期不得為空")
    @Schema(description = "訂單日期")
    private LocalDate orderDate;

    @NotBlank(message = "配送方式不得為空")
    @Schema(description = "配送方式 (KURONEKO/AIR/PICKUP/PERSONAL)")
    private String deliveryMethod;

    @Schema(description = "配送方式中文標籤")
    private String deliveryMethodLabel;

    @Schema(description = "訂單狀態 (PENDING/CONFIRMED/SHIPPED/COMPLETED/CANCELLED)")
    private String orderStatus;

    @Schema(description = "訂單狀態中文標籤")
    private String orderStatusLabel;

    @Schema(description = "付款狀態 (UNPAID/DEPOSIT_PAID/FULLY_PAID/REFUNDED)")
    private String paymentStatus;

    @Schema(description = "付款狀態中文標籤")
    private String paymentStatusLabel;

    @Schema(description = "付款方式 (BANK_TRANSFER/CASH/CREDIT_CARD/MOBILE_PAYMENT)")
    private String paymentMethod;

    @Schema(description = "付款方式中文標籤")
    private String paymentMethodLabel;

    @Schema(description = "原價合計")
    private BigDecimal subtotal;

    @Schema(description = "整筆折扣金額")
    private BigDecimal discountAmount;

    @Schema(description = "整筆折扣備註")
    private String discountNotes;

    @Schema(description = "總金額")
    private BigDecimal totalAmount;

    @Schema(description = "訂金金額")
    private BigDecimal depositAmount;

    @Schema(description = "訂金付款日期")
    private LocalDate depositPaidDate;

    @Schema(description = "尾款金額")
    private BigDecimal balanceAmount;

    @Schema(description = "尾款付款日期")
    private LocalDate balancePaidDate;

    @Schema(description = "物流單號")
    private String trackingNumber;

    @Schema(description = "出貨日期")
    private LocalDate shippedDate;

    @Schema(description = "送達日期")
    private LocalDate deliveredDate;

    @Schema(description = "退款金額（正數）")
    private BigDecimal refundAmount;

    @Schema(description = "退款方向 (TO_CUSTOMER=退款給客戶 / FROM_CUSTOMER=客戶需補款)")
    private String refundDirection;

    @Schema(description = "退款方向說明")
    private String refundDirectionLabel;

    @Schema(description = "退款日期")
    private LocalDate refundDate;

    @Schema(description = "退款備註")
    private String refundNotes;

    @Schema(description = "銀行名稱")
    private String bank;

    @Schema(description = "帳號末五碼")
    private String accountLastFive;

    @Schema(description = "付款備註")
    private String paymentNotes;

    @Schema(description = "備註")
    private String notes;

    @Schema(description = "訂單品項（詳情 API 才會回傳）")
    private List<OrderItemDTO> items;

    @Schema(description = "建立時間")
    private LocalDateTime createdAt;

    @Schema(description = "更新時間")
    private LocalDateTime updatedAt;

}
