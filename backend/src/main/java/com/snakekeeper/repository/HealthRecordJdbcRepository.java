package com.snakekeeper.repository;

import com.snakekeeper.entity.HealthRecord;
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
public class HealthRecordJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<HealthRecord> rowMapper = (rs, rowNum) -> {
        HealthRecord r = new HealthRecord();
        r.setId(rs.getLong("id"));
        r.setSnakeId(rs.getLong("snake_id"));
        if (rs.getDate("record_date") != null) r.setRecordDate(rs.getDate("record_date").toLocalDate());
        r.setType(rs.getString("type"));
        r.setDescription(rs.getString("description"));
        r.setTreatment(rs.getString("treatment"));
        r.setHasVetVisit(rs.getBoolean("has_vet_visit"));
        r.setVetNotes(rs.getString("vet_notes"));
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) r.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        if (rs.getTimestamp("deleted_at") != null) r.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        return r;
    };

    public List<HealthRecord> findBySnakeId(Long snakeId) {
        String sql = "SELECT * FROM health_records WHERE snake_id = ? AND deleted_at IS NULL ORDER BY record_date DESC, created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, snakeId);
    }

    public Optional<HealthRecord> findById(Long id) {
        String sql = "SELECT * FROM health_records WHERE id = ? AND deleted_at IS NULL";
        List<HealthRecord> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Long save(HealthRecord record) {
        String sql = "INSERT INTO health_records (snake_id, record_date, type, description, treatment, has_vet_visit, vet_notes, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, record.getSnakeId());
            ps.setDate(2, java.sql.Date.valueOf(record.getRecordDate()));
            ps.setString(3, record.getType());
            ps.setString(4, record.getDescription());
            ps.setString(5, record.getTreatment());
            ps.setBoolean(6, record.getHasVetVisit() != null ? record.getHasVetVisit() : false);
            ps.setString(7, record.getVetNotes());
            ps.setString(8, record.getStatus() != null ? record.getStatus() : "ONGOING");
            ps.setString(9, record.getNotes());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public int update(HealthRecord record) {
        String sql = "UPDATE health_records SET record_date = ?, type = ?, description = ?, treatment = ?, has_vet_visit = ?, vet_notes = ?, status = ?, notes = ? WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql,
                java.sql.Date.valueOf(record.getRecordDate()),
                record.getType(),
                record.getDescription(),
                record.getTreatment(),
                record.getHasVetVisit() != null ? record.getHasVetVisit() : false,
                record.getVetNotes(),
                record.getStatus() != null ? record.getStatus() : "ONGOING",
                record.getNotes(),
                record.getId());
    }

    public int softDelete(Long id) {
        String sql = "UPDATE health_records SET deleted_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        return jdbcTemplate.update(sql, id);
    }

}
