package com.snakekeeper.repository;

import com.snakekeeper.entity.Snake;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 蛇隻資料 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SnakeJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    // 將 ResultSet 對應到 Snake entity，包含 JOIN 帶入的 species、父母代代號、studio、最新獸醫備註、餵食規則
    private final RowMapper<Snake> snakeRowMapper = (rs, rowNum) -> {
        Snake snake = new Snake();
        snake.setId(rs.getLong("id"));
        snake.setCode(rs.getString("code"));
        snake.setSpeciesId(rs.getInt("species_id"));
        snake.setSpeciesCode(rs.getString("species_code"));
        snake.setSpeciesName(rs.getString("species_name"));
        snake.setMorphZh(rs.getString("morph_zh"));
        snake.setMorphEn(rs.getString("morph_en"));
        snake.setGender(rs.getString("gender"));

        if (rs.getDate("birth_date") != null) {
            snake.setBirthDate(rs.getDate("birth_date").toLocalDate());
        }
        snake.setBirthYear(rs.getString("birth_year"));
        snake.setGrowthStage(rs.getString("growth_stage"));
        snake.setSource(rs.getString("source"));

        if (rs.getDate("arrival_date") != null) {
            snake.setArrivalDate(rs.getDate("arrival_date").toLocalDate());
        }
        if (rs.getDate("departure_date") != null) {
            snake.setDepartureDate(rs.getDate("departure_date").toLocalDate());
        }

        snake.setStatus(rs.getString("status"));
        snake.setAcquisitionCost(rs.getBigDecimal("acquisition_cost"));
        snake.setSalePrice(rs.getBigDecimal("sale_price"));
        snake.setIntendedUse(rs.getString("intended_use"));

        long fatherId = rs.getLong("father_id");
        if (!rs.wasNull()) snake.setFatherId(fatherId);
        snake.setFatherCode(rs.getString("father_code"));

        long motherId = rs.getLong("mother_id");
        if (!rs.wasNull()) snake.setMotherId(motherId);
        snake.setMotherCode(rs.getString("mother_code"));

        snake.setNotes(rs.getString("notes"));
        snake.setStudioId(rs.getInt("studio_id"));
        snake.setStudioName(rs.getString("studio_name"));

        if (rs.getDate("last_fed_date") != null) {
            snake.setLastFedDate(rs.getDate("last_fed_date").toLocalDate());
        }
        if (rs.getDate("next_feed_date") != null) {
            snake.setNextFeedDate(rs.getDate("next_feed_date").toLocalDate());
        }
        if (rs.getDate("last_supply_date") != null) {
            snake.setLastSupplyDate(rs.getDate("last_supply_date").toLocalDate());
        }
        snake.setVetNotes(rs.getString("vet_notes"));
        snake.setFeedIntervalDays(rs.getObject("feed_interval_days") != null ? rs.getInt("feed_interval_days") : null);
        snake.setCustomFeedIntervalDays(rs.getObject("custom_feed_interval_days") != null ? rs.getInt("custom_feed_interval_days") : null);
        snake.setDefaultFeedIntervalDays(rs.getObject("default_feed_interval_days") != null ? rs.getInt("default_feed_interval_days") : null);
        snake.setLastFedFeederNames(rs.getString("last_fed_feeder_names"));
        snake.setLastFedFeederSummary(rs.getString("last_fed_feeder_summary"));
        snake.setLastFedFeederProductId(rs.getObject("last_fed_feeder_product_id") != null ? rs.getInt("last_fed_feeder_product_id") : null);
        if (rs.getTimestamp("created_at") != null) {
            snake.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            snake.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        if (rs.getTimestamp("deleted_at") != null) {
            snake.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        }
        return snake;
    };

    private static final String BASE_JOINS =
        "FROM snakes s " +
        "LEFT JOIN species sp ON s.species_id = sp.id " +
        "LEFT JOIN snakes f ON s.father_id = f.id " +
        "LEFT JOIN snakes m ON s.mother_id = m.id " +
        "LEFT JOIN studios st ON s.studio_id = st.id " +
        "LEFT JOIN (" +
        "  SELECT snake_id, vet_notes, " +
        "  ROW_NUMBER() OVER (PARTITION BY snake_id ORDER BY record_date DESC, created_at DESC) AS rn " +
        "  FROM health_records WHERE deleted_at IS NULL" +
        ") hr ON hr.snake_id = s.id AND hr.rn = 1 " +
        "LEFT JOIN feeding_rules fr_rule ON fr_rule.species_id = s.species_id " +
        "  AND fr_rule.stage = s.growth_stage " +
        "  AND (fr_rule.gender = s.gender OR fr_rule.gender = 'BOTH') ";

    // 完整查詢（含上次餵食飼料）：用於單筆查詢及財務查詢，資料量小，全表掃描無礙
    private static final String BASE_SELECT =
        "SELECT s.*, sp.code AS species_code, sp.name_zh AS species_name, " +
        "f.code AS father_code, m.code AS mother_code, st.name AS studio_name, " +
        "hr.vet_notes, " +
        "COALESCE(s.custom_feed_interval_days, fr_rule.feeding_interval_days) AS feed_interval_days, " +
        "fr_rule.feeding_interval_days AS default_feed_interval_days, " +
        "last_feed.last_fed_feeder_names, last_feed.last_fed_feeder_summary, last_feed.last_fed_feeder_product_id " +
        BASE_JOINS +
        "LEFT JOIN (" +
        "  SELECT fr.snake_id, " +
        "    GROUP_CONCAT(fp.name ORDER BY fri.id SEPARATOR '、') AS last_fed_feeder_names, " +
        "    GROUP_CONCAT(CONCAT(fp.name, '×', fri.quantity) ORDER BY fri.id SEPARATOR '、') AS last_fed_feeder_summary, " +
        "    CASE WHEN COUNT(*) = 1 THEN MAX(fri.feeder_product_id) ELSE NULL END AS last_fed_feeder_product_id " +
        "  FROM feeding_records fr " +
        "  JOIN feeding_record_items fri ON fri.feeding_record_id = fr.id " +
        "  JOIN feeder_products fp ON fp.id = fri.feeder_product_id " +
        // 最新一餐：餵食日期最晚的 ATE 記錄（同一天有多筆時取最後輸入的那筆）
        "  JOIN (SELECT f1.snake_id, MAX(f1.id) AS max_id FROM feeding_records f1 " +
        "        JOIN (SELECT snake_id, MAX(fed_date) AS max_date FROM feeding_records " +
        "              WHERE result = 'ATE' AND deleted_at IS NULL GROUP BY snake_id) d " +
        "          ON d.snake_id = f1.snake_id AND d.max_date = f1.fed_date " +
        "        WHERE f1.result = 'ATE' AND f1.deleted_at IS NULL GROUP BY f1.snake_id) latest " +
        "    ON latest.snake_id = fr.snake_id AND latest.max_id = fr.id " +
        "  GROUP BY fr.snake_id " +
        ") last_feed ON last_feed.snake_id = s.id ";

    // 分頁查詢用（不帶 last_feed 子查詢）：上次餵食飼料由 service 層另行查詢後合併，避免全表掃描
    private static final String BASE_SELECT_WITHOUT_LAST_FEED =
        "SELECT s.*, sp.code AS species_code, sp.name_zh AS species_name, " +
        "f.code AS father_code, m.code AS mother_code, st.name AS studio_name, " +
        "hr.vet_notes, " +
        "COALESCE(s.custom_feed_interval_days, fr_rule.feeding_interval_days) AS feed_interval_days, " +
        "fr_rule.feeding_interval_days AS default_feed_interval_days, " +
        "NULL AS last_fed_feeder_names, NULL AS last_fed_feeder_summary, NULL AS last_fed_feeder_product_id " +
        BASE_JOINS;

    /**
     * 依年月查詢有入手成本的蛇隻（for 財務計算）
     */
    public List<Snake> findArrivalsByYearMonth(String yearMonth) {
        String sql = BASE_SELECT +
                     "WHERE s.deleted_at IS NULL AND s.acquisition_cost IS NOT NULL " +
                     "AND DATE_FORMAT(s.arrival_date, '%Y-%m') = ?";
        return jdbcTemplate.query(sql, snakeRowMapper, yearMonth);
    }

    /**
     * 依年份查詢有入手成本的蛇隻（for 財務計算）
     */
    public List<Snake> findArrivalsByYear(String year) {
        String sql = BASE_SELECT +
                     "WHERE s.deleted_at IS NULL AND s.acquisition_cost IS NOT NULL " +
                     "AND YEAR(s.arrival_date) = ?";
        return jdbcTemplate.query(sql, snakeRowMapper, Integer.parseInt(year));
    }

    public List<Snake> findPage(int offset, int size) {
        String sql = BASE_SELECT_WITHOUT_LAST_FEED + "WHERE s.deleted_at IS NULL ORDER BY s.created_at DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, snakeRowMapper, size, offset);
    }

    public List<Snake> findPage(int offset, int size, List<String> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return findPage(offset, size);
        }
        String placeholders = statuses.stream().map(s -> "?").collect(Collectors.joining(","));
        String sql = BASE_SELECT_WITHOUT_LAST_FEED +
                     "WHERE s.deleted_at IS NULL AND s.status IN (" + placeholders + ") " +
                     "ORDER BY s.created_at DESC LIMIT ? OFFSET ?";
        List<Object> params = new ArrayList<>(statuses);
        params.add(size);
        params.add(offset);
        return jdbcTemplate.query(sql, snakeRowMapper, params.toArray());
    }

    public Map<Long, Snake> findLastFeedBySnakeIds(List<Long> snakeIds) {
        if (snakeIds.isEmpty()) return Map.of();
        String placeholders = snakeIds.stream().map(id -> "?").collect(Collectors.joining(","));
        String sql =
            "SELECT fr.snake_id, " +
            "  GROUP_CONCAT(fp.name ORDER BY fri.id SEPARATOR '、') AS last_fed_feeder_names, " +
            "  GROUP_CONCAT(CONCAT(fp.name, '×', fri.quantity) ORDER BY fri.id SEPARATOR '、') AS last_fed_feeder_summary, " +
            "  CASE WHEN COUNT(*) = 1 THEN MAX(fri.feeder_product_id) ELSE NULL END AS last_fed_feeder_product_id " +
            "FROM feeding_records fr " +
            "JOIN feeding_record_items fri ON fri.feeding_record_id = fr.id " +
            "JOIN feeder_products fp ON fp.id = fri.feeder_product_id " +
            // 最新一餐：餵食日期最晚的 ATE 記錄（同一天有多筆時取最後輸入的那筆）
            "JOIN (SELECT f1.snake_id, MAX(f1.id) AS max_id FROM feeding_records f1 " +
            "      JOIN (SELECT snake_id, MAX(fed_date) AS max_date FROM feeding_records " +
            "            WHERE result = 'ATE' AND deleted_at IS NULL AND snake_id IN (" + placeholders + ") " +
            "            GROUP BY snake_id) d " +
            "        ON d.snake_id = f1.snake_id AND d.max_date = f1.fed_date " +
            "      WHERE f1.result = 'ATE' AND f1.deleted_at IS NULL GROUP BY f1.snake_id) latest " +
            "  ON latest.snake_id = fr.snake_id AND latest.max_id = fr.id " +
            "GROUP BY fr.snake_id";

        Map<Long, Snake> result = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            long snakeId = rs.getLong("snake_id");
            Snake s = new Snake();
            s.setId(snakeId);
            s.setLastFedFeederNames(rs.getString("last_fed_feeder_names"));
            s.setLastFedFeederSummary(rs.getString("last_fed_feeder_summary"));
            s.setLastFedFeederProductId(rs.getObject("last_fed_feeder_product_id") != null ? rs.getInt("last_fed_feeder_product_id") : null);
            result.put(snakeId, s);
        }, snakeIds.toArray());
        return result;
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM snakes WHERE deleted_at IS NULL";
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }

    public long count(List<String> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return count();
        }
        String placeholders = statuses.stream().map(s -> "?").collect(Collectors.joining(","));
        String sql = "SELECT COUNT(*) FROM snakes WHERE deleted_at IS NULL AND status IN (" + placeholders + ")";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, statuses.toArray());
        return count != null ? count : 0L;
    }

    /**
     * 查詢所有蛇隻代號（包含已刪除的），用於生成新代號時避免重複
     */
    public List<String> findAllCodes() {
        String sql = "SELECT code FROM snakes ORDER BY code";
        return jdbcTemplate.queryForList(sql, String.class);
    }

    public Optional<Snake> findById(Long id) {
        String sql = BASE_SELECT + "WHERE s.id = ? AND s.deleted_at IS NULL";
        List<Snake> results = jdbcTemplate.query(sql, snakeRowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<Snake> findByCode(String code) {
        String sql = BASE_SELECT + "WHERE s.code = ? AND s.deleted_at IS NULL";
        List<Snake> results = jdbcTemplate.query(sql, snakeRowMapper, code);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public boolean existsByCode(String code) {
        String sql = "SELECT COUNT(*) FROM snakes WHERE code = ? AND deleted_at IS NULL";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, code);
        return count != null && count > 0;
    }

    public Snake save(Snake snake) {
        if (snake.getId() == null) {
            String sql = "INSERT INTO snakes (code, species_id, morph_zh, morph_en, gender, birth_date, birth_year, " +
                         "growth_stage, source, arrival_date, departure_date, status, acquisition_cost, sale_price, " +
                         "intended_use, father_id, mother_id, notes, studio_id, last_fed_date, next_feed_date, last_supply_date, " +
                         "custom_feed_interval_days) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, snake.getCode());
                ps.setObject(2, snake.getSpeciesId());
                ps.setString(3, snake.getMorphZh());
                ps.setString(4, snake.getMorphEn());
                ps.setString(5, snake.getGender());
                ps.setObject(6, snake.getBirthDate());
                ps.setString(7, snake.getBirthYear());
                ps.setString(8, snake.getGrowthStage());
                ps.setString(9, snake.getSource());
                ps.setObject(10, snake.getArrivalDate());
                ps.setObject(11, snake.getDepartureDate());
                ps.setString(12, snake.getStatus());
                ps.setBigDecimal(13, snake.getAcquisitionCost());
                ps.setBigDecimal(14, snake.getSalePrice());
                ps.setString(15, snake.getIntendedUse());
                ps.setObject(16, snake.getFatherId());
                ps.setObject(17, snake.getMotherId());
                ps.setString(18, snake.getNotes());
                ps.setObject(19, snake.getStudioId());
                ps.setObject(20, snake.getLastFedDate());
                ps.setObject(21, snake.getNextFeedDate());
                ps.setObject(22, snake.getLastSupplyDate());
                ps.setObject(23, snake.getCustomFeedIntervalDays());
                return ps;
            }, keyHolder);

            snake.setId(keyHolder.getKey().longValue());
            log.info("新增成功，ID: {}", snake.getId());

        } else {
            String sql = "UPDATE snakes SET code = ?, species_id = ?, morph_zh = ?, morph_en = ?, gender = ?, " +
                         "birth_date = ?, birth_year = ?, growth_stage = ?, source = ?, arrival_date = ?, " +
                         "departure_date = ?, status = ?, acquisition_cost = ?, sale_price = ?, intended_use = ?, " +
                         "father_id = ?, mother_id = ?, notes = ?, studio_id = ?, last_fed_date = ?, next_feed_date = ?, " +
                         "last_supply_date = ?, custom_feed_interval_days = ?, updated_at = NOW() " +
                         "WHERE id = ?";

            jdbcTemplate.update(sql,
                snake.getCode(), snake.getSpeciesId(), snake.getMorphZh(), snake.getMorphEn(),
                snake.getGender(), snake.getBirthDate(), snake.getBirthYear(), snake.getGrowthStage(),
                snake.getSource(), snake.getArrivalDate(), snake.getDepartureDate(), snake.getStatus(),
                snake.getAcquisitionCost(), snake.getSalePrice(), snake.getIntendedUse(), snake.getFatherId(), snake.getMotherId(),
                snake.getNotes(), snake.getStudioId(), snake.getLastFedDate(), snake.getNextFeedDate(),
                snake.getLastSupplyDate(), snake.getCustomFeedIntervalDays(), snake.getId()
            );
            log.info("更新成功，ID: {}", snake.getId());
        }
        return snake;
    }

    /**
     * 只更新下次餵食日期
     */
    public void updateNextFeedDate(Long id, java.time.LocalDate nextFeedDate) {
        String sql = "UPDATE snakes SET next_feed_date = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, nextFeedDate, id);
    }

    /**
     * 只更新自訂餵食週期（null 表示沿用品種預設）
     */
    public void updateCustomFeedInterval(Long id, Integer days) {
        String sql = "UPDATE snakes SET custom_feed_interval_days = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, days, id);
    }

    public void updateStatus(Long id, String status) {
        String sql = "UPDATE snakes SET status = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, status, id);
        log.info("更新蛇隻狀態，ID: {}，狀態: {}", id, status);
    }

    public void updateSalePrice(Long id, java.math.BigDecimal salePrice) {
        String sql = "UPDATE snakes SET sale_price = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, salePrice, id);
        log.info("更新蛇隻售價，ID: {}，售價: {}", id, salePrice);
    }

    public void deleteById(Long id) {
        String sql = "UPDATE snakes SET deleted_at = NOW(), updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("軟刪除成功，ID: {}", id);
    }
}
