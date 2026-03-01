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

    private Long id;                    // feeding_records.id
    private Long feedingRecordItemId;   // feeding_record_items.id（用於編輯單一飼料項目）
    private Integer feederProductId;    // feeding_record_items.feeder_product_id
    private Long snakeId;
    private String snakeCode;
    private String gender;
    private String species;
    private String morph;
    private String growthStage;
    private LocalDate fedDate;
    private String foodType;      // 從 JOIN 取得的食物類型
    private Integer quantity;     // 從 JOIN 取得的數量
    private Double cost;
    private String result;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}

