package com.snakekeeper.repository;

import com.snakekeeper.dto.OrderItemDTO;
import com.snakekeeper.entity.OrderItem;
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
import java.util.List;
import java.util.Optional;

/**
 * 訂單品項 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class OrderItemJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<OrderItem> rowMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setSnakeId(rs.getLong("snake_id"));
        item.setOriginalPrice(rs.getBigDecimal("original_price"));
        item.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        item.setDiscountNotes(rs.getString("discount_notes"));
        item.setActualPrice(rs.getBigDecimal("actual_price"));
        item.setStatus(rs.getString("status"));
        item.setReturnReason(rs.getString("return_reason"));
        item.setReturnNotes(rs.getString("return_notes"));
        if (rs.getTimestamp("created_at") != null) {
            item.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            item.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return item;
    };

    private final RowMapper<OrderItemDTO> dtoMapper = (rs, rowNum) -> {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(rs.getLong("id"));
        dto.setOrderId(rs.getLong("order_id"));
        dto.setSnakeId(rs.getLong("snake_id"));
        dto.setSnakeCode(rs.getString("snake_code"));
        dto.setSnakeMorph(rs.getString("morph_zh"));
        dto.setOriginalPrice(rs.getBigDecimal("original_price"));
        dto.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        dto.setDiscountNotes(rs.getString("discount_notes"));
        dto.setActualPrice(rs.getBigDecimal("actual_price"));
        dto.setStatus(rs.getString("status"));
        dto.setReturnReason(rs.getString("return_reason"));
        dto.setReturnNotes(rs.getString("return_notes"));
        if (rs.getTimestamp("created_at") != null) {
            dto.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            dto.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return dto;
    };

    /**
     * 查詢訂單品項（JOIN 蛇隻資訊，用於詳情頁顯示）
     */
    public List<OrderItemDTO> findDTOsByOrderId(Long orderId) {
        String sql = "SELECT oi.*, s.code AS snake_code, s.morph_zh " +
                     "FROM order_items oi " +
                     "LEFT JOIN snakes s ON oi.snake_id = s.id " +
                     "WHERE oi.order_id = ? " +
                     "ORDER BY oi.id ASC";
        return jdbcTemplate.query(sql, dtoMapper, orderId);
    }

    /**
     * 查詢訂單品項（純 Entity，用於小計計算）
     */
    public List<OrderItem> findByOrderId(Long orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, rowMapper, orderId);
    }

    /**
     * 根據 ID 查詢品項
     */
    public Optional<OrderItem> findById(Long id) {
        String sql = "SELECT * FROM order_items WHERE id = ?";
        List<OrderItem> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * 新增或更新品項
     */
    public OrderItem save(OrderItem item) {
        if (item.getId() == null) {
            String sql = "INSERT INTO order_items (order_id, snake_id, original_price, discount_amount, " +
                         "discount_notes, actual_price, status) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')";

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, item.getOrderId());
                ps.setLong(2, item.getSnakeId());
                ps.setBigDecimal(3, item.getOriginalPrice());
                ps.setBigDecimal(4, item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO);
                ps.setString(5, item.getDiscountNotes());
                ps.setBigDecimal(6, item.getActualPrice());
                return ps;
            }, keyHolder);

            item.setId(keyHolder.getKey().longValue());
            log.info("新增訂單品項成功，ID: {}", item.getId());

        } else {
            String sql = "UPDATE order_items SET snake_id = ?, original_price = ?, discount_amount = ?, " +
                         "discount_notes = ?, actual_price = ?, updated_at = NOW() WHERE id = ?";

            jdbcTemplate.update(sql,
                item.getSnakeId(), item.getOriginalPrice(),
                item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO,
                item.getDiscountNotes(), item.getActualPrice(),
                item.getId()
            );

            log.info("更新訂單品項成功，ID: {}", item.getId());
        }

        return item;
    }

    /**
     * 標記品項為已換貨（只改 status，保留原 snake_id 作為歷史記錄）
     */
    public void markExchangedById(Long id) {
        String sql = "UPDATE order_items SET status = 'EXCHANGED', updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("標記訂單品項換貨，ID: {}", id);
    }

    /**
     * 標記品項為退貨
     */
    public void returnById(Long id, String returnReason, String returnNotes) {
        String sql = "UPDATE order_items SET status = 'RETURNED', return_reason = ?, return_notes = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, returnReason, returnNotes, id);
        log.info("標記訂單品項退貨，ID: {}，原因: {}", id, returnReason);
    }

    /**
     * 將訂單下所有 ACTIVE 品項標記為已取消
     */
    public void cancelActiveByOrderId(Long orderId) {
        String sql = "UPDATE order_items SET status = 'CANCELLED', updated_at = NOW() WHERE order_id = ? AND status = 'ACTIVE'";
        jdbcTemplate.update(sql, orderId);
        log.info("取消訂單品項 (order_id={})", orderId);
    }

    /**
     * 刪除品項
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM order_items WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("刪除訂單品項，ID: {}", id);
    }

    /**
     * 依蛇隻 ID 尋找有效的銷售記錄（含訂單和客戶資訊）
     */
    public Optional<SaleResult> findSaleBySnakeId(Long snakeId) {
        String sql = "SELECT oi.actual_price, o.id AS order_id, c.name AS customer_name " +
                     "FROM order_items oi " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "JOIN customers c ON o.customer_id = c.id " +
                     "WHERE oi.snake_id = ? AND oi.status = 'ACTIVE' AND o.deleted_at IS NULL " +
                     "LIMIT 1";
        List<SaleResult> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            SaleResult r = new SaleResult();
            r.actualPrice = rs.getBigDecimal("actual_price");
            r.orderId = rs.getLong("order_id");
            r.customerName = rs.getString("customer_name");
            return r;
        }, snakeId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public static class SaleResult {
        public BigDecimal actualPrice;
        public Long orderId;
        public String customerName;
    }

}
