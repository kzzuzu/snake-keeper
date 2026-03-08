package com.snakekeeper.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SnakeProfitLossDTO {
    private BigDecimal acquisitionCost;
    private BigDecimal feedCost;
    private BigDecimal medicalCost;
    private BigDecimal salePrice;
    private BigDecimal grossProfit;
    private Long orderId;
    private String customerName;
    private List<FeedingCostItem> feedingRecords;
    private List<MedicalCostItem> medicalRecords;

    @Data
    public static class FeedingCostItem {
        private String fedDate;
        private String foodType;
        private Integer quantity;
        private Double cost;
    }

    @Data
    public static class MedicalCostItem {
        private String recordDate;
        private String description;
        private BigDecimal cost;
    }
}
