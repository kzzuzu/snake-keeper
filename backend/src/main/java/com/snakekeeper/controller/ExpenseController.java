package com.snakekeeper.controller;

import com.snakekeeper.dto.ExpenseDTO;
import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.service.ExpenseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public ApiResponse<List<ExpenseDTO>> getAllExpenses() {
        log.info("API: 查詢所有支出記錄");
        List<ExpenseDTO> expenses = expenseService.getAllExpenses();
        return ApiResponse.success(expenses);
    }

    @GetMapping("/{id}")
    public ApiResponse<ExpenseDTO> getExpenseById(@PathVariable Long id) {
        log.info("API: 查詢支出記錄 ID={}", id);
        ExpenseDTO expense = expenseService.getExpenseById(id);
        return ApiResponse.success(expense);
    }

    @GetMapping("/health-record/{healthRecordId}")
    public ApiResponse<ExpenseDTO> getExpenseByHealthRecordId(@PathVariable Long healthRecordId) {
        log.info("API: 查詢健康記錄關聯的支出記錄 healthRecordId={}", healthRecordId);
        try {
            ExpenseDTO expense = expenseService.getExpenseByHealthRecordId(healthRecordId);
            return ApiResponse.success(expense);
        } catch (RuntimeException e) {
            return ApiResponse.error(404, e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<ExpenseDTO> createExpense(@RequestBody ExpenseDTO dto) {
        log.info("API: 新增支出記錄");
        ExpenseDTO created = expenseService.createExpense(dto);
        return ApiResponse.success(created);
    }

    @PutMapping("/{id}")
    public ApiResponse<ExpenseDTO> updateExpense(@PathVariable Long id, @RequestBody ExpenseDTO dto) {
        log.info("API: 更新支出記錄 ID={}", id);
        ExpenseDTO updated = expenseService.updateExpense(id, dto);
        return ApiResponse.success(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteExpense(@PathVariable Long id) {
        log.info("API: 刪除支出記錄 ID={}", id);
        expenseService.deleteExpense(id);
        return ApiResponse.success(null);
    }
}

