package com.snakekeeper.repository;

import com.snakekeeper.dto.CreateFeedingRecordRequest;
import com.snakekeeper.entity.FeedingRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/**
 * 餵食記錄 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class FeedingRecordJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    // 將 ResultSet 對應到 FeedingRecord entity，包含 JOIN 帶入的蛇隻資訊、飼料品項與成本
    private final RowMapper<FeedingRecord> feedingRecordRowMapper = (rs, rowNum) -> {
        FeedingRecord record = new FeedingRecord();
        record.setId(rs.getLong("id"));
        record.setFeedingRecordItemId(rs.getObject("item_id") != null ? rs.getLong("item_id") : null);
        record.setFeederProductId(rs.getObject("feeder_product_id") != null ? rs.getInt("feeder_product_id") : null);
        record.setSnakeId(rs.getLong("snake_id"));
        record.setSnakeCode(rs.getString("snake_code"));
        record.setGender(rs.getString("gender"));
        record.setSpecies(rs.getString("species"));
        record.setMorph(rs.getString("morph"));
        record.setGrowthStage(rs.getString("growth_stage"));

        if (rs.getDate("fed_date") != null) {
            record.setFedDate(rs.getDate("fed_date").toLocalDate());
        }
        
        record.setFoodType(rs.getString("food_type"));
        record.setQuantity(rs.getObject("quantity") != null ? rs.getInt("quantity") : null);
        record.setCost(rs.getObject("cost") != null ? rs.getDouble("cost") : null);
        record.setResult(rs.getString("result"));
        record.setNotes(rs.getString("notes"));
        
        if (rs.getTimestamp("created_at") != null) {
            record.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            record.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        if (rs.getTimestamp("deleted_at") != null) {
            record.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        }
        
        return record;
    };

    // 基礎查詢：JOIN snakes、species、feeding_record_items（明細）、feeder_products（飼料名稱與單價），成本由 quantity * unit_price 計算
    private static final String BASE_SELECT =
            "SELECT fr.id, fr.snake_id, fr.fed_date, fr.result, fr.notes, " +
            "fr.created_at, fr.updated_at, fr.deleted_at, " +
            "fri.id AS item_id, " +
            "fri.feeder_product_id, " +
            "s.code AS snake_code, " +
            "s.gender, " +
            "s.growth_stage, " +
            "CONCAT(sp.name_en, IF(sp.name_zh IS NOT NULL, CONCAT(' (', sp.name_zh, ')'), '')) AS species, " +
            "CASE " +
            "  WHEN NULLIF(s.morph_en, '') IS NULL AND NULLIF(s.morph_zh, '') IS NULL THEN NULL " +
            "  WHEN NULLIF(s.morph_en, '') IS NULL THEN s.morph_zh " +
            "  WHEN NULLIF(s.morph_zh, '') IS NULL THEN s.morph_en " +
            "  ELSE CONCAT(s.morph_en, ' (', s.morph_zh, ')') " +
            "END AS morph, " +
            "fp.name AS food_type, " +
            "fri.quantity AS quantity, " +
            "(fri.quantity * fri.unit_price) AS cost " +
            "FROM feeding_records fr " +
            "LEFT JOIN snakes s ON fr.snake_id = s.id " +
            "LEFT JOIN species sp ON s.species_id = sp.id " +
            "LEFT JOIN feeding_record_items fri ON fr.id = fri.feeding_record_id " +
            "LEFT JOIN feeder_products fp ON fri.feeder_product_id = fp.id ";

    /**
     * 根據蛇隻編號查詢餵食記錄（最近N筆）
     * 同一餐若有多種飼料，每種飼料各顯示一行
     */
    public List<FeedingRecord> findRecentBySnakeId(Long snakeId, int limit) {
        String sql = BASE_SELECT +
                     "WHERE fr.snake_id = ? AND fr.deleted_at IS NULL " +
                     "ORDER BY fr.fed_date DESC, fr.created_at DESC, fri.id ASC " +
                     "LIMIT ?";
        return jdbcTemplate.query(sql, feedingRecordRowMapper, snakeId, limit);
    }

    /**
     * 根據蛇隻編號查詢所有餵食記錄
     * 同一餐若有多種飼料，每種飼料各顯示一行
     */
    public List<FeedingRecord> findAllBySnakeId(Long snakeId) {
        String sql = BASE_SELECT +
                     "WHERE fr.snake_id = ? AND fr.deleted_at IS NULL " +
                     "ORDER BY fr.fed_date DESC, fr.created_at DESC, fri.id ASC";
        return jdbcTemplate.query(sql, feedingRecordRowMapper, snakeId);
    }

    /**
     * 查詢所有餵食記錄（所有蛇隻）
     * 每一筆 feeding_record_item 都會顯示為一行
     */
    public List<FeedingRecord> findAll() {
        String sql = BASE_SELECT +
                     "WHERE fr.deleted_at IS NULL " +
                     "ORDER BY fr.fed_date DESC, fr.created_at DESC, fri.id ASC";
        return jdbcTemplate.query(sql, feedingRecordRowMapper);
    }

    public List<FeedingRecord> findPage(int offset, int size) {
        String sql = BASE_SELECT +
                     "WHERE fr.deleted_at IS NULL " +
                     "ORDER BY fr.fed_date DESC, fr.created_at DESC, fri.id ASC " +
                     "LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, feedingRecordRowMapper, size, offset);
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM feeding_records WHERE deleted_at IS NULL";
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }

    /**
     * 新增餵食記錄主檔，回傳產生的 ID
     */
    public Long saveFeedingRecord(Long snakeId, LocalDate fedDate, String result, String notes) {
        String sql = "INSERT INTO feeding_records (snake_id, fed_date, result, notes) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, snakeId);
            ps.setObject(2, fedDate);
            ps.setString(3, result);
            ps.setString(4, notes);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    /**
     * 新增餵食記錄明細
     */
    public void saveFeedingRecordItem(Long feedingRecordId, Integer feederProductId, Integer quantity, BigDecimal unitPrice) {
        String sql = "INSERT INTO feeding_record_items (feeding_record_id, feeder_product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, feedingRecordId, feederProductId, quantity, unitPrice);
    }

    /**
     * 更新蛇隻的餵食日期欄位
     */
    public void updateSnakeFeedDates(Long snakeId, LocalDate lastFedDate, LocalDate nextFeedDate) {
        StringBuilder sql = new StringBuilder("UPDATE snakes SET updated_at = NOW()");
        if (lastFedDate != null) sql.append(", last_fed_date = ?");
        if (nextFeedDate != null) sql.append(", next_feed_date = ?");
        sql.append(" WHERE id = ?");

        if (lastFedDate != null && nextFeedDate != null) {
            jdbcTemplate.update(sql.toString(), lastFedDate, nextFeedDate, snakeId);
        } else if (lastFedDate != null) {
            jdbcTemplate.update(sql.toString(), lastFedDate, snakeId);
        } else if (nextFeedDate != null) {
            jdbcTemplate.update(sql.toString(), nextFeedDate, snakeId);
        }
    }

    /**
     * 更新餵食記錄
     */
    public void updateFeedingRecord(Long id, LocalDate fedDate, String result, String notes) {
        String sql = "UPDATE feeding_records SET fed_date = ?, result = ?, notes = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, fedDate, result, notes, id);
    }

    /**
     * 更新餵食記錄明細項目
     */
    public void updateFeedingRecordItem(Long itemId, Integer feederProductId, Integer quantity, BigDecimal unitPrice) {
        String sql = "UPDATE feeding_record_items SET feeder_product_id = ?, quantity = ?, unit_price = ? WHERE id = ?";
        jdbcTemplate.update(sql, feederProductId, quantity, unitPrice, itemId);
    }

    /**
     * 刪除特定的餵食記錄明細項目
     */
    public void deleteFeedingRecordItem(Long itemId) {
        String sql = "DELETE FROM feeding_record_items WHERE id = ?";
        jdbcTemplate.update(sql, itemId);
    }

    /**
     * 刪除某筆餵食記錄的所有明細項目
     */
    public void deleteFeedingRecordItemsByRecordId(Long feedingRecordId) {
        String sql = "DELETE FROM feeding_record_items WHERE feeding_record_id = ?";
        jdbcTemplate.update(sql, feedingRecordId);
    }

    /**
     * 軟刪除餵食記錄
     */
    public void softDeleteById(Long id) {
        String sql = "UPDATE feeding_records SET deleted_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

}
