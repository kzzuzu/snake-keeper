package com.snakekeeper.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class YearlyFinanceDTO {
    private String year;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpense;
    private BigDecimal netProfit;
    private double profitMargin;
    private List<MonthTrendRow> monthlyTrend;

    @Data
    public static class MonthTrendRow {
        private String month;
        private BigDecimal feed;
        private BigDecimal equipment;
        private BigDecimal medical;
        private BigDecimal water;
        private BigDecimal electricity;
        private BigDecimal consumable;
        private BigDecimal snakeAcquisition;
        private BigDecimal other;
        private BigDecimal revenue;
        private BigDecimal profit;
    }
}
