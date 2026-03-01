package com.snakekeeper.repository;

import com.snakekeeper.entity.BreedingRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class BreedingRecordJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<BreedingRecord> rowMapper = (rs, rowNum) -> {
        BreedingRecord r = new BreedingRecord();
        r.setId(rs.getLong("id"));
        r.setMaleSnakeId(rs.getLong("male_snake_id"));
        r.setMaleSnakeCode(rs.getString("male_snake_code"));
        r.setFemaleSnakeId(rs.getLong("female_snake_id"));
        r.setFemaleSnakeCode(rs.getString("female_snake_code"));
        if (rs.getDate("breeding_start_date") != null) r.setBreedingStartDate(rs.getDate("breeding_start_date").toLocalDate());
        if (rs.getDate("breeding_end_date") != null) r.setBreedingEndDate(rs.getDate("breeding_end_date").toLocalDate());
        r.setBatchCode(rs.getString("batch_code"));
        if (rs.getDate("egg_laying_date") != null) r.setEggLayingDate(rs.getDate("egg_laying_date").toLocalDate());
        if (rs.getDate("hatching_date") != null) r.setHatchingDate(rs.getDate("hatching_date").toLocalDate());
        r.setEggCount(rs.getObject("egg_count") != null ? rs.getInt("egg_count") : null);
        r.setSurvivalCount(rs.getObject("survival_count") != null ? rs.getInt("survival_count") : null);
        r.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) r.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        if (rs.getTimestamp("deleted_at") != null) r.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        return r;
    };

    private static final String SELECT_WITH_CODES = """
            SELECT br.*,
                   ms.code AS male_snake_code,
                   fs.code AS female_snake_code
            FROM breeding_records br
            LEFT JOIN snakes ms ON br.male_snake_id = ms.id
            LEFT JOIN snakes fs ON br.female_snake_id = fs.id
            """;

    public List<BreedingRecord> findAll() {
        String sql = SELECT_WITH_CODES + "WHERE br.deleted_at IS NULL ORDER BY br.breeding_start_date DESC, br.created_at DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public List<BreedingRecord> findByFemaleSnakeId(Long femaleSnakeId) {
        String sql = SELECT_WITH_CODES + "WHERE br.female_snake_id = ? AND br.deleted_at IS NULL ORDER BY br.breeding_start_date DESC, br.created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, femaleSnakeId);
    }

    public Optional<BreedingRecord> findById(Long id) {
        String sql = SELECT_WITH_CODES + "WHERE br.id = ? AND br.deleted_at IS NULL";
        List<BreedingRecord> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Long save(BreedingRecord record) {
        String sql = """
                INSERT INTO breeding_records
                (male_snake_id, female_snake_id, breeding_start_date, breeding_end_date,
                 batch_code, egg_laying_date, hatching_date, egg_count,
                 survival_count, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, record.getMaleSnakeId());
            ps.setLong(2, record.getFemaleSnakeId());
            ps.setDate(3, record.getBreedingStartDate() != null ? Date.valueOf(record.getBreedingStartDate()) : null);
            ps.setDate(4, record.getBreedingEndDate() != null ? Date.valueOf(record.getBreedingEndDate()) : null);
            ps.setString(5, record.getBatchCode());
            ps.setDate(6, record.getEggLayingDate() != null ? Date.valueOf(record.getEggLayingDate()) : null);
            ps.setDate(7, record.getHatchingDate() != null ? Date.valueOf(record.getHatchingDate()) : null);
            ps.setObject(8, record.getEggCount());
            ps.setObject(9, record.getSurvivalCount());
            ps.setString(10, record.getNotes());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public int update(BreedingRecord record) {
        String sql = """
                UPDATE breeding_records SET
                male_snake_id = ?, female_snake_id = ?, breeding_start_date = ?, breeding_end_date = ?,
                batch_code = ?, egg_laying_date = ?, hatching_date = ?,
                egg_count = ?, survival_count = ?, notes = ?
                WHERE id = ? AND deleted_at IS NULL
                """;
        return jdbcTemplate.update(sql,
                record.getMaleSnakeId(),
                record.getFemaleSnakeId(),
                record.getBreedingStartDate() != null ? Date.valueOf(record.getBreedingStartDate()) : null,
                record.getBreedingEndDate() != null ? Date.valueOf(record.getBreedingEndDate()) : null,
                record.getBatchCode(),
                record.getEggLayingDate() != null ? Date.valueOf(record.getEggLayingDate()) : null,
                record.getHatchingDate() != null ? Date.valueOf(record.getHatchingDate()) : null,
                record.getEggCount(),
                record.getSurvivalCount(),
                record.getNotes(),
                record.getId());
    }

    public int softDelete(Long id) {
        String sql = "UPDATE breeding_records SET deleted_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql, id);
    }

}
