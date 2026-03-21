package com.snakekeeper.service;

import com.snakekeeper.dto.MonthlyFinanceDTO;
import com.snakekeeper.dto.SnakeProfitLossDTO;
import com.snakekeeper.dto.YearlyFinanceDTO;
import com.snakekeeper.entity.Expense;
import com.snakekeeper.entity.FeedingRecord;
import com.snakekeeper.entity.Order;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinanceServiceTest {

    @Mock private OrderJdbcRepository orderRepository;
    @Mock private ExpenseRepository expenseRepository;
    @Mock private SnakeJdbcRepository snakeRepository;
    @Mock private CustomerJdbcRepository customerRepository;
    @Mock private FeedingRecordJdbcRepository feedingRecordRepository;
    @Mock private OrderItemJdbcRepository orderItemRepository;

    @InjectMocks
    private FinanceService financeService;

    // ── 輔助建構方法 ────────────────────────────────────────────────

    private Order buildOrder(Long id, BigDecimal amount, LocalDate date, String status) {
        Order o = new Order();
        o.setId(id);
        o.setTotalAmount(amount);
        o.setOrderDate(date);
        o.setOrderStatus(status);
        o.setCustomerId(1L);
        return o;
    }

    private Expense buildExpense(String category, BigDecimal amount, LocalDate date) {
        Expense e = new Expense();
        e.setCategory(category);
        e.setAmount(amount);
        e.setExpenseDate(date);
        e.setDescription("測試支出");
        return e;
    }

    private Snake buildSnake(Long id, BigDecimal acquisitionCost, BigDecimal salePrice, LocalDate arrivalDate) {
        Snake s = new Snake();
        s.setId(id);
        s.setCode("S-001");
        s.setAcquisitionCost(acquisitionCost);
        s.setSalePrice(salePrice);
        s.setArrivalDate(arrivalDate);
        return s;
    }

    private FeedingRecord buildFeedingRecord(String result, Double cost) {
        FeedingRecord fr = new FeedingRecord();
        fr.setResult(result);
        fr.setCost(cost);
        fr.setFedDate(LocalDate.of(2026, 3, 10));
        fr.setFoodType("冷凍小白鼠");
        fr.setQuantity(1);
        return fr;
    }

    // ── getMonthlyFinance ───────────────────────────────────────────

    @Test
    void getMonthlyFinance_withOrdersAndExpenses_shouldCalculateCorrectly() {
        String month = "2026-03";
        Order order = buildOrder(1L, new BigDecimal("5000"), LocalDate.of(2026, 3, 15), "COMPLETED");
        Expense expense = buildExpense("FEED", new BigDecimal("320"), LocalDate.of(2026, 3, 5));

        when(orderRepository.findByYearMonth(month)).thenReturn(List.of(order));
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of(expense));
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of());
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        assertThat(result.getMonth()).isEqualTo(month);
        assertThat(result.getTotalRevenue()).isEqualByComparingTo("5000");
        assertThat(result.getTotalExpense()).isEqualByComparingTo("320");
        assertThat(result.getNetProfit()).isEqualByComparingTo("4680");
        assertThat(result.getOrders()).hasSize(1);
        assertThat(result.getExpenseByCategory()).hasSize(1);
        assertThat(result.getExpenseByCategory().get(0).getCategoryKey()).isEqualTo("FEED");
    }

    @Test
    void getMonthlyFinance_emptyData_shouldReturnZeros() {
        String month = "2026-01";
        when(orderRepository.findByYearMonth(month)).thenReturn(List.of());
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of());
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of());

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        assertThat(result.getTotalRevenue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getTotalExpense()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getNetProfit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getProfitMargin()).isEqualTo(0.0);
        assertThat(result.getOrders()).isEmpty();
        assertThat(result.getExpenseByCategory()).isEmpty();
    }

    @Test
    void getMonthlyFinance_snakePurchaseCategoryMapped_shouldMergeIntoSnakeAcquisition() {
        String month = "2026-03";
        Expense snakePurchase = buildExpense("SNAKE_PURCHASE", new BigDecimal("8000"), LocalDate.of(2026, 3, 1));

        when(orderRepository.findByYearMonth(month)).thenReturn(List.of());
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of(snakePurchase));
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of());

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        assertThat(result.getExpenseByCategory())
            .extracting(MonthlyFinanceDTO.ExpenseCategoryItem::getCategoryKey)
            .containsExactly("SNAKE_ACQUISITION");
        assertThat(result.getExpenseByCategory().get(0).getAmount()).isEqualByComparingTo("8000");
    }

    @Test
    void getMonthlyFinance_withSnakeArrivalCost_shouldAddToSnakeAcquisitionCategory() {
        String month = "2026-03";
        Snake arrived = buildSnake(1L, new BigDecimal("12000"), null, LocalDate.of(2026, 3, 1));

        when(orderRepository.findByYearMonth(month)).thenReturn(List.of());
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of());
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of(arrived));

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        assertThat(result.getTotalExpense()).isEqualByComparingTo("12000");
        assertThat(result.getExpenseByCategory())
            .extracting(MonthlyFinanceDTO.ExpenseCategoryItem::getCategoryKey)
            .containsExactly("SNAKE_ACQUISITION");
    }

    @Test
    void getMonthlyFinance_orderStatusLabel_shouldBeTranslated() {
        String month = "2026-03";
        Order order = buildOrder(1L, new BigDecimal("3000"), LocalDate.of(2026, 3, 10), "COMPLETED");

        when(orderRepository.findByYearMonth(month)).thenReturn(List.of(order));
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of());
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of());
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        assertThat(result.getOrders().get(0).getOrderStatusLabel()).isEqualTo("已完成");
    }

    // ── getYearlyFinance ────────────────────────────────────────────

    @Test
    void getYearlyFinance_shouldAlwaysReturn12MonthRows() {
        String year = "2026";
        when(orderRepository.findByYear(year)).thenReturn(List.of());
        when(expenseRepository.findByYear(year)).thenReturn(List.of());
        when(snakeRepository.findArrivalsByYear(year)).thenReturn(List.of());

        YearlyFinanceDTO result = financeService.getYearlyFinance(year);

        assertThat(result.getYear()).isEqualTo(year);
        assertThat(result.getMonthlyTrend()).hasSize(12);
    }

    @Test
    void getYearlyFinance_emptyData_shouldHaveZeroTotals() {
        String year = "2026";
        when(orderRepository.findByYear(year)).thenReturn(List.of());
        when(expenseRepository.findByYear(year)).thenReturn(List.of());
        when(snakeRepository.findArrivalsByYear(year)).thenReturn(List.of());

        YearlyFinanceDTO result = financeService.getYearlyFinance(year);

        assertThat(result.getTotalRevenue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getTotalExpense()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getNetProfit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getProfitMargin()).isEqualTo(0.0);
    }

    @Test
    void getYearlyFinance_withData_shouldAccumulateMonthlyRevenue() {
        String year = "2026";
        Order marchOrder = buildOrder(1L, new BigDecimal("10000"), LocalDate.of(2026, 3, 15), "COMPLETED");
        Order juneOrder = buildOrder(2L, new BigDecimal("8000"), LocalDate.of(2026, 6, 20), "COMPLETED");

        when(orderRepository.findByYear(year)).thenReturn(List.of(marchOrder, juneOrder));
        when(expenseRepository.findByYear(year)).thenReturn(List.of());
        when(snakeRepository.findArrivalsByYear(year)).thenReturn(List.of());

        YearlyFinanceDTO result = financeService.getYearlyFinance(year);

        assertThat(result.getTotalRevenue()).isEqualByComparingTo("18000");
        // 3 月（index 2）應有 10000 收入
        YearlyFinanceDTO.MonthTrendRow march = result.getMonthlyTrend().get(2);
        assertThat(march.getRevenue()).isEqualByComparingTo("10000");
        assertThat(march.getMonth()).isEqualTo("3 月");
    }

    @Test
    void getYearlyFinance_snakeAcquisitionMergedWithExpense() {
        String year = "2026";
        Expense snakePurchaseExpense = buildExpense("SNAKE_ACQUISITION", new BigDecimal("5000"), LocalDate.of(2026, 2, 10));
        Snake arrived = buildSnake(1L, new BigDecimal("3000"), null, LocalDate.of(2026, 2, 15));

        when(orderRepository.findByYear(year)).thenReturn(List.of());
        when(expenseRepository.findByYear(year)).thenReturn(List.of(snakePurchaseExpense));
        when(snakeRepository.findArrivalsByYear(year)).thenReturn(List.of(arrived));

        YearlyFinanceDTO result = financeService.getYearlyFinance(year);

        // 2 月（index 1）蛇隻採購 5000 + 入手成本 3000 = 8000
        YearlyFinanceDTO.MonthTrendRow feb = result.getMonthlyTrend().get(1);
        assertThat(feb.getSnakeAcquisition()).isEqualByComparingTo("8000");
    }

    // ── getSnakeProfitLoss ──────────────────────────────────────────

    @Test
    void getSnakeProfitLoss_whenSnakeNotFound_shouldThrow() {
        when(snakeRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> financeService.getSnakeProfitLoss("UNKNOWN"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("UNKNOWN");
    }

    @Test
    void getSnakeProfitLoss_withSaleFound_shouldCalculateGrossProfit() {
        Snake snake = buildSnake(1L, new BigDecimal("5000"), new BigDecimal("9000"), LocalDate.of(2025, 1, 1));

        OrderItemJdbcRepository.SaleResult sale = new OrderItemJdbcRepository.SaleResult();
        sale.actualPrice = new BigDecimal("9500");
        sale.orderId = 10L;
        sale.customerName = "測試客戶";

        when(snakeRepository.findByCode("S-001")).thenReturn(Optional.of(snake));
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of());
        when(expenseRepository.findMedicalBySnakeId(1L)).thenReturn(List.of());
        when(orderItemRepository.findSaleBySnakeId(1L)).thenReturn(Optional.of(sale));

        SnakeProfitLossDTO result = financeService.getSnakeProfitLoss("S-001");

        assertThat(result.getAcquisitionCost()).isEqualByComparingTo("5000");
        assertThat(result.getSalePrice()).isEqualByComparingTo("9500");
        assertThat(result.getGrossProfit()).isEqualByComparingTo("4500");
        assertThat(result.getOrderId()).isEqualTo(10L);
        assertThat(result.getCustomerName()).isEqualTo("測試客戶");
    }

    @Test
    void getSnakeProfitLoss_withNoSale_shouldFallBackToSnakeSalePrice() {
        Snake snake = buildSnake(1L, new BigDecimal("5000"), new BigDecimal("8000"), LocalDate.of(2025, 1, 1));

        when(snakeRepository.findByCode("S-001")).thenReturn(Optional.of(snake));
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of());
        when(expenseRepository.findMedicalBySnakeId(1L)).thenReturn(List.of());
        when(orderItemRepository.findSaleBySnakeId(1L)).thenReturn(Optional.empty());

        SnakeProfitLossDTO result = financeService.getSnakeProfitLoss("S-001");

        assertThat(result.getSalePrice()).isEqualByComparingTo("8000");
        assertThat(result.getOrderId()).isNull();
        assertThat(result.getCustomerName()).isNull();
    }

    @Test
    void getSnakeProfitLoss_onlyAcceptedFeedingsCountAsCost() {
        Snake snake = buildSnake(1L, new BigDecimal("3000"), null, LocalDate.of(2025, 6, 1));

        FeedingRecord accepted = buildFeedingRecord("接受", 50.0);
        FeedingRecord rejected = buildFeedingRecord("拒食", 50.0);

        when(snakeRepository.findByCode("S-001")).thenReturn(Optional.of(snake));
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of(accepted, rejected));
        when(expenseRepository.findMedicalBySnakeId(1L)).thenReturn(List.of());
        when(orderItemRepository.findSaleBySnakeId(1L)).thenReturn(Optional.empty());

        SnakeProfitLossDTO result = financeService.getSnakeProfitLoss("S-001");

        // 只有「接受」的記錄算入飼料成本
        assertThat(result.getFeedCost()).isEqualByComparingTo("50.0");
        assertThat(result.getFeedingRecords()).hasSize(1);
    }

    @Test
    void getSnakeProfitLoss_withMedicalExpenses_shouldSumMedicalCost() {
        Snake snake = buildSnake(1L, new BigDecimal("4000"), null, LocalDate.of(2025, 3, 1));

        Expense med1 = buildExpense("MEDICAL", new BigDecimal("800"), LocalDate.of(2025, 6, 1));
        Expense med2 = buildExpense("MEDICAL", new BigDecimal("500"), LocalDate.of(2025, 8, 1));

        when(snakeRepository.findByCode("S-001")).thenReturn(Optional.of(snake));
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of());
        when(expenseRepository.findMedicalBySnakeId(1L)).thenReturn(List.of(med1, med2));
        when(orderItemRepository.findSaleBySnakeId(1L)).thenReturn(Optional.empty());

        SnakeProfitLossDTO result = financeService.getSnakeProfitLoss("S-001");

        assertThat(result.getMedicalCost()).isEqualByComparingTo("1300");
        assertThat(result.getMedicalRecords()).hasSize(2);
    }

    // ── calcProfitMargin（透過 getMonthlyFinance 間接測試）──────────

    @Test
    void getMonthlyFinance_zeroRevenueWithExpense_shouldReturnNegative100ProfitMargin() {
        String month = "2026-03";
        Expense expense = buildExpense("FEED", new BigDecimal("500"), LocalDate.of(2026, 3, 1));

        when(orderRepository.findByYearMonth(month)).thenReturn(List.of());
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of(expense));
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of());

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        assertThat(result.getProfitMargin()).isEqualTo(-100.0);
    }

    @Test
    void getMonthlyFinance_positiveRevenue_shouldCalculateProfitMargin() {
        String month = "2026-03";
        Order order = buildOrder(1L, new BigDecimal("10000"), LocalDate.of(2026, 3, 1), "COMPLETED");
        Expense expense = buildExpense("FEED", new BigDecimal("2000"), LocalDate.of(2026, 3, 1));

        when(orderRepository.findByYearMonth(month)).thenReturn(List.of(order));
        when(expenseRepository.findByYearMonth(month)).thenReturn(List.of(expense));
        when(snakeRepository.findArrivalsByYearMonth(month)).thenReturn(List.of());
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        MonthlyFinanceDTO result = financeService.getMonthlyFinance(month);

        // (10000 - 2000) / 10000 * 100 = 80.0%
        assertThat(result.getProfitMargin()).isEqualTo(80.0);
    }
}
