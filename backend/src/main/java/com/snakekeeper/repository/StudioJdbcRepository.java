package com.snakekeeper.repository;

import com.snakekeeper.entity.Studio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 工作室資料存取層
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class StudioJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private static class StudioRowMapper implements RowMapper<Studio> {
        @Override
        public Studio mapRow(ResultSet rs, int rowNum) throws SQLException {
            Studio studio = new Studio();
            studio.setId(rs.getInt("id"));
            studio.setName(rs.getString("name"));
            studio.setCreatedAt(rs.getObject("created_at", java.time.LocalDateTime.class));
            studio.setUpdatedAt(rs.getObject("updated_at", java.time.LocalDateTime.class));
            studio.setDeletedAt(rs.getObject("deleted_at", java.time.LocalDateTime.class));
            return studio;
        }
    }

    /**
     * 查詢所有工作室（不含軟刪除）
     */
    public List<Studio> findAll() {
        String sql = "SELECT * FROM studios WHERE deleted_at IS NULL ORDER BY id";
        return jdbcTemplate.query(sql, new StudioRowMapper());
    }

}

