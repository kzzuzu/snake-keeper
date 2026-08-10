package com.snakekeeper.service;

import com.snakekeeper.dto.CustomerDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.entity.Customer;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.DuplicateResourceException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.CustomerJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerJdbcRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    // ── getAllCustomers ────────────────────────────────────────────

    @Test
    void getAllCustomers_shouldReturnMappedDTOs() {
        Customer c = new Customer();
        c.setId(1L);
        c.setName("王小明");
        c.setGender("MALE");
        c.setPhone("0912345678");
        when(customerRepository.findPage(0, 20, null)).thenReturn(List.of(c));
        when(customerRepository.count(null)).thenReturn(1L);

        PageResponse<CustomerDTO> result = customerService.getAllCustomers(0, 20, null);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("王小明");
        assertThat(result.getContent().get(0).getGenderLabel()).isEqualTo("男");
        assertThat(result.getTotal()).isEqualTo(1L);
    }

    // ── getCustomerById ────────────────────────────────────────────

    @Test
    void getCustomerById_whenExists_shouldReturnDTO() {
        Customer c = new Customer();
        c.setId(1L);
        c.setName("王小明");
        c.setGender("FEMALE");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(c));

        CustomerDTO result = customerService.getCustomerById(1L);

        assertThat(result.getName()).isEqualTo("王小明");
        assertThat(result.getGenderLabel()).isEqualTo("女");
    }

    @Test
    void getCustomerById_whenNotFound_shouldThrow() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── createCustomer ─────────────────────────────────────────────

    @Test
    void createCustomer_whenPhoneDuplicate_shouldThrow() {
        CustomerDTO dto = new CustomerDTO();
        dto.setName("新客戶");
        dto.setPhone("0912345678");
        when(customerRepository.existsByPhone("0912345678")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(dto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("0912345678");
    }

    @Test
    void createCustomer_whenPhoneUnique_shouldReturnDTO() {
        CustomerDTO dto = new CustomerDTO();
        dto.setName("新客戶");
        dto.setPhone("0900000000");
        dto.setGender("OTHER");

        Customer saved = new Customer();
        saved.setId(2L);
        saved.setName("新客戶");
        saved.setPhone("0900000000");
        saved.setGender("OTHER");

        when(customerRepository.existsByPhone("0900000000")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(saved);
        when(customerRepository.findById(2L)).thenReturn(Optional.of(saved));

        CustomerDTO result = customerService.createCustomer(dto);

        assertThat(result.getName()).isEqualTo("新客戶");
        assertThat(result.getGenderLabel()).isEqualTo("其他");
    }

    @Test
    void createCustomer_whenTaxIdFormatInvalid_shouldThrow() {
        CustomerDTO dto = new CustomerDTO();
        dto.setName("新客戶");
        dto.setTaxId("1234567"); // 只有 7 碼

        assertThatThrownBy(() -> customerService.createCustomer(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("統一編號需為 8 碼數字");

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomer_whenTaxIdChecksumInvalid_shouldThrow() {
        CustomerDTO dto = new CustomerDTO();
        dto.setName("新客戶");
        dto.setTaxId("12345678"); // 格式正確但檢查碼不對

        assertThatThrownBy(() -> customerService.createCustomer(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("統一編號檢查碼不正確");

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomer_whenTaxIdValid_shouldSucceed() {
        CustomerDTO dto = new CustomerDTO();
        dto.setName("新客戶");
        dto.setTaxId("53212539"); // 合法統編（檢查碼正確）

        Customer saved = new Customer();
        saved.setId(3L);
        saved.setName("新客戶");
        saved.setTaxId("53212539");

        when(customerRepository.save(any(Customer.class))).thenReturn(saved);
        when(customerRepository.findById(3L)).thenReturn(Optional.of(saved));

        CustomerDTO result = customerService.createCustomer(dto);

        assertThat(result.getTaxId()).isEqualTo("53212539");
    }

    // ── updateCustomer ─────────────────────────────────────────────

    @Test
    void updateCustomer_whenNotFound_shouldThrow() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateCustomer(99L, new CustomerDTO()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateCustomer_whenPhoneTakenByOther_shouldThrow() {
        Customer existing = new Customer();
        existing.setId(1L);
        existing.setPhone("0911111111");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));

        CustomerDTO dto = new CustomerDTO();
        dto.setPhone("0922222222");
        when(customerRepository.existsByPhoneExcludeId("0922222222", 1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.updateCustomer(1L, dto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("0922222222");
    }

    // ── deleteCustomer ─────────────────────────────────────────────

    @Test
    void deleteCustomer_whenNotFound_shouldThrow() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.deleteCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteCustomer_whenExists_shouldCallRepository() {
        Customer c = new Customer();
        c.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(c));
        doNothing().when(customerRepository).deleteById(1L);

        customerService.deleteCustomer(1L);

        verify(customerRepository).deleteById(1L);
    }

    // ── genderLabel ────────────────────────────────────────────────

    @Test
    void getAllCustomers_shouldConvertGenderLabels() {
        Customer male = new Customer();
        male.setId(1L);
        male.setGender("MALE");

        Customer female = new Customer();
        female.setId(2L);
        female.setGender("FEMALE");

        Customer other = new Customer();
        other.setId(3L);
        other.setGender("OTHER");

        Customer unknown = new Customer();
        unknown.setId(4L);
        unknown.setGender("UNKNOWN");

        when(customerRepository.findPage(0, 20, null)).thenReturn(List.of(male, female, other, unknown));
        when(customerRepository.count(null)).thenReturn(4L);

        PageResponse<CustomerDTO> result = customerService.getAllCustomers(0, 20, null);

        assertThat(result.getContent().get(0).getGenderLabel()).isEqualTo("男");
        assertThat(result.getContent().get(1).getGenderLabel()).isEqualTo("女");
        assertThat(result.getContent().get(2).getGenderLabel()).isEqualTo("其他");
        assertThat(result.getContent().get(3).getGenderLabel()).isEqualTo("UNKNOWN");
    }
}
