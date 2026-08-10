package com.snakekeeper.service;

import com.snakekeeper.dto.CustomerDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.entity.Customer;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.DuplicateResourceException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.CustomerJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 客戶管理服務
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerJdbcRepository customerRepository;

    private static final int[] TAX_ID_WEIGHTS = {1, 2, 1, 2, 1, 2, 4, 1};

    /**
     * 查詢客戶（分頁）
     */
    @Transactional(readOnly = true)
    public PageResponse<CustomerDTO> getAllCustomers(int page, int size, String keyword) {
        log.info("查詢客戶，page={}, size={}, keyword={}", page, size, keyword);
        int offset = page * size;
        List<CustomerDTO> content = customerRepository.findPage(offset, size, keyword)
                .stream().map(this::toDTO).collect(Collectors.toList());
        long total = customerRepository.count(keyword);
        return new PageResponse<>(content, page, size, total);
    }

    /**
     * 根據 ID 查詢客戶
     */
    @Cacheable(value = "customers", key = "'id:' + #id")
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerById(Long id) {
        log.info("查詢客戶 ID={}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到客戶資料，ID: " + id));
        return toDTO(customer);
    }

    /**
     * 新增客戶
     */
    @Transactional
    public CustomerDTO createCustomer(CustomerDTO dto) {
        log.info("新增客戶: {}", dto.getName());
        validateTaxId(dto.getTaxId());
        if (StringUtils.hasText(dto.getPhone()) && customerRepository.existsByPhone(dto.getPhone())) {
            throw new DuplicateResourceException("手機號碼已存在: " + dto.getPhone());
        }
        Customer customer = toEntity(dto);
        Customer saved = customerRepository.save(customer);
        return customerRepository.findById(saved.getId())
                .map(this::toDTO)
                .orElse(toDTO(saved));
    }

    /**
     * 更新客戶
     */
    @CacheEvict(value = "customers", key = "'id:' + #id")
    @Transactional
    public CustomerDTO updateCustomer(Long id, CustomerDTO dto) {
        log.info("更新客戶 ID={}", id);
        validateTaxId(dto.getTaxId());
        customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到客戶資料，ID: " + id));
        if (StringUtils.hasText(dto.getPhone()) && customerRepository.existsByPhoneExcludeId(dto.getPhone(), id)) {
            throw new DuplicateResourceException("手機號碼已存在: " + dto.getPhone());
        }
        Customer customer = toEntity(dto);
        customer.setId(id);
        customerRepository.save(customer);
        return customerRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("找不到客戶資料，ID: " + id));
    }

    /**
     * 刪除客戶（軟刪除）
     */
    @CacheEvict(value = "customers", key = "'id:' + #id")
    @Transactional
    public void deleteCustomer(Long id) {
        log.info("刪除客戶 ID={}", id);
        customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到客戶資料，ID: " + id));
        customerRepository.deleteById(id);
    }

    /**
     * 驗證統一編號格式與檢查碼（邏輯需與前端 customerRules.ts 的 isValidTaxId 保持一致）
     */
    private void validateTaxId(String taxId) {
        if (!StringUtils.hasText(taxId)) {
            return;
        }
        if (!taxId.matches("^\\d{8}$")) {
            throw new BusinessException("統一編號需為 8 碼數字");
        }
        int sum = 0;
        for (int i = 0; i < 8; i++) {
            int product = Character.getNumericValue(taxId.charAt(i)) * TAX_ID_WEIGHTS[i];
            sum += product / 10 + product % 10;
        }
        boolean valid = sum % 10 == 0
                || (taxId.charAt(6) == '7' && (sum + 1) % 10 == 0);
        if (!valid) {
            throw new BusinessException("統一編號檢查碼不正確");
        }
    }

    /**
     * Entity 轉 DTO
     */
    private CustomerDTO toDTO(Customer c) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setGender(c.getGender());
        dto.setGenderLabel(toGenderLabel(c.getGender()));
        dto.setBirthday(c.getBirthday());
        dto.setPhone(c.getPhone());
        dto.setEmail(c.getEmail());
        dto.setCountry(c.getCountry());
        dto.setAddress(c.getAddress());
        dto.setPostalCode(c.getPostalCode());
        dto.setTaxId(c.getTaxId());
        dto.setPreferredDeliveryTime(c.getPreferredDeliveryTime());
        dto.setCustomerType(c.getCustomerType());
        dto.setCustomerLevel(c.getCustomerLevel());
        dto.setBlacklisted(c.isBlacklisted());
        dto.setBank(c.getBank());
        dto.setAccountLastFive(c.getAccountLastFive());
        dto.setNotes(c.getNotes());
        dto.setCreatedAt(c.getCreatedAt());
        dto.setUpdatedAt(c.getUpdatedAt());
        return dto;
    }

    /**
     * DTO 轉 Entity
     */
    private Customer toEntity(CustomerDTO dto) {
        Customer c = new Customer();
        c.setName(dto.getName());
        // 空字串不是合法的 ENUM 值，需轉成 null
        String gender = dto.getGender();
        c.setGender(gender != null && !gender.isBlank() ? gender : null);
        c.setBirthday(dto.getBirthday());
        c.setPhone(dto.getPhone());
        c.setEmail(dto.getEmail());
        c.setCountry(dto.getCountry());
        c.setAddress(dto.getAddress());
        c.setPostalCode(dto.getPostalCode());
        c.setTaxId(dto.getTaxId());
        c.setPreferredDeliveryTime(dto.getPreferredDeliveryTime());
        c.setCustomerType(dto.getCustomerType());
        c.setCustomerLevel(dto.getCustomerLevel());
        c.setBlacklisted(dto.isBlacklisted());
        c.setBank(dto.getBank());
        c.setAccountLastFive(dto.getAccountLastFive());
        c.setNotes(dto.getNotes());
        return c;
    }

    /**
     * 性別代碼轉中文
     */
    private String toGenderLabel(String gender) {
        if (gender == null) return null;
        return switch (gender) {
            case "MALE"   -> "男";
            case "FEMALE" -> "女";
            case "OTHER"  -> "其他";
            default       -> gender;
        };
    }

}
