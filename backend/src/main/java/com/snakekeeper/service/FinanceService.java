package com.snakekeeper.service;

import com.snakekeeper.dto.MonthlyFinanceDTO;
import com.snakekeeper.dto.SnakeProfitLossDTO;
import com.snakekeeper.dto.YearlyFinanceDTO;
import com.snakekeeper.entity.Expense;
import com.snakekeeper.entity.Order;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceService {

    private final OrderJdbcRepository orderRepository;
    private final ExpenseRepository expenseRepository;
    private final SnakeJdbcRepository snakeRepository;
    private final CustomerJdbcRepository customerRepository;
    private final FeedingRecordJdbcRepository feedingRecordRepository;
    private final OrderItemJdbcRepository orderItemRepository;

    // 支出分類順序與中文標籤，用於月度/年度報表的分類匯總，順序即為前端顯示順序
    private static final List<String[]> EXPENSE_CATEGORIES = List.of(
        new String[]{"FEED",              "飼料費"},
        new String[]{"EQUIPMENT",         "設備費"},
        new String[]{"MEDICAL",           "醫療費"},
        new String[]{"WATER",             "水費"},
        new String[]{"ELECTRICITY",       "電費"},
        new String[]{"CONSUMABLE",        "耗材費"},
        new String[]{"SNAKE_ACQUISITION", "蛇隻採購"},
        new String[]{"OTHER",             "其他支出"}
    );

    /**
     * 計算指定月份的財務摘要，包含訂單收入、各類支出分類與淨利。
     *
     * @param yearMonth 月份字串，格式為 yyyy-MM
     * @return 月度財務 DTO，含收入、支出分類明細與淨利率
     */
    @Cacheable(value = "finance", key = "'monthly:' + #yearMonth")
    @Transactional(readOnly = true)
    public MonthlyFinanceDTO getMonthlyFinance(String yearMonth) {
        log.info("計算月度財務，月份: {}", yearMonth);

        List<Order> orders = orderRepository.findByYearMonth(yearMonth);
        List<Expense> expenses = expenseRepository.findByYearMonth(yearMonth);
        List<Snake> arrivals = snakeRepository.findArrivalsByYearMonth(yearMonth);

        // 建立訂單摘要（含客戶名稱）
        List<MonthlyFinanceDTO.OrderSummaryItem> orderSummaries = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (Order o : orders) {
            MonthlyFinanceDTO.OrderSummaryItem item = new MonthlyFinanceDTO.OrderSummaryItem();
            item.setId(o.getId());
            item.setOrderDate(o.getOrderDate() != null ? o.getOrderDate().toString() : null);
            item.setOrderStatus(o.getOrderStatus());
            item.setOrderStatusLabel(orderStatusLabel(o.getOrderStatus()));
            item.setTotalAmount(o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO);
            if (o.getCustomerId() != null) {
                customerRepository.findById(o.getCustomerId())
                        .ifPresent(c -> item.setCustomerName(c.getName()));
            }
            orderSummaries.add(item);
            totalRevenue = totalRevenue.add(item.getTotalAmount());
        }

        // 計算費用分類
        Map<String, BigDecimal> categoryAmount = new LinkedHashMap<>();
        Map<String, Integer> categoryCount = new LinkedHashMap<>();

        for (Expense e : expenses) {
            String key = "SNAKE_PURCHASE".equals(e.getCategory()) ? "SNAKE_ACQUISITION" : e.getCategory();
            categoryAmount.merge(key, e.getAmount(), BigDecimal::add);
            categoryCount.merge(key, 1, Integer::sum);
        }

        // 加入蛇隻入手成本
        BigDecimal acquisitionCostSum = arrivals.stream()
                .map(s -> s.getAcquisitionCost() != null ? s.getAcquisitionCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (acquisitionCostSum.compareTo(BigDecimal.ZERO) > 0) {
            categoryAmount.merge("SNAKE_ACQUISITION", acquisitionCostSum, BigDecimal::add);
            categoryCount.merge("SNAKE_ACQUISITION", arrivals.size(), Integer::sum);
        }

        BigDecimal totalExpense = categoryAmount.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // 依固定分類順序輸出
        List<MonthlyFinanceDTO.ExpenseCategoryItem> expenseByCategory = new ArrayList<>();
        for (String[] cat : EXPENSE_CATEGORIES) {
            BigDecimal amount = categoryAmount.getOrDefault(cat[0], BigDecimal.ZERO);
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                MonthlyFinanceDTO.ExpenseCategoryItem catItem = new MonthlyFinanceDTO.ExpenseCategoryItem();
                catItem.setCategoryKey(cat[0]);
                catItem.setCategoryLabel(cat[1]);
                catItem.setCount(categoryCount.getOrDefault(cat[0], 0));
                catItem.setAmount(amount);
                expenseByCategory.add(catItem);
            }
        }

        BigDecimal netProfit = totalRevenue.subtract(totalExpense);
        double profitMargin = calcProfitMargin(totalRevenue, totalExpense, netProfit);

        MonthlyFinanceDTO dto = new MonthlyFinanceDTO();
        dto.setMonth(yearMonth);
        dto.setTotalRevenue(totalRevenue);
        dto.setTotalExpense(totalExpense);
        dto.setNetProfit(netProfit);
        dto.setProfitMargin(profitMargin);
        dto.setOrders(orderSummaries);
        dto.setExpenseByCategory(expenseByCategory);
        return dto;
    }

    /**
     * 計算指定年份的財務摘要，包含 12 個月的收支趨勢與年度總計。
     *
     * @param year 年份字串，格式為 yyyy
     * @return 年度財務 DTO，含各月收支明細與年度淨利率
     */
    @Cacheable(value = "finance", key = "'yearly:' + #year")
    @Transactional(readOnly = true)
    public YearlyFinanceDTO getYearlyFinance(String year) {
        log.info("計算年度財務，年份: {}", year);

        List<Order> orders = orderRepository.findByYear(year);
        List<Expense> expenses = expenseRepository.findByYear(year);
        List<Snake> arrivals = snakeRepository.findArrivalsByYear(year);

        // 按月分組訂單收入
        Map<String, BigDecimal> revenueByMonth = new HashMap<>();
        for (Order o : orders) {
            if (o.getOrderDate() == null) continue;
            String mk = o.getOrderDate().toString().substring(0, 7);
            BigDecimal amount = o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO;
            revenueByMonth.merge(mk, amount, BigDecimal::add);
        }

        // 按月分組費用（各分類）
        // map: month -> category -> amount
        Map<String, Map<String, BigDecimal>> expenseByMonthCat = new HashMap<>();
        for (Expense e : expenses) {
            if (e.getExpenseDate() == null) continue;
            String mk = e.getExpenseDate().toString().substring(0, 7);
            String key = "SNAKE_PURCHASE".equals(e.getCategory()) ? "SNAKE_ACQUISITION" : e.getCategory();
            expenseByMonthCat.computeIfAbsent(mk, k -> new HashMap<>())
                             .merge(key, e.getAmount(), BigDecimal::add);
        }

        // 按月分組蛇隻入手成本
        Map<String, BigDecimal> acquisitionByMonth = new HashMap<>();
        for (Snake s : arrivals) {
            if (s.getArrivalDate() == null || s.getAcquisitionCost() == null) continue;
            String mk = s.getArrivalDate().toString().substring(0, 7);
            acquisitionByMonth.merge(mk, s.getAcquisitionCost(), BigDecimal::add);
        }

        // 建立 12 月趨勢
        List<YearlyFinanceDTO.MonthTrendRow> monthlyTrend = new ArrayList<>();
        BigDecimal yearRevenue = BigDecimal.ZERO;
        BigDecimal yearExpense = BigDecimal.ZERO;

        for (int m = 1; m <= 12; m++) {
            String mk = year + "-" + String.format("%02d", m);
            Map<String, BigDecimal> catMap = expenseByMonthCat.getOrDefault(mk, Collections.emptyMap());

            BigDecimal feed           = catMap.getOrDefault("FEED",              BigDecimal.ZERO);
            BigDecimal equipment      = catMap.getOrDefault("EQUIPMENT",          BigDecimal.ZERO);
            BigDecimal medical        = catMap.getOrDefault("MEDICAL",            BigDecimal.ZERO);
            BigDecimal water          = catMap.getOrDefault("WATER",              BigDecimal.ZERO);
            BigDecimal electricity    = catMap.getOrDefault("ELECTRICITY",        BigDecimal.ZERO);
            BigDecimal consumable     = catMap.getOrDefault("CONSUMABLE",         BigDecimal.ZERO);
            BigDecimal snakeAcq       = catMap.getOrDefault("SNAKE_ACQUISITION",  BigDecimal.ZERO)
                                              .add(acquisitionByMonth.getOrDefault(mk, BigDecimal.ZERO));
            BigDecimal other          = catMap.getOrDefault("OTHER",              BigDecimal.ZERO);
            BigDecimal revenue        = revenueByMonth.getOrDefault(mk,           BigDecimal.ZERO);
            BigDecimal monthExpense   = feed.add(equipment).add(medical).add(water)
                                           .add(electricity).add(consumable).add(snakeAcq).add(other);
            BigDecimal profit         = revenue.subtract(monthExpense);

            YearlyFinanceDTO.MonthTrendRow row = new YearlyFinanceDTO.MonthTrendRow();
            row.setMonth(m + " 月");
            row.setFeed(feed);
            row.setEquipment(equipment);
            row.setMedical(medical);
            row.setWater(water);
            row.setElectricity(electricity);
            row.setConsumable(consumable);
            row.setSnakeAcquisition(snakeAcq);
            row.setOther(other);
            row.setRevenue(revenue);
            row.setProfit(profit);
            monthlyTrend.add(row);

            yearRevenue = yearRevenue.add(revenue);
            yearExpense = yearExpense.add(monthExpense);
        }

        BigDecimal netProfit = yearRevenue.subtract(yearExpense);
        double profitMargin = calcProfitMargin(yearRevenue, yearExpense, netProfit);

        YearlyFinanceDTO dto = new YearlyFinanceDTO();
        dto.setYear(year);
        dto.setTotalRevenue(yearRevenue);
        dto.setTotalExpense(yearExpense);
        dto.setNetProfit(netProfit);
        dto.setProfitMargin(profitMargin);
        dto.setMonthlyTrend(monthlyTrend);
        return dto;
    }

    /**
     * 計算單隻蛇的損益，包含入手成本、飼料費、醫療費與售出金額。
     *
     * @param code 蛇隻代號
     * @return 單蛇損益 DTO，含各項成本明細與毛利
     * @throws ResourceNotFoundException 找不到對應代號的蛇隻時
     */
    @Cacheable(value = "finance", key = "'snake:' + #code")
    @Transactional(readOnly = true)
    public SnakeProfitLossDTO getSnakeProfitLoss(String code) {
        log.info("計算單蛇損益，蛇代號: {}", code);

        Snake snake = snakeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("找不到蛇隻，代號: " + code));
        Long snakeId = snake.getId();

        // 入手成本
        BigDecimal acquisitionCost = snake.getAcquisitionCost() != null ? snake.getAcquisitionCost() : BigDecimal.ZERO;

        // 飼料成本（result = '接受' 的記錄）
        var feedingRecords = feedingRecordRepository.findAllBySnakeId(snakeId);
        List<SnakeProfitLossDTO.FeedingCostItem> feedingItems = new ArrayList<>();
        BigDecimal feedCost = BigDecimal.ZERO;
        for (var fr : feedingRecords) {
            if (!"接受".equals(fr.getResult())) continue;
            SnakeProfitLossDTO.FeedingCostItem item = new SnakeProfitLossDTO.FeedingCostItem();
            item.setFedDate(fr.getFedDate() != null ? fr.getFedDate().toString() : null);
            item.setFoodType(fr.getFoodType());
            item.setQuantity(fr.getQuantity());
            item.setCost(fr.getCost());
            feedingItems.add(item);
            if (fr.getCost() != null) feedCost = feedCost.add(BigDecimal.valueOf(fr.getCost()));
        }

        // 醫療費用（依 snake_id via health_records）
        List<Expense> medicalExpenses = expenseRepository.findMedicalBySnakeId(snakeId);
        List<SnakeProfitLossDTO.MedicalCostItem> medicalItems = new ArrayList<>();
        BigDecimal medicalCost = BigDecimal.ZERO;
        for (Expense e : medicalExpenses) {
            SnakeProfitLossDTO.MedicalCostItem item = new SnakeProfitLossDTO.MedicalCostItem();
            item.setRecordDate(e.getExpenseDate() != null ? e.getExpenseDate().toString() : null);
            item.setDescription(e.getDescription());
            item.setCost(e.getAmount());
            medicalItems.add(item);
            medicalCost = medicalCost.add(e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO);
        }

        // 售出資訊
        var saleOpt = orderItemRepository.findSaleBySnakeId(snakeId);
        BigDecimal salePrice = saleOpt.map(s -> s.actualPrice != null ? s.actualPrice : BigDecimal.ZERO)
                .orElse(snake.getSalePrice() != null ? snake.getSalePrice() : BigDecimal.ZERO);
        Long orderId = saleOpt.map(s -> s.orderId).orElse(null);
        String customerName = saleOpt.map(s -> s.customerName).orElse(null);

        BigDecimal totalCost = acquisitionCost.add(feedCost).add(medicalCost);
        BigDecimal grossProfit = salePrice.subtract(totalCost);

        SnakeProfitLossDTO dto = new SnakeProfitLossDTO();
        dto.setAcquisitionCost(acquisitionCost);
        dto.setFeedCost(feedCost);
        dto.setMedicalCost(medicalCost);
        dto.setSalePrice(salePrice);
        dto.setGrossProfit(grossProfit);
        dto.setOrderId(orderId);
        dto.setCustomerName(customerName);
        dto.setFeedingRecords(feedingItems);
        dto.setMedicalRecords(medicalItems);
        return dto;
    }

    private double calcProfitMargin(BigDecimal revenue, BigDecimal expense, BigDecimal netProfit) {
        if (revenue.compareTo(BigDecimal.ZERO) > 0) {
            return netProfit.divide(revenue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return expense.compareTo(BigDecimal.ZERO) > 0 ? -100.0 : 0.0;
    }

    private String orderStatusLabel(String status) {
        if (status == null) return null;
        return switch (status) {
            case "PENDING"   -> "待確認";
            case "CONFIRMED" -> "已確認";
            case "SHIPPED"   -> "已出貨";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default          -> status;
        };
    }
}
