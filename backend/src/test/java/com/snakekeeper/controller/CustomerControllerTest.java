package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.CustomerDTO;
import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.service.CustomerService;
import com.snakekeeper.service.OrderService;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getAllCustomers_shouldReturnList() throws Exception {
        CustomerDTO c = new CustomerDTO();
        c.setId(1L);
        c.setName("測試客戶");
        c.setPhone("0912345678");
        PageResponse<CustomerDTO> page = new PageResponse<>(List.of(c), 0, 20, 1);
        when(customerService.getAllCustomers(anyInt(), anyInt(), any())).thenReturn(page);

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].name").value("測試客戶"));
    }

    @Test
    @WithMockUser
    void getCustomerById_shouldReturnCustomer() throws Exception {
        CustomerDTO c = new CustomerDTO();
        c.setId(1L);
        c.setName("測試客戶");
        when(customerService.getCustomerById(1L)).thenReturn(c);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("測試客戶"));
    }

    @Test
    @WithMockUser
    void getCustomerById_whenNotFound_shouldReturnError() throws Exception {
        when(customerService.getCustomerById(999L))
                .thenThrow(new RuntimeException("找不到客戶資料，ID: 999"));

        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("找不到客戶資料，ID: 999"));
    }

    @Test
    @WithMockUser
    void createCustomer_shouldReturnCreated() throws Exception {
        CustomerDTO input = new CustomerDTO();
        input.setName("新客戶");
        input.setPhone("0987654321");

        CustomerDTO created = new CustomerDTO();
        created.setId(2L);
        created.setName("新客戶");
        when(customerService.createCustomer(any(CustomerDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/customers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("新客戶"));
    }

    @Test
    @WithMockUser
    void createCustomer_whenPhoneFormatInvalid_shouldReturnBadRequest() throws Exception {
        CustomerDTO input = new CustomerDTO();
        input.setName("新客戶");
        input.setPhone("abc"); // 不符合手機號碼格式

        mockMvc.perform(post("/api/customers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateCustomer_shouldReturnUpdated() throws Exception {
        CustomerDTO input = new CustomerDTO();
        input.setName("更新客戶");
        input.setPhone("0912345678");

        CustomerDTO updated = new CustomerDTO();
        updated.setId(1L);
        updated.setName("更新客戶");
        when(customerService.updateCustomer(eq(1L), any(CustomerDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/customers/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("更新客戶"));
    }

    @Test
    @WithMockUser
    void deleteCustomer_shouldReturnSuccess() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/customers/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser
    void getOrdersByCustomerId_shouldReturnOrders() throws Exception {
        OrderDTO order = new OrderDTO();
        order.setId(1L);
        order.setCustomerId(1L);
        when(orderService.getOrdersByCustomerId(1L)).thenReturn(List.of(order));

        mockMvc.perform(get("/api/customers/1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].customerId").value(1));
    }
}
