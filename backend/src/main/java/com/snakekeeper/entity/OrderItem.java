package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 訂單品項實體類
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    private Long id;
    private Long orderId;
    private Long snakeId;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private String discountNotes;
    private BigDecimal actualPrice;
    private String status;
    private String returnReason;
    private String returnNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
