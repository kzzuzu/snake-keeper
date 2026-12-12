package com.snakekeeper.controller;

import com.snakekeeper.dto.MonthlyFinanceDTO;
import com.snakekeeper.dto.SnakeProfitLossDTO;
import com.snakekeeper.dto.YearlyFinanceDTO;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.service.FinanceService;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FinanceController.class)
class FinanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FinanceService financeService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    // ── GET /api/finance/monthly ────────────────────────────────────

    @Test
    @WithMockUser
    void getMonthly_shouldReturnMonthlyFinanceDTO() throws Exception {
        MonthlyFinanceDTO dto = new MonthlyFinanceDTO();
        dto.setMonth("2026-03");
        dto.setTotalRevenue(new BigDecimal("5000"));
        dto.setTotalExpense(new BigDecimal("320"));
        dto.setNetProfit(new BigDecimal("4680"));
        dto.setProfitMargin(93.6);
        dto.setOrders(List.of());
        dto.setExpenseByCategory(List.of());

        when(financeService.getMonthlyFinance("2026-03")).thenReturn(dto);

        mockMvc.perform(get("/api/finance/monthly").param("month", "2026-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.month").value("2026-03"))
                .andExpect(jsonPath("$.data.totalRevenue").value(5000))
                .andExpect(jsonPath("$.data.netProfit").value(4680));
    }

    @Test
    @WithMockUser
    void getMonthly_withExpenseCategories_shouldSerializeCorrectly() throws Exception {
        MonthlyFinanceDTO.ExpenseCategoryItem cat = new MonthlyFinanceDTO.ExpenseCategoryItem();
        cat.setCategoryKey("FEED");
        cat.setCategoryLabel("飼料費");
        cat.setCount(3);
        cat.setAmount(new BigDecimal("960"));

        MonthlyFinanceDTO dto = new MonthlyFinanceDTO();
        dto.setMonth("2026-03");
        dto.setTotalRevenue(BigDecimal.ZERO);
        dto.setTotalExpense(new BigDecimal("960"));
        dto.setNetProfit(new BigDecimal("-960"));
        dto.setProfitMargin(-100.0);
        dto.setOrders(List.of());
        dto.setExpenseByCategory(List.of(cat));

        when(financeService.getMonthlyFinance("2026-03")).thenReturn(dto);

        mockMvc.perform(get("/api/finance/monthly").param("month", "2026-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.expenseByCategory[0].categoryKey").value("FEED"))
                .andExpect(jsonPath("$.data.expenseByCategory[0].categoryLabel").value("飼料費"))
                .andExpect(jsonPath("$.data.expenseByCategory[0].count").value(3));
    }

    // ── GET /api/finance/yearly ─────────────────────────────────────

    @Test
    @WithMockUser
    void getYearly_shouldReturnYearlyFinanceDTO() throws Exception {
        YearlyFinanceDTO dto = new YearlyFinanceDTO();
        dto.setYear("2026");
        dto.setTotalRevenue(new BigDecimal("120000"));
        dto.setTotalExpense(new BigDecimal("30000"));
        dto.setNetProfit(new BigDecimal("90000"));
        dto.setProfitMargin(75.0);
        dto.setMonthlyTrend(List.of());

        when(financeService.getYearlyFinance("2026")).thenReturn(dto);

        mockMvc.perform(get("/api/finance/yearly").param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.year").value("2026"))
                .andExpect(jsonPath("$.data.totalRevenue").value(120000))
                .andExpect(jsonPath("$.data.profitMargin").value(75.0));
    }

    @Test
    @WithMockUser
    void getYearly_withMonthlyTrend_shouldIncludeAllRows() throws Exception {
        YearlyFinanceDTO.MonthTrendRow row = new YearlyFinanceDTO.MonthTrendRow();
        row.setMonth("3 月");
        row.setRevenue(new BigDecimal("10000"));
        row.setProfit(new BigDecimal("8000"));
        row.setFeed(new BigDecimal("2000"));
        row.setEquipment(BigDecimal.ZERO);
        row.setMedical(BigDecimal.ZERO);
        row.setWater(BigDecimal.ZERO);
        row.setElectricity(BigDecimal.ZERO);
        row.setConsumable(BigDecimal.ZERO);
        row.setSnakeAcquisition(BigDecimal.ZERO);
        row.setOther(BigDecimal.ZERO);

        YearlyFinanceDTO dto = new YearlyFinanceDTO();
        dto.setYear("2026");
        dto.setTotalRevenue(new BigDecimal("10000"));
        dto.setTotalExpense(new BigDecimal("2000"));
        dto.setNetProfit(new BigDecimal("8000"));
        dto.setProfitMargin(80.0);
        dto.setMonthlyTrend(List.of(row));

        when(financeService.getYearlyFinance("2026")).thenReturn(dto);

        mockMvc.perform(get("/api/finance/yearly").param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.monthlyTrend[0].month").value("3 月"))
                .andExpect(jsonPath("$.data.monthlyTrend[0].revenue").value(10000));
    }

    // ── GET /api/finance/snake/{code} ───────────────────────────────

    @Test
    @WithMockUser
    void getSnakeProfitLoss_shouldReturnDTO() throws Exception {
        SnakeProfitLossDTO dto = new SnakeProfitLossDTO();
        dto.setAcquisitionCost(new BigDecimal("5000"));
        dto.setFeedCost(new BigDecimal("300"));
        dto.setMedicalCost(BigDecimal.ZERO);
        dto.setSalePrice(new BigDecimal("8000"));
        dto.setGrossProfit(new BigDecimal("2700"));
        dto.setOrderId(10L);
        dto.setCustomerName("測試客戶");
        dto.setFeedingRecords(List.of());
        dto.setMedicalRecords(List.of());

        when(financeService.getSnakeProfitLoss("BP001")).thenReturn(dto);

        mockMvc.perform(get("/api/finance/snake/BP001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.acquisitionCost").value(5000))
                .andExpect(jsonPath("$.data.grossProfit").value(2700))
                .andExpect(jsonPath("$.data.customerName").value("測試客戶"))
                .andExpect(jsonPath("$.data.orderId").value(10));
    }

    @Test
    @WithMockUser
    void getSnakeProfitLoss_whenSnakeNotFound_shouldReturnError() throws Exception {
        when(financeService.getSnakeProfitLoss("UNKNOWN"))
                .thenThrow(new ResourceNotFoundException("找不到蛇隻，代號: UNKNOWN"));

        mockMvc.perform(get("/api/finance/snake/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("找不到蛇隻，代號: UNKNOWN"));
    }
}
