package com.snakekeeper.repository;

import com.snakekeeper.dto.FeederProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 飼料品項 Repository
 */
@Repository
@RequiredArgsConstructor
public class FeederProductJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<FeederProductDTO> rowMapper = (rs, rowNum) -> {
        FeederProductDTO dto = new FeederProductDTO();
        dto.setId(rs.getInt("id"));
        dto.setName(rs.getString("name"));
        dto.setPackageQty(rs.getInt("package_qty"));
        dto.setPackagePrice(rs.getBigDecimal("package_price"));
        dto.setUnitPrice(rs.getBigDecimal("unit_price"));
        return dto;
    };

    public List<FeederProductDTO> findAll() {
        return jdbcTemplate.query(
            "SELECT id, name, package_qty, package_price, unit_price FROM feeder_products ORDER BY id",
            rowMapper
        );
    }

    public java.math.BigDecimal findUnitPriceById(Integer id) {
        List<java.math.BigDecimal> results = jdbcTemplate.queryForList(
            "SELECT unit_price FROM feeder_products WHERE id = ?",
            java.math.BigDecimal.class, id
        );
        return results.isEmpty() ? java.math.BigDecimal.ZERO : results.get(0);
    }
}
