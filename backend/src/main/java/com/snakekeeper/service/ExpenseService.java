package com.snakekeeper.service;

import com.snakekeeper.dto.ExpenseDTO;
import com.snakekeeper.entity.Expense;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    /**
     * 查詢所有支出記錄。
     *
     * @return 所有支出記錄列表
     */
    public List<ExpenseDTO> getAllExpenses() {
        log.info("查詢所有支出記錄");
        return expenseRepository.findAll().stream().map(this::toDTO).toList();
    }

    /**
     * 依 ID 查詢支出記錄。
     *
     * @param id 支出記錄 ID
     * @return 對應的支出記錄 DTO
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    public ExpenseDTO getExpenseById(Long id) {
        log.info("查詢支出記錄 ID={}", id);
        return toDTO(expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("支出記錄不存在")));
    }

    /**
     * 依健康記錄 ID 查詢關聯的支出記錄。
     *
     * @param healthRecordId 健康記錄 ID
     * @return 對應的支出記錄 DTO
     * @throws ResourceNotFoundException 找不到關聯的支出記錄時
     */
    public ExpenseDTO getExpenseByHealthRecordId(Long healthRecordId) {
        log.info("查詢健康記錄關聯的支出記錄 healthRecordId={}", healthRecordId);
        return toDTO(expenseRepository.findByHealthRecordId(healthRecordId)
            .orElseThrow(() -> new ResourceNotFoundException("找不到關聯的支出記錄")));
    }

    /**
     * 新增支出記錄。
     *
     * @param dto 支出記錄資料
     * @return 新增後的支出記錄 DTO
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public ExpenseDTO createExpense(ExpenseDTO dto) {
        log.info("新增支出記錄: {}", dto.getDescription());
        return toDTO(expenseRepository.create(toEntity(dto)));
    }

    /**
     * 更新支出記錄。
     *
     * @param id  支出記錄 ID
     * @param dto 更新後的支出記錄資料
     * @return 更新後的支出記錄 DTO
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto) {
        log.info("更新支出記錄 ID={}", id);
        expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("支出記錄不存在"));
        return toDTO(expenseRepository.update(id, toEntity(dto)));
    }

    /**
     * 刪除支出記錄。
     *
     * @param id 支出記錄 ID
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public void deleteExpense(Long id) {
        log.info("刪除支出記錄 ID={}", id);
        expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("支出記錄不存在"));
        expenseRepository.delete(id);
    }

    private ExpenseDTO toDTO(Expense e) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(e.getId());
        dto.setExpenseDate(e.getExpenseDate());
        dto.setCategory(e.getCategory());
        dto.setCategoryLabel(categoryLabel(e.getCategory()));
        dto.setAmount(e.getAmount());
        dto.setDescription(e.getDescription());
        dto.setHealthRecordId(e.getHealthRecordId());
        dto.setNotes(e.getNotes());
        return dto;
    }

    private String categoryLabel(String category) {
        if (category == null) return null;
        return switch (category) {
            case "FEED"           -> "飼料費";
            case "EQUIPMENT"      -> "設備費";
            case "MEDICAL"        -> "醫療費";
            case "WATER"          -> "水費";
            case "ELECTRICITY"    -> "電費";
            case "CONSUMABLE"     -> "耗材費";
            case "SNAKE_PURCHASE" -> "蛇隻採購";
            case "OTHER"          -> "其他";
            default               -> category;
        };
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
