package com.snakekeeper.service;

import com.snakekeeper.dto.ExpenseDTO;
import com.snakekeeper.entity.Expense;
import com.snakekeeper.repository.ExpenseRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    private Expense buildExpense(Long id) {
        Expense e = new Expense();
        e.setId(id);
        e.setExpenseDate(LocalDate.of(2026, 3, 1));
        e.setCategory("FEED");
        e.setAmount(new BigDecimal("320.00"));
        e.setDescription("冷凍小白鼠 x20");
        e.setHealthRecordId(null);
        e.setNotes(null);
        return e;
    }

    // ── getAllExpenses ────────────────────────────────────────────

    @Test
    void getAllExpenses_shouldReturnList() {
        when(expenseRepository.findAll()).thenReturn(List.of(buildExpense(1L), buildExpense(2L)));

        List<ExpenseDTO> result = expenseService.getAllExpenses();

        assertThat(result).hasSize(2);
        verify(expenseRepository).findAll();
    }

    @Test
    void getAllExpenses_whenEmpty_shouldReturnEmptyList() {
        when(expenseRepository.findAll()).thenReturn(List.of());

        assertThat(expenseService.getAllExpenses()).isEmpty();
    }

    // ── getExpenseById ────────────────────────────────────────────

    @Test
    void getExpenseById_whenFound_shouldReturnDTO() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(buildExpense(1L)));

        ExpenseDTO result = expenseService.getExpenseById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCategory()).isEqualTo("FEED");
    }

    @Test
    void getExpenseById_whenNotFound_shouldThrow() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.getExpenseById(99L))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("支出記錄不存在");
    }

    // ── getExpenseByHealthRecordId ────────────────────────────────

    @Test
    void getExpenseByHealthRecordId_whenFound_shouldReturnDTO() {
        Expense expense = buildExpense(1L);
        expense.setHealthRecordId(5L);
        expense.setCategory("MEDICAL");
        when(expenseRepository.findByHealthRecordId(5L)).thenReturn(Optional.of(expense));

        ExpenseDTO result = expenseService.getExpenseByHealthRecordId(5L);

        assertThat(result.getHealthRecordId()).isEqualTo(5L);
        assertThat(result.getCategory()).isEqualTo("MEDICAL");
    }

    @Test
    void getExpenseByHealthRecordId_whenNotFound_shouldThrow() {
        when(expenseRepository.findByHealthRecordId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.getExpenseByHealthRecordId(99L))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("找不到關聯的支出記錄");
    }

    // ── createExpense ─────────────────────────────────────────────

    @Test
    void createExpense_shouldReturnCreatedDTO() {
        Expense saved = buildExpense(10L);
        when(expenseRepository.create(any(Expense.class))).thenReturn(saved);

        ExpenseDTO input = new ExpenseDTO();
        input.setExpenseDate(LocalDate.of(2026, 3, 1));
        input.setCategory("FEED");
        input.setAmount(new BigDecimal("320.00"));
        input.setDescription("冷凍小白鼠 x20");

        ExpenseDTO result = expenseService.createExpense(input);

        assertThat(result.getId()).isEqualTo(10L);
        verify(expenseRepository).create(any(Expense.class));
    }

    // ── updateExpense ─────────────────────────────────────────────

    @Test
    void updateExpense_whenFound_shouldReturnUpdatedDTO() {
        Expense updated = buildExpense(1L);
        updated.setDescription("冷凍大白鼠 x10");
        updated.setAmount(new BigDecimal("480.00"));

        when(expenseRepository.findById(1L)).thenReturn(Optional.of(buildExpense(1L)));
        when(expenseRepository.update(eq(1L), any(Expense.class))).thenReturn(updated);

        ExpenseDTO input = new ExpenseDTO();
        input.setExpenseDate(LocalDate.of(2026, 3, 1));
        input.setCategory("FEED");
        input.setAmount(new BigDecimal("480.00"));
        input.setDescription("冷凍大白鼠 x10");

        ExpenseDTO result = expenseService.updateExpense(1L, input);

        assertThat(result.getDescription()).isEqualTo("冷凍大白鼠 x10");
        assertThat(result.getAmount()).isEqualByComparingTo("480.00");
    }

    @Test
    void updateExpense_whenNotFound_shouldThrow() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.updateExpense(99L, new ExpenseDTO()))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("支出記錄不存在");

        verify(expenseRepository, never()).update(anyLong(), any());
    }

    // ── deleteExpense ─────────────────────────────────────────────

    @Test
    void deleteExpense_whenFound_shouldDelete() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(buildExpense(1L)));

        expenseService.deleteExpense(1L);

        verify(expenseRepository).delete(1L);
    }

    @Test
    void deleteExpense_whenNotFound_shouldThrow() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.deleteExpense(99L))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("支出記錄不存在");

        verify(expenseRepository, never()).delete(anyLong());
    }
}
