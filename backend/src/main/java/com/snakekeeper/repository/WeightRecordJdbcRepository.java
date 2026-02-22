package com.snakekeeper.repository;

import com.snakekeeper.entity.WeightRecord;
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

@Slf4j
@Repository
@RequiredArgsConstructor
public class WeightRecordJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<WeightRecord> rowMapper = (rs, rowNum) -> {
        WeightRecord r = new WeightRecord();
        r.setId(rs.getLong("id"));
        r.setSnakeId(rs.getLong("snake_id"));
        if (rs.getDate("weighed_date") != null) r.setWeighedDate(rs.getDate("weighed_date").toLocalDate());
        r.setWeightG(rs.getBigDecimal("weight_g"));
        r.setWeighTiming(rs.getString("weigh_timing"));
        r.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) r.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        if (rs.getTimestamp("deleted_at") != null) r.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        return r;
    };

    public List<WeightRecord> findBySnakeId(Long snakeId) {
        String sql = "SELECT * FROM weight_records WHERE snake_id = ? AND deleted_at IS NULL ORDER BY weighed_date DESC, created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, snakeId);
    }

    public Optional<WeightRecord> findById(Long id) {
        String sql = "SELECT * FROM weight_records WHERE id = ? AND deleted_at IS NULL";
        List<WeightRecord> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Long save(WeightRecord record) {
        String sql = "INSERT INTO weight_records (snake_id, weighed_date, weight_g, weigh_timing, notes) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, record.getSnakeId());
            ps.setDate(2, java.sql.Date.valueOf(record.getWeighedDate()));
            ps.setBigDecimal(3, record.getWeightG());
            ps.setString(4, record.getWeighTiming() != null ? record.getWeighTiming() : "UNSPECIFIED");
            ps.setString(5, record.getNotes());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public int update(WeightRecord record) {
        String sql = "UPDATE weight_records SET weighed_date = ?, weight_g = ?, weigh_timing = ?, notes = ? WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql,
                java.sql.Date.valueOf(record.getWeighedDate()),
                record.getWeightG(),
                record.getWeighTiming() != null ? record.getWeighTiming() : "UNSPECIFIED",
                record.getNotes(),
                record.getId());
    }

    public int softDelete(Long id) {
        String sql = "UPDATE weight_records SET deleted_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql, id);
    }

}
