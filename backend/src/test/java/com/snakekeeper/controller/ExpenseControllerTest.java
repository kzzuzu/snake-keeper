package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.ExpenseDTO;
import com.snakekeeper.service.ExpenseService;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    private ExpenseDTO buildValidExpenseDTO() {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setExpenseDate(LocalDate.of(2026, 3, 1));
        dto.setCategory("FEED");
        dto.setAmount(new BigDecimal("320"));
        dto.setDescription("冷凍小白鼠 x20");
        return dto;
    }

    @Test
    @WithMockUser
    void getAllExpenses_shouldReturnList() throws Exception {
        ExpenseDTO e = new ExpenseDTO();
        e.setId(1L);
        e.setCategory("FEED");
        e.setDescription("冷凍小白鼠 x20");
        when(expenseService.getAllExpenses()).thenReturn(List.of(e));

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].description").value("冷凍小白鼠 x20"));
    }

    @Test
    @WithMockUser
    void getExpenseById_shouldReturnExpense() throws Exception {
        ExpenseDTO e = new ExpenseDTO();
        e.setId(1L);
        e.setCategory("FEED");
        when(expenseService.getExpenseById(1L)).thenReturn(e);

        mockMvc.perform(get("/api/expenses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.category").value("FEED"));
    }

    @Test
    @WithMockUser
    void getExpenseById_whenNotFound_shouldReturnError() throws Exception {
        when(expenseService.getExpenseById(999L))
                .thenThrow(new RuntimeException("支出記錄不存在"));

        mockMvc.perform(get("/api/expenses/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("支出記錄不存在"));
    }

    @Test
    @WithMockUser
    void getExpenseByHealthRecordId_shouldReturnExpense() throws Exception {
        ExpenseDTO e = new ExpenseDTO();
        e.setId(1L);
        e.setHealthRecordId(5L);
        e.setCategory("MEDICAL");
        when(expenseService.getExpenseByHealthRecordId(5L)).thenReturn(e);

        mockMvc.perform(get("/api/expenses/health-record/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.category").value("MEDICAL"));
    }

    @Test
    @WithMockUser
    void createExpense_shouldReturnCreated() throws Exception {
        ExpenseDTO input = buildValidExpenseDTO();

        ExpenseDTO created = new ExpenseDTO();
        created.setId(1L);
        created.setDescription("冷凍小白鼠 x20");
        when(expenseService.createExpense(any(ExpenseDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.description").value("冷凍小白鼠 x20"));
    }

    @Test
    @WithMockUser
    void createExpense_whenDescriptionMissing_shouldReturnBadRequest() throws Exception {
        ExpenseDTO input = buildValidExpenseDTO();
        input.setDescription(null);

        mockMvc.perform(post("/api/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createExpense_whenAmountNotInteger_shouldReturnBadRequest() throws Exception {
        ExpenseDTO input = buildValidExpenseDTO();
        input.setAmount(new BigDecimal("320.50"));

        mockMvc.perform(post("/api/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateExpense_shouldReturnUpdated() throws Exception {
        ExpenseDTO input = buildValidExpenseDTO();
        input.setDescription("冷凍大白鼠 x10");

        ExpenseDTO updated = new ExpenseDTO();
        updated.setId(1L);
        updated.setDescription("冷凍大白鼠 x10");
        when(expenseService.updateExpense(eq(1L), any(ExpenseDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/expenses/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.description").value("冷凍大白鼠 x10"));
    }

    @Test
    @WithMockUser
    void deleteExpense_shouldReturnSuccess() throws Exception {
        doNothing().when(expenseService).deleteExpense(1L);

        mockMvc.perform(delete("/api/expenses/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
