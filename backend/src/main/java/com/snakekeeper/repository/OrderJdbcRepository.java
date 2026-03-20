package com.snakekeeper.repository;

import com.snakekeeper.entity.Order;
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
 * 訂單 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class OrderJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Order> rowMapper = (rs, rowNum) -> {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setCustomerId(rs.getLong("customer_id"));
        if (rs.getDate("order_date") != null) {
            o.setOrderDate(rs.getDate("order_date").toLocalDate());
        }
        o.setDeliveryMethod(rs.getString("delivery_method"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setSubtotal(rs.getBigDecimal("subtotal"));
        o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        o.setDiscountNotes(rs.getString("discount_notes"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setDepositAmount(rs.getBigDecimal("deposit_amount"));
        if (rs.getDate("deposit_paid_date") != null) {
            o.setDepositPaidDate(rs.getDate("deposit_paid_date").toLocalDate());
        }
        o.setBalanceAmount(rs.getBigDecimal("balance_amount"));
        if (rs.getDate("balance_paid_date") != null) {
            o.setBalancePaidDate(rs.getDate("balance_paid_date").toLocalDate());
        }
        o.setTrackingNumber(rs.getString("tracking_number"));
        if (rs.getDate("shipped_date") != null) {
            o.setShippedDate(rs.getDate("shipped_date").toLocalDate());
        }
        if (rs.getDate("delivered_date") != null) {
            o.setDeliveredDate(rs.getDate("delivered_date").toLocalDate());
        }
        o.setRefundAmount(rs.getBigDecimal("refund_amount"));
        o.setRefundDirection(rs.getString("refund_direction"));
        if (rs.getDate("refund_date") != null) {
            o.setRefundDate(rs.getDate("refund_date").toLocalDate());
        }
        o.setRefundNotes(rs.getString("refund_notes"));
        o.setBank(rs.getString("bank"));
        o.setAccountLastFive(rs.getString("account_last_five"));
        o.setPaymentNotes(rs.getString("payment_notes"));
        o.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) {
            o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            o.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        if (rs.getTimestamp("deleted_at") != null) {
            o.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        }
        return o;
    };

    /**
     * 查詢所有訂單（排除軟刪除）
     */
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders WHERE deleted_at IS NULL ORDER BY id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    /**
     * 分頁查詢訂單，支援依訂單狀態及客戶 ID 篩選
     */
    public List<Order> findPage(int offset, int size, String orderStatus, Long customerId) {
        List<Object> params = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM orders WHERE deleted_at IS NULL");
        if (orderStatus != null && !orderStatus.isBlank()) {
            sql.append(" AND order_status = ?");
            params.add(orderStatus);
        }
        if (customerId != null) {
            sql.append(" AND customer_id = ?");
            params.add(customerId);
        }
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(offset);
        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }

    /**
     * 查詢符合條件的訂單總數，用於分頁計算
     */
    public long count(String orderStatus, Long customerId) {
        List<Object> params = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM orders WHERE deleted_at IS NULL");
        if (orderStatus != null && !orderStatus.isBlank()) {
            sql.append(" AND order_status = ?");
            params.add(orderStatus);
        }
        if (customerId != null) {
            sql.append(" AND customer_id = ?");
            params.add(customerId);
        }
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count != null ? count : 0L;
    }

    /**
     * 根據客戶 ID 查詢訂單
     */
    public List<Order> findByCustomerId(Long customerId) {
        String sql = "SELECT * FROM orders WHERE customer_id = ? AND deleted_at IS NULL ORDER BY id DESC";
        return jdbcTemplate.query(sql, rowMapper, customerId);
    }

    /**
     * 依年月查詢非取消訂單（for 財務月報）
     */
    public List<Order> findByYearMonth(String yearMonth) {
        String sql = "SELECT * FROM orders WHERE deleted_at IS NULL AND order_status != 'CANCELLED' " +
                     "AND DATE_FORMAT(order_date, '%Y-%m') = ? ORDER BY id ASC";
        return jdbcTemplate.query(sql, rowMapper, yearMonth);
    }

    /**
     * 依年份查詢非取消訂單（for 財務年報）
     */
    public List<Order> findByYear(String year) {
        String sql = "SELECT * FROM orders WHERE deleted_at IS NULL AND order_status != 'CANCELLED' " +
                     "AND YEAR(order_date) = ? ORDER BY id ASC";
        return jdbcTemplate.query(sql, rowMapper, Integer.parseInt(year));
    }

    /**
     * 根據 ID 查詢訂單
     */
    public Optional<Order> findById(Long id) {
        String sql = "SELECT * FROM orders WHERE id = ? AND deleted_at IS NULL";
        List<Order> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * 新增或更新訂單
     */
    public Order save(Order o) {
        if (o.getId() == null) {
            String sql = "INSERT INTO orders (customer_id, order_date, delivery_method, order_status, payment_status, " +
                         "payment_method, subtotal, discount_amount, discount_notes, total_amount, deposit_amount, " +
                         "deposit_paid_date, balance_amount, balance_paid_date, tracking_number, " +
                         "shipped_date, delivered_date, refund_amount, refund_direction, refund_date, refund_notes, bank, account_last_five, payment_notes, notes) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, o.getCustomerId());
                ps.setObject(2, o.getOrderDate());
                ps.setString(3, o.getDeliveryMethod());
                ps.setString(4, o.getOrderStatus() != null ? o.getOrderStatus() : "PENDING");
                ps.setString(5, o.getPaymentStatus() != null ? o.getPaymentStatus() : "UNPAID");
                ps.setString(6, o.getPaymentMethod());
                ps.setBigDecimal(7, o.getSubtotal() != null ? o.getSubtotal() : BigDecimal.ZERO);
                ps.setBigDecimal(8, o.getDiscountAmount() != null ? o.getDiscountAmount() : BigDecimal.ZERO);
                ps.setString(9, o.getDiscountNotes());
                ps.setBigDecimal(10, o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO);
                ps.setObject(11, o.getDepositAmount());
                ps.setObject(12, o.getDepositPaidDate());
                ps.setObject(13, o.getBalanceAmount());
                ps.setObject(14, o.getBalancePaidDate());
                ps.setString(15, o.getTrackingNumber());
                ps.setObject(16, o.getShippedDate());
                ps.setObject(17, o.getDeliveredDate());
                ps.setObject(18, o.getRefundAmount());
                ps.setString(19, o.getRefundDirection());
                ps.setObject(20, o.getRefundDate());
                ps.setString(21, o.getRefundNotes());
                ps.setString(22, o.getBank());
                ps.setString(23, o.getAccountLastFive());
                ps.setString(24, o.getPaymentNotes());
                ps.setString(25, o.getNotes());
                return ps;
            }, keyHolder);

            o.setId(keyHolder.getKey().longValue());
            log.info("新增訂單成功，ID: {}", o.getId());

        } else {
            String sql = "UPDATE orders SET customer_id = ?, order_date = ?, delivery_method = ?, order_status = ?, " +
                         "payment_status = ?, payment_method = ?, subtotal = ?, discount_amount = ?, discount_notes = ?, " +
                         "total_amount = ?, deposit_amount = ?, deposit_paid_date = ?, " +
                         "balance_amount = ?, balance_paid_date = ?, tracking_number = ?, shipped_date = ?, " +
                         "delivered_date = ?, refund_amount = ?, refund_direction = ?, refund_date = ?, refund_notes = ?, bank = ?, account_last_five = ?, payment_notes = ?, " +
                         "notes = ?, updated_at = NOW() WHERE id = ?";

            jdbcTemplate.update(sql,
                o.getCustomerId(), o.getOrderDate(), o.getDeliveryMethod(), o.getOrderStatus(),
                o.getPaymentStatus(), o.getPaymentMethod(),
                o.getSubtotal() != null ? o.getSubtotal() : BigDecimal.ZERO,
                o.getDiscountAmount() != null ? o.getDiscountAmount() : BigDecimal.ZERO,
                o.getDiscountNotes(),
                o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO,
                o.getDepositAmount(), o.getDepositPaidDate(),
                o.getBalanceAmount(), o.getBalancePaidDate(),
                o.getTrackingNumber(), o.getShippedDate(), o.getDeliveredDate(),
                o.getRefundAmount(), o.getRefundDirection(), o.getRefundDate(), o.getRefundNotes(),
                o.getBank(), o.getAccountLastFive(), o.getPaymentNotes(), o.getNotes(), o.getId()
            );

            log.info("更新訂單成功，ID: {}", o.getId());
        }

        return o;
    }

    /**
     * 更新付款狀態
     */
    public void updatePaymentStatus(Long id, String paymentStatus) {
        String sql = "UPDATE orders SET payment_status = ?, updated_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, paymentStatus, id);
        log.info("更新訂單付款狀態，ID: {}，狀態: {}", id, paymentStatus);
    }

    /**
     * 軟刪除訂單
     */
    public void deleteById(Long id) {
        String sql = "UPDATE orders SET deleted_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("軟刪除訂單，ID: {}", id);
    }

}
