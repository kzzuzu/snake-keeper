package com.snakekeeper.repository;

import com.snakekeeper.entity.FeedingRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 餵食記錄 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class FeedingRecordJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<FeedingRecord> feedingRecordRowMapper = (rs, rowNum) -> {
        FeedingRecord record = new FeedingRecord();
        record.setId(rs.getLong("id"));
        record.setSnakeId(rs.getLong("snake_id"));
        record.setSnakeCode(rs.getString("snake_code"));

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

    private static final String BASE_SELECT =
            "SELECT fr.id, fr.snake_id, fr.fed_date, fr.result, fr.notes, " +
            "fr.created_at, fr.updated_at, fr.deleted_at, " +
            "s.code AS snake_code, " +
            "fp.name AS food_type, " +
            "fri.quantity AS quantity, " +
            "(fri.quantity * fri.unit_price) AS cost " +
            "FROM feeding_records fr " +
            "LEFT JOIN snakes s ON fr.snake_id = s.id " +
            "LEFT JOIN feeding_record_items fri ON fr.id = fri.feeding_record_id " +
            "LEFT JOIN feeder_products fp ON fri.feeder_product_id = fp.id ";

    /**
     * 根據蛇隻編號查詢餵食記錄（最近N筆）
     * 同一餐若有多種飼料，每種飼料各顯示一筆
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
     * 同一餐若有多種飼料，每種飼料各顯示一筆
     */
    public List<FeedingRecord> findAllBySnakeId(Long snakeId) {
        String sql = BASE_SELECT +
                     "WHERE fr.snake_id = ? AND fr.deleted_at IS NULL " +
                     "ORDER BY fr.fed_date DESC, fr.created_at DESC, fri.id ASC";
        return jdbcTemplate.query(sql, feedingRecordRowMapper, snakeId);
    }

}
