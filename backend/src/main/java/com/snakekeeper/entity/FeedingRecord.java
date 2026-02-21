package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 餵食記錄實體類
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedingRecord {

    private Long id;
    private Long snakeId;
    private String snakeCode;
    private LocalDate fedDate;
    private String foodType;      // 從 JOIN 取得的食物類型（可能多個）
    private Integer quantity;     // 從 JOIN 取得的總數量
    private Double cost;
    private String result;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}

