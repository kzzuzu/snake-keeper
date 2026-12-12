package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.OrderItemDTO;
import com.snakekeeper.dto.PageResponse;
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

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
    void getAllOrders_shouldReturnList() throws Exception {
        OrderDTO order = new OrderDTO();
        order.setId(1L);
        order.setCustomerId(1L);
        PageResponse<OrderDTO> page = new PageResponse<>(List.of(order), 0, 20, 1);
        when(orderService.getAllOrders(anyInt(), anyInt(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].customerId").value(1));
    }

    @Test
    @WithMockUser
    void getOrderById_shouldReturnOrder() throws Exception {
        OrderDTO order = new OrderDTO();
        order.setId(1L);
        order.setCustomerName("測試客戶");
        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.customerName").value("測試客戶"));
    }

    @Test
    @WithMockUser
    void getOrderById_whenNotFound_shouldReturnError() throws Exception {
        when(orderService.getOrderById(999L))
                .thenThrow(new RuntimeException("找不到訂單，ID: 999"));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("找不到訂單，ID: 999"));
    }

    @Test
    @WithMockUser
    void createOrder_shouldReturnCreated() throws Exception {
        OrderDTO input = new OrderDTO();
        input.setCustomerId(1L);
        input.setOrderDate(LocalDate.of(2026, 3, 1));
        input.setDeliveryMethod("PICKUP");

        OrderDTO created = new OrderDTO();
        created.setId(1L);
        created.setCustomerId(1L);
        when(orderService.createOrder(any(OrderDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/orders")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.customerId").value(1));
    }

    @Test
    @WithMockUser
    void createOrder_whenAccountLastFiveInvalid_shouldReturnBadRequest() throws Exception {
        OrderDTO input = new OrderDTO();
        input.setCustomerId(1L);
        input.setOrderDate(LocalDate.of(2026, 3, 1));
        input.setDeliveryMethod("PICKUP");
        input.setAccountLastFive("ABC12"); // 不符合 5 碼數字格式

        mockMvc.perform(post("/api/orders")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deleteOrder_shouldReturnSuccess() throws Exception {
        doNothing().when(orderService).deleteOrder(eq(1L), any());

        mockMvc.perform(delete("/api/orders/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser
    void addOrderItem_shouldReturnCreatedItem() throws Exception {
        OrderItemDTO input = new OrderItemDTO();
        input.setSnakeId(1L);

        OrderItemDTO created = new OrderItemDTO();
        created.setId(1L);
        created.setSnakeId(1L);
        when(orderService.addOrderItem(eq(1L), any(OrderItemDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/orders/1/items")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.snakeId").value(1));
    }

    @Test
    @WithMockUser
    void returnOrderItem_shouldAcceptReasonAndNotes() throws Exception {
        OrderItemDTO body = new OrderItemDTO();
        body.setReturnReason("DEAD");
        body.setReturnNotes("飼養兩週後死亡");

        doNothing().when(orderService).returnOrderItem(eq(1L), eq(2L), eq("DEAD"), eq("飼養兩週後死亡"));

        mockMvc.perform(post("/api/orders/1/items/2/return")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser
    void deleteOrderItem_shouldReturnSuccess() throws Exception {
        doNothing().when(orderService).deleteOrderItem(1L, 2L);

        mockMvc.perform(delete("/api/orders/1/items/2").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
