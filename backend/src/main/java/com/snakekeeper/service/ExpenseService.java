package com.snakekeeper.service;

import com.snakekeeper.dto.ExpenseDTO;
import com.snakekeeper.entity.Expense;
import com.snakekeeper.repository.ExpenseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<ExpenseDTO> getAllExpenses() {
        log.info("查詢所有支出記錄");
        return expenseRepository.findAll().stream().map(this::toDTO).toList();
    }

    public ExpenseDTO getExpenseById(Long id) {
        log.info("查詢支出記錄 ID={}", id);
        return toDTO(expenseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("支出記錄不存在")));
    }

    public ExpenseDTO getExpenseByHealthRecordId(Long healthRecordId) {
        log.info("查詢健康記錄關聯的支出記錄 healthRecordId={}", healthRecordId);
        return toDTO(expenseRepository.findByHealthRecordId(healthRecordId)
            .orElseThrow(() -> new RuntimeException("找不到關聯的支出記錄")));
    }

    @Transactional
    public ExpenseDTO createExpense(ExpenseDTO dto) {
        log.info("新增支出記錄: {}", dto.getDescription());
        return toDTO(expenseRepository.create(toEntity(dto)));
    }

    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto) {
        log.info("更新支出記錄 ID={}", id);
        expenseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("支出記錄不存在"));
        return toDTO(expenseRepository.update(id, toEntity(dto)));
    }

    @Transactional
    public void deleteExpense(Long id) {
        log.info("刪除支出記錄 ID={}", id);
        expenseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("支出記錄不存在"));
        expenseRepository.delete(id);
    }

    private ExpenseDTO toDTO(Expense e) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(e.getId());
        dto.setExpenseDate(e.getExpenseDate());
        dto.setCategory(e.getCategory());
        dto.setAmount(e.getAmount());
        dto.setDescription(e.getDescription());
        dto.setHealthRecordId(e.getHealthRecordId());
        dto.setNotes(e.getNotes());
        return dto;
    }

    private Expense toEntity(ExpenseDTO dto) {
        Expense e = new Expense();
        e.setExpenseDate(dto.getExpenseDate());
        e.setCategory(dto.getCategory());
        e.setAmount(dto.getAmount());
        e.setDescription(dto.getDescription());
        e.setHealthRecordId(dto.getHealthRecordId());
        e.setNotes(dto.getNotes());
        return e;
    }
}
