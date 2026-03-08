package com.snakekeeper.repository;

import com.snakekeeper.entity.Expense;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ExpenseRepository {

    private final JdbcTemplate jdbcTemplate;

    public ExpenseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Expense> rowMapper = (rs, rowNum) -> {
        Expense e = new Expense();
        e.setId(rs.getLong("id"));
        e.setExpenseDate(rs.getDate("expense_date").toLocalDate());
        e.setCategory(rs.getString("category"));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setDescription(rs.getString("description"));
        e.setHealthRecordId(rs.getObject("health_record_id", Long.class));
        e.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) e.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        if (rs.getTimestamp("deleted_at") != null) e.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        return e;
    };

    public List<Expense> findAll() {
        String sql = "SELECT * FROM expenses WHERE deleted_at IS NULL ORDER BY expense_date DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Expense> findById(Long id) {
        String sql = "SELECT * FROM expenses WHERE id = ? AND deleted_at IS NULL";
        List<Expense> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<Expense> findByHealthRecordId(Long healthRecordId) {
        String sql = "SELECT * FROM expenses WHERE health_record_id = ? AND deleted_at IS NULL LIMIT 1";
        List<Expense> results = jdbcTemplate.query(sql, rowMapper, healthRecordId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Expense> findByYearMonth(String yearMonth) {
        String sql = "SELECT * FROM expenses WHERE deleted_at IS NULL " +
                     "AND DATE_FORMAT(expense_date, '%Y-%m') = ? ORDER BY expense_date ASC";
        return jdbcTemplate.query(sql, rowMapper, yearMonth);
    }

    public List<Expense> findByYear(String year) {
        String sql = "SELECT * FROM expenses WHERE deleted_at IS NULL " +
                     "AND YEAR(expense_date) = ? ORDER BY expense_date ASC";
        return jdbcTemplate.query(sql, rowMapper, Integer.parseInt(year));
    }

    public List<Expense> findMedicalBySnakeId(Long snakeId) {
        String sql = "SELECT e.* FROM expenses e " +
                     "JOIN health_records hr ON e.health_record_id = hr.id " +
                     "WHERE hr.snake_id = ? AND e.category = 'MEDICAL' AND e.deleted_at IS NULL " +
                     "ORDER BY e.expense_date ASC";
        return jdbcTemplate.query(sql, rowMapper, snakeId);
    }

    public Expense create(Expense expense) {
        String sql = "INSERT INTO expenses (expense_date, category, amount, description, health_record_id, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDate(1, java.sql.Date.valueOf(expense.getExpenseDate()));
            ps.setString(2, expense.getCategory());
            ps.setBigDecimal(3, expense.getAmount());
            ps.setString(4, expense.getDescription());
            if (expense.getHealthRecordId() != null) {
                ps.setLong(5, expense.getHealthRecordId());
            } else {
                ps.setNull(5, java.sql.Types.BIGINT);
            }
            ps.setString(6, expense.getNotes());
            return ps;
        }, keyHolder);

        Long id = keyHolder.getKey().longValue();
        return findById(id).orElseThrow();
    }

    public Expense update(Long id, Expense expense) {
        String sql = "UPDATE expenses SET expense_date = ?, category = ?, amount = ?, description = ?, " +
                     "health_record_id = ?, notes = ? WHERE id = ? AND deleted_at IS NULL";

        int rows = jdbcTemplate.update(sql,
            expense.getExpenseDate(),
            expense.getCategory(),
            expense.getAmount(),
            expense.getDescription(),
            expense.getHealthRecordId(),
            expense.getNotes(),
            id
        );

        if (rows == 0) {
            throw new RuntimeException("更新失敗：記錄不存在或已刪除");
        }

        return findById(id).orElseThrow();
    }

    public void delete(Long id) {
        String sql = "UPDATE expenses SET deleted_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        jdbcTemplate.update(sql, id);
    }
}
