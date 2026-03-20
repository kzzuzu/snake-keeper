package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 訂單實體類
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private Long id;
    private Long customerId;
    private LocalDate orderDate;
    private String deliveryMethod;   // KURONEKO / AIR / PICKUP / PERSONAL
    private String orderStatus;      // PENDING / CONFIRMED / SHIPPED / COMPLETED / CANCELLED
    private String paymentStatus;    // UNPAID / DEPOSIT_PAID / FULLY_PAID / REFUNDED
    private String paymentMethod;    // BANK_TRANSFER / CASH / CREDIT_CARD / MOBILE_PAYMENT
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private String discountNotes;
    private BigDecimal totalAmount;
    private BigDecimal depositAmount;
    private LocalDate depositPaidDate;
    private BigDecimal balanceAmount;
    private LocalDate balancePaidDate;
    private String trackingNumber;
    private LocalDate shippedDate;
    private LocalDate deliveredDate;
    private BigDecimal refundAmount;
    private String refundDirection;  // TO_CUSTOMER / FROM_CUSTOMER
    private LocalDate refundDate;
    private String refundNotes;
    private String bank;
    private String accountLastFive;
    private String paymentNotes;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
