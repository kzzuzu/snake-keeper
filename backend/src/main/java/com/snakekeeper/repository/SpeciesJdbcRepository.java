package com.snakekeeper.repository;

import com.snakekeeper.entity.Species;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 品種 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SpeciesJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Species> rowMapper = (rs, rowNum) -> {
        Species species = new Species();
        species.setId(rs.getInt("id"));
        species.setCode(rs.getString("code"));
        species.setNameZh(rs.getString("name_zh"));
        species.setNameEn(rs.getString("name_en"));
        return species;
    };

    /**
     * 查詢所有品種
     */
    public List<Species> findAll() {
        String sql = "SELECT * FROM species ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper);
    }

    /**
     * 根據 ID 查詢品種
     */
    public Optional<Species> findById(Integer id) {
        String sql = "SELECT * FROM species WHERE id = ?";
        List<Species> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * 根據代碼查詢品種
     */
    public Optional<Species> findByCode(String code) {
        String sql = "SELECT * FROM species WHERE code = ?";
        List<Species> results = jdbcTemplate.query(sql, rowMapper, code);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

}

