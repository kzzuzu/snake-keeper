package com.snakekeeper.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class MonthlyFinanceDTO {
    private String month;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpense;
    private BigDecimal netProfit;
    private double profitMargin;
    private List<OrderSummaryItem> orders;
    private List<ExpenseCategoryItem> expenseByCategory;

    @Data
    public static class OrderSummaryItem {
        private Long id;
        private String orderDate;
        private String customerName;
        private String orderStatus;
        private String orderStatusLabel;
        private BigDecimal totalAmount;
    }

    @Data
    public static class ExpenseCategoryItem {
        private String categoryKey;
        private String categoryLabel;
        private int count;
        private BigDecimal amount;
    }
}
