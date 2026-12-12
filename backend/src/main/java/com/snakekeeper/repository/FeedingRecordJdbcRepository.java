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
import java.util.ArrayList;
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
            "sp.name_zh AS species, " +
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
     * 分頁查詢所有餵食記錄，snakeCode 不為 null 時以蛇代號模糊搜尋
     */
    public List<FeedingRecord> findPage(int offset, int size, String snakeCode) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE fr.deleted_at IS NULL ");
        if (snakeCode != null) {
            sql.append("AND s.code LIKE ? ");
            params.add("%" + snakeCode + "%");
        }
        sql.append("ORDER BY fr.fed_date DESC, fr.created_at DESC, fri.id ASC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(offset);
        return jdbcTemplate.query(sql.toString(), feedingRecordRowMapper, params.toArray());
    }

    /**
     * 計算 findPage 會回傳的總列數（一種飼料一列，與列表顯示一致），
     * snakeCode 不為 null 時只計算符合的蛇隻
     */
    public long count(String snakeCode) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM feeding_records fr " +
                "LEFT JOIN snakes s ON fr.snake_id = s.id " +
                "LEFT JOIN feeding_record_items fri ON fr.id = fri.feeding_record_id " +
                "WHERE fr.deleted_at IS NULL ");
        if (snakeCode != null) {
            sql.append("AND s.code LIKE ?");
            params.add("%" + snakeCode + "%");
        }
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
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

    /** 餵食記錄的基本資訊（所屬蛇隻、日期、結果） */
    public record RecordInfo(Long snakeId, LocalDate fedDate, String result) {}

    /** 蛇隻的餵食週期資訊：自訂值、品種預設，以及生效值（自訂優先） */
    public record FeedIntervalInfo(Integer customDays, Integer defaultDays) {
        public Integer effectiveDays() {
            return customDays != null ? customDays : defaultDays;
        }
    }

    /**
     * 查詢餵食記錄的基本資訊（已刪除的記錄視為不存在，回傳 null）
     */
    public RecordInfo findRecordInfo(Long id) {
        String sql = "SELECT snake_id, fed_date, result FROM feeding_records WHERE id = ? AND deleted_at IS NULL";
        List<RecordInfo> list = jdbcTemplate.query(sql, (rs, i) -> new RecordInfo(
                rs.getLong("snake_id"), rs.getDate("fed_date").toLocalDate(), rs.getString("result")), id);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 查詢蛇隻「最後一筆」餵食記錄的 ID（不分結果，依餵食日期、再依輸入順序），沒有記錄回傳 null
     */
    public Long findLatestRecordId(Long snakeId) {
        String sql = "SELECT id FROM feeding_records WHERE snake_id = ? AND deleted_at IS NULL " +
                     "ORDER BY fed_date DESC, id DESC LIMIT 1";
        List<Long> ids = jdbcTemplate.queryForList(sql, Long.class, snakeId);
        return ids.isEmpty() ? null : ids.get(0);
    }

    /**
     * 查詢可當作下次餵食日期基準的最晚日期：接受、脫皮跳過、繁殖跳過（不含拒食），沒有則回傳 null
     */
    public LocalDate findLatestScheduleBaseDate(Long snakeId) {
        String sql = "SELECT MAX(fed_date) FROM feeding_records WHERE snake_id = ? AND deleted_at IS NULL " +
                     "AND result IN ('ATE', 'SKIPPED_SHEDDING', 'SKIPPED_BREEDING')";
        return jdbcTemplate.queryForObject(sql, LocalDate.class, snakeId);
    }

    /**
     * 查詢蛇隻最新一餐（ATE）的飼料明細，用於快速記錄照抄上一餐；沒有記錄回傳空清單
     */
    public List<CreateFeedingRecordRequest.FoodItem> findLatestAteItems(Long snakeId) {
        String sql = "SELECT feeder_product_id, quantity FROM feeding_record_items WHERE feeding_record_id = (" +
                     "  SELECT id FROM feeding_records WHERE snake_id = ? AND result = 'ATE' AND deleted_at IS NULL " +
                     "  ORDER BY fed_date DESC, id DESC LIMIT 1" +
                     ") ORDER BY id";
        return jdbcTemplate.query(sql, (rs, i) -> {
            CreateFeedingRecordRequest.FoodItem item = new CreateFeedingRecordRequest.FoodItem();
            item.setFeederProductId(rs.getInt("feeder_product_id"));
            item.setQuantity(rs.getInt("quantity"));
            return item;
        }, snakeId);
    }

    /**
     * 查詢蛇隻的餵食週期資訊；品種規則同時有性別專屬與 BOTH 時，以性別專屬優先。找不到蛇隻回傳 null
     */
    public FeedIntervalInfo findFeedIntervalInfo(Long snakeId) {
        String sql = "SELECT s.custom_feed_interval_days AS custom_days, " +
                     "  (SELECT r.feeding_interval_days FROM feeding_rules r " +
                     "   WHERE r.species_id = s.species_id AND r.stage = s.growth_stage " +
                     "     AND (r.gender = s.gender OR r.gender = 'BOTH') " +
                     "   ORDER BY (r.gender = 'BOTH') LIMIT 1) AS default_days " +
                     "FROM snakes s WHERE s.id = ?";
        List<FeedIntervalInfo> list = jdbcTemplate.query(sql, (rs, i) -> new FeedIntervalInfo(
                rs.getObject("custom_days") != null ? rs.getInt("custom_days") : null,
                rs.getObject("default_days") != null ? rs.getInt("default_days") : null), snakeId);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 更新蛇隻的自訂餵食週期（null 表示回到品種預設）
     */
    public void updateSnakeCustomFeedInterval(Long snakeId, Integer days) {
        String sql = "UPDATE snakes SET custom_feed_interval_days = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, days, snakeId);
    }

    /**
     * 查詢蛇隻目前的上次進食日期（snakes.last_fed_date）
     */
    public LocalDate findSnakeLastFedDate(Long snakeId) {
        String sql = "SELECT last_fed_date FROM snakes WHERE id = ?";
        List<LocalDate> dates = jdbcTemplate.queryForList(sql, LocalDate.class, snakeId);
        return dates.isEmpty() ? null : dates.get(0);
    }

    /**
     * 依餵食記錄重算蛇隻的上次進食日期：取未刪除 ATE 記錄中最晚的餵食日期。
     * 若該蛇隻沒有任何 ATE 記錄，保留原值（可能是在蛇隻編輯頁手動設定的）。
     */
    public void recalculateSnakeLastFedDate(Long snakeId) {
        String sql = "UPDATE snakes SET last_fed_date = COALESCE(" +
                     "  (SELECT MAX(fed_date) FROM feeding_records " +
                     "   WHERE snake_id = ? AND result = 'ATE' AND deleted_at IS NULL), " +
                     "  last_fed_date), updated_at = NOW() " +
                     "WHERE id = ?";
        jdbcTemplate.update(sql, snakeId, snakeId);
    }

    /**
     * 更新蛇隻的下次餵食日期
     */
    public void updateSnakeNextFeedDate(Long snakeId, LocalDate nextFeedDate) {
        String sql = "UPDATE snakes SET next_feed_date = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, nextFeedDate, snakeId);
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
    /**
     * 只更新屬於指定餵食記錄的明細，回傳實際更新筆數（0 代表明細不存在或不屬於該記錄）
     */
    public int updateFeedingRecordItem(Long feedingRecordId, Long itemId, Integer feederProductId, Integer quantity, BigDecimal unitPrice) {
        String sql = "UPDATE feeding_record_items SET feeder_product_id = ?, quantity = ?, unit_price = ? " +
                     "WHERE id = ? AND feeding_record_id = ?";
        return jdbcTemplate.update(sql, feederProductId, quantity, unitPrice, itemId, feedingRecordId);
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
