package com.snakekeeper.repository;

import com.snakekeeper.entity.Customer;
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
 * 客戶資料 Repository (JDBC 實作)
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class CustomerJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Customer> rowMapper = (rs, rowNum) -> {
        Customer c = new Customer();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setGender(rs.getString("gender"));

        if (rs.getDate("birthday") != null) {
            c.setBirthday(rs.getDate("birthday").toLocalDate());
        }

        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setCountry(rs.getString("country"));
        c.setAddress(rs.getString("address"));
        c.setPostalCode(rs.getString("postal_code"));
        c.setTaxId(rs.getString("tax_id"));
        c.setPreferredDeliveryTime(rs.getString("preferred_delivery_time"));
        c.setCustomerType(rs.getString("customer_type"));
        c.setCustomerLevel(rs.getString("customer_level"));
        c.setBlacklisted(rs.getInt("is_blacklisted") == 1);
        c.setBank(rs.getString("bank"));
        c.setAccountLastFive(rs.getString("account_last_five"));
        c.setNotes(rs.getString("notes"));

        if (rs.getTimestamp("created_at") != null) {
            c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            c.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        if (rs.getTimestamp("deleted_at") != null) {
            c.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        }

        return c;
    };

    /**
     * 查詢所有客戶（軟刪除排除）
     */
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers WHERE deleted_at IS NULL ORDER BY id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public List<Customer> findPage(int offset, int size, String keyword) {
        List<Object> params = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM customers WHERE deleted_at IS NULL");
        appendKeywordCondition(sql, params, keyword);
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(offset);
        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }

    public long count(String keyword) {
        List<Object> params = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM customers WHERE deleted_at IS NULL");
        appendKeywordCondition(sql, params, keyword);
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count != null ? count : 0L;
    }

    private void appendKeywordCondition(StringBuilder sql, List<Object> params, String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (name LIKE ? OR phone LIKE ? OR notes LIKE ?)");
            String like = "%" + keyword + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
    }

    /**
     * 根據 ID 查詢客戶
     */
    public Optional<Customer> findById(Long id) {
        String sql = "SELECT * FROM customers WHERE id = ? AND deleted_at IS NULL";
        List<Customer> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * 依手機號碼檢查是否已存在（新增時使用）
     */
    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM customers WHERE phone = ? AND deleted_at IS NULL";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone);
        return count != null && count > 0;
    }

    /**
     * 依手機號碼檢查是否已存在，排除自身（更新時使用）
     */
    public boolean existsByPhoneExcludeId(String phone, Long id) {
        String sql = "SELECT COUNT(*) FROM customers WHERE phone = ? AND id != ? AND deleted_at IS NULL";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone, id);
        return count != null && count > 0;
    }

    /**
     * 新增或更新客戶
     */
    public Customer save(Customer c) {
        if (c.getId() == null) {
            String sql = "INSERT INTO customers (name, gender, birthday, phone, email, country, address, " +
                         "postal_code, tax_id, preferred_delivery_time, customer_type, customer_level, " +
                         "is_blacklisted, bank, account_last_five, notes) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, c.getName());
                ps.setString(2, c.getGender());
                ps.setObject(3, c.getBirthday());
                ps.setString(4, c.getPhone());
                ps.setString(5, c.getEmail());
                ps.setString(6, c.getCountry());
                ps.setString(7, c.getAddress());
                ps.setString(8, c.getPostalCode());
                ps.setString(9, c.getTaxId());
                ps.setString(10, c.getPreferredDeliveryTime());
                ps.setString(11, c.getCustomerType());
                ps.setString(12, c.getCustomerLevel());
                ps.setInt(13, c.isBlacklisted() ? 1 : 0);
                ps.setString(14, c.getBank());
                ps.setString(15, c.getAccountLastFive());
                ps.setString(16, c.getNotes());
                return ps;
            }, keyHolder);

            c.setId(keyHolder.getKey().longValue());
            log.info("新增客戶成功，ID: {}", c.getId());

        } else {
            String sql = "UPDATE customers SET name = ?, gender = ?, birthday = ?, phone = ?, email = ?, " +
                         "country = ?, address = ?, postal_code = ?, tax_id = ?, preferred_delivery_time = ?, " +
                         "customer_type = ?, customer_level = ?, is_blacklisted = ?, bank = ?, account_last_five = ?, notes = ?, updated_at = NOW() " +
                         "WHERE id = ?";

            jdbcTemplate.update(sql,
                c.getName(), c.getGender(), c.getBirthday(), c.getPhone(), c.getEmail(),
                c.getCountry(), c.getAddress(), c.getPostalCode(), c.getTaxId(),
                c.getPreferredDeliveryTime(), c.getCustomerType(), c.getCustomerLevel(),
                c.isBlacklisted() ? 1 : 0, c.getBank(), c.getAccountLastFive(), c.getNotes(), c.getId()
            );

            log.info("更新客戶成功，ID: {}", c.getId());
        }

        return c;
    }

    /**
     * 軟刪除客戶
     */
    public void deleteById(Long id) {
        String sql = "UPDATE customers SET deleted_at = NOW() WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("軟刪除客戶，ID: {}", id);
    }

}
