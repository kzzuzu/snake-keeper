package com.snakekeeper.repository;

import com.snakekeeper.entity.SheddingRecord;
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
public class SheddingRecordJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SheddingRecord> rowMapper = (rs, rowNum) -> {
        SheddingRecord r = new SheddingRecord();
        r.setId(rs.getLong("id"));
        r.setSnakeId(rs.getLong("snake_id"));
        if (rs.getDate("shed_date") != null) r.setShedDate(rs.getDate("shed_date").toLocalDate());
        if (rs.getDate("blue_phase_start_date") != null) r.setBluePhaseStartDate(rs.getDate("blue_phase_start_date").toLocalDate());
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) r.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        if (rs.getTimestamp("deleted_at") != null) r.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        return r;
    };

    public List<SheddingRecord> findBySnakeId(Long snakeId) {
        String sql = "SELECT * FROM shedding_records WHERE snake_id = ? AND deleted_at IS NULL ORDER BY shed_date DESC, created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, snakeId);
    }

    public Optional<SheddingRecord> findById(Long id) {
        String sql = "SELECT * FROM shedding_records WHERE id = ? AND deleted_at IS NULL";
        List<SheddingRecord> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Long save(SheddingRecord record) {
        String sql = "INSERT INTO shedding_records (snake_id, shed_date, blue_phase_start_date, status, notes) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, record.getSnakeId());
            ps.setDate(2, java.sql.Date.valueOf(record.getShedDate()));
            ps.setDate(3, record.getBluePhaseStartDate() != null ? java.sql.Date.valueOf(record.getBluePhaseStartDate()) : null);
            ps.setString(4, record.getStatus());
            ps.setString(5, record.getNotes());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public int update(SheddingRecord record) {
        String sql = "UPDATE shedding_records SET shed_date = ?, blue_phase_start_date = ?, status = ?, notes = ? WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql,
                java.sql.Date.valueOf(record.getShedDate()),
                record.getBluePhaseStartDate() != null ? java.sql.Date.valueOf(record.getBluePhaseStartDate()) : null,
                record.getStatus(),
                record.getNotes(),
                record.getId());
    }

    public int softDelete(Long id) {
        String sql = "UPDATE shedding_records SET deleted_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql, id);
    }

}
