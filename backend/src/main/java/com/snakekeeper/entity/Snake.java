package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 蛇隻基本資料實體類
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Snake {

    private Long id;
    private String code;
    private Integer speciesId;
    private String speciesCode;   // JOIN from species.code
    private String speciesName;   // JOIN from species.name_zh
    private String morphZh;
    private String morphEn;
    private String gender;        // M / F
    private LocalDate birthDate;
    private String birthYear;
    private String growthStage;   // JUVENILE / SUB_ADULT / ADULT / BREEDER
    private String source;        // SELF_BRED / VENDOR / EXCHANGE
    private LocalDate arrivalDate;
    private LocalDate departureDate;
    private String status;        // IN_STOCK / DEAD / SICK / SOLD
    private BigDecimal acquisitionCost;
    private BigDecimal salePrice;
    private String intendedUse;
    private Long fatherId;
    private String fatherCode;    // JOIN from father snake
    private Long motherId;
    private String motherCode;    // JOIN from mother snake
    private String notes;
    private Integer studioId;
    private String studioName;    // JOIN from studio
    private LocalDate lastFedDate;
    private LocalDate nextFeedDate;
    private LocalDate lastSupplyDate; // 最後耗材更新日期
    private String vetNotes;      // JOIN from health_records (最新記錄)
    private Integer feedIntervalDays;        // 生效週期：自訂值，否則 feeding_rules 品種預設
    private Integer customFeedIntervalDays;  // snakes.custom_feed_interval_days，NULL 表示沿用品種預設
    private Integer defaultFeedIntervalDays; // JOIN from feeding_rules（品種預設）
    private String lastFedFeederNames;      // JOIN from feeding_records + feeding_record_items
    private String lastFedFeederSummary;    // 上一餐飼料與數量，例如「無毛×2、跳跳×1」
    private Integer lastFedFeederProductId; // 單一飼料時才有值，多種時為 null
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
