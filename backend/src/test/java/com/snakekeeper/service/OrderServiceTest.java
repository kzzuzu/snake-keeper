package com.snakekeeper.service;

import com.snakekeeper.entity.Order;
import com.snakekeeper.entity.OrderItem;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.CustomerJdbcRepository;
import com.snakekeeper.repository.OrderItemJdbcRepository;
import com.snakekeeper.repository.OrderJdbcRepository;
import com.snakekeeper.repository.SnakeJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderJdbcRepository orderRepository;

    @Mock
    private OrderItemJdbcRepository orderItemRepository;

    @Mock
    private CustomerJdbcRepository customerRepository;

    @Mock
    private SnakeJdbcRepository snakeRepository;

    @InjectMocks
    private OrderService orderService;

    // ── returnOrderItem ────────────────────────────────────────────

    @Test
    void returnOrderItem_shouldMarkReturnedAndRestoreSnakeStatus() {
        OrderItem item = new OrderItem();
        item.setId(2L);
        item.setSnakeId(10L);
        item.setStatus("ACTIVE");
        item.setOriginalPrice(BigDecimal.valueOf(5000));
        item.setActualPrice(BigDecimal.valueOf(5000));

        Order order = new Order();
        order.setId(1L);
        order.setDiscountAmount(BigDecimal.ZERO);

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.returnOrderItem(1L, 2L, "DEATH", "飼養兩週後死亡");

        verify(orderItemRepository).returnById(2L, "DEATH", "飼養兩週後死亡");
        verify(snakeRepository).updateStatus(10L, "IN_STOCK");
    }

    @Test
    void returnOrderItem_whenItemNotFound_shouldThrow() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.returnOrderItem(1L, 99L, "ILLNESS", null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void returnOrderItem_withNullNotes_shouldStillWork() {
        OrderItem item = new OrderItem();
        item.setId(2L);
        item.setSnakeId(10L);
        item.setStatus("ACTIVE");
        item.setOriginalPrice(BigDecimal.valueOf(3000));
        item.setActualPrice(BigDecimal.valueOf(3000));

        Order order = new Order();
        order.setId(1L);
        order.setDiscountAmount(BigDecimal.ZERO);

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.returnOrderItem(1L, 2L, "OTHER", null);

        verify(orderItemRepository).returnById(2L, "OTHER", null);
    }

    // ── returnReasonLabel（透過 getOrderById 中的品項組裝來驗證）──────

    @Test
    void returnOrderItem_allReasonVariants_shouldBePassedToRepository() {
        for (String reason : List.of("DEATH", "ILLNESS", "OTHER")) {
            OrderItem item = new OrderItem();
            item.setId(2L);
            item.setSnakeId(10L);
            item.setStatus("ACTIVE");
            item.setOriginalPrice(BigDecimal.ZERO);
            item.setActualPrice(BigDecimal.ZERO);

            Order order = new Order();
            order.setId(1L);
            order.setDiscountAmount(BigDecimal.ZERO);

            when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            orderService.returnOrderItem(1L, 2L, reason, null);

            verify(orderItemRepository).returnById(2L, reason, null);
            reset(orderItemRepository, orderRepository);
        }
    }

    // ── deleteOrderItem ────────────────────────────────────────────

    @Test
    void deleteOrderItem_whenItemNotFound_shouldThrow() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrderItem(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteOrderItem_activeItem_shouldRestoreSnakeStatus() {
        OrderItem item = new OrderItem();
        item.setId(2L);
        item.setSnakeId(10L);
        item.setStatus("ACTIVE");
        item.setActualPrice(BigDecimal.valueOf(5000));

        Order order = new Order();
        order.setId(1L);
        order.setDiscountAmount(BigDecimal.ZERO);

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrderItem(1L, 2L);

        verify(snakeRepository).updateStatus(10L, "IN_STOCK");
        verify(orderItemRepository).deleteById(2L);
    }

    @Test
    void deleteOrderItem_returnedItem_shouldNotRestoreSnakeStatus() {
        OrderItem item = new OrderItem();
        item.setId(2L);
        item.setSnakeId(10L);
        item.setStatus("RETURNED");
        item.setActualPrice(BigDecimal.ZERO);

        Order order = new Order();
        order.setId(1L);
        order.setDiscountAmount(BigDecimal.ZERO);

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrderItem(1L, 2L);

        verify(snakeRepository, never()).updateStatus(anyLong(), anyString());
    }
}
