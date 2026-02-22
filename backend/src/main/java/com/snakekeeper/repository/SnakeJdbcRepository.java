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
import java.util.List;
import java.util.Optional;

/**
 * 蛇隻資料 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SnakeJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Snake> snakeRowMapper = (rs, rowNum) -> {
        Snake snake = new Snake();
        snake.setId(rs.getLong("id"));
        snake.setCode(rs.getString("code"));
        snake.setSpeciesId(rs.getInt("species_id"));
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

    private static final String BASE_SELECT =
        "SELECT s.*, sp.name_zh AS species_name, " +
        "f.code AS father_code, m.code AS mother_code, st.name AS studio_name, " +
        "(SELECT vet_notes FROM health_records WHERE snake_id = s.id AND deleted_at IS NULL ORDER BY record_date DESC, created_at DESC LIMIT 1) AS vet_notes " +
        "FROM snakes s " +
        "LEFT JOIN species sp ON s.species_id = sp.id " +
        "LEFT JOIN snakes f ON s.father_id = f.id " +
        "LEFT JOIN snakes m ON s.mother_id = m.id " +
        "LEFT JOIN studios st ON s.studio_id = st.id ";

    public List<Snake> findAll() {
        String sql = BASE_SELECT + "WHERE s.deleted_at IS NULL ORDER BY s.created_at DESC";
        return jdbcTemplate.query(sql, snakeRowMapper);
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
                         "intended_use, father_id, mother_id, notes, studio_id, last_supply_date) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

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
                ps.setObject(20, snake.getLastSupplyDate());
                return ps;
            }, keyHolder);

            snake.setId(keyHolder.getKey().longValue());
            log.info("新增成功，ID: {}", snake.getId());

        } else {
            String sql = "UPDATE snakes SET code = ?, species_id = ?, morph_zh = ?, morph_en = ?, gender = ?, " +
                         "birth_date = ?, birth_year = ?, growth_stage = ?, source = ?, arrival_date = ?, " +
                         "departure_date = ?, status = ?, acquisition_cost = ?, sale_price = ?, intended_use = ?, " +
                         "father_id = ?, mother_id = ?, notes = ?, studio_id = ?, last_supply_date = ?, updated_at = NOW() " +
                         "WHERE id = ?";

            jdbcTemplate.update(sql,
                snake.getCode(), snake.getSpeciesId(), snake.getMorphZh(), snake.getMorphEn(),
                snake.getGender(), snake.getBirthDate(), snake.getBirthYear(), snake.getGrowthStage(),
                snake.getSource(), snake.getArrivalDate(), snake.getDepartureDate(), snake.getStatus(),
                snake.getAcquisitionCost(), snake.getSalePrice(), snake.getIntendedUse(), snake.getFatherId(), snake.getMotherId(),
                snake.getNotes(), snake.getStudioId(), snake.getLastSupplyDate(), snake.getId()
            );
            log.info("更新成功，ID: {}", snake.getId());
        }
        return snake;
    }

    public void deleteById(Long id) {
        String sql = "UPDATE snakes SET deleted_at = NOW(), updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("軟刪除成功，ID: {}", id);
    }
}
