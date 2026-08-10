package com.snakekeeper.service;

import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.OrderItemDTO;
import com.snakekeeper.entity.Order;
import com.snakekeeper.entity.OrderItem;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.exception.BusinessException;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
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

    // ── 輔助方法 ────────────────────────────────────────────────────

    private Order buildOrder(Long id, String status) {
        Order o = new Order();
        o.setId(id);
        o.setOrderStatus(status);
        o.setDiscountAmount(BigDecimal.ZERO);
        return o;
    }

    private OrderItem buildItem(Long id, Long snakeId, String status, BigDecimal actualPrice) {
        OrderItem item = new OrderItem();
        item.setId(id);
        item.setSnakeId(snakeId);
        item.setStatus(status);
        item.setOriginalPrice(actualPrice);
        item.setActualPrice(actualPrice);
        return item;
    }

    private Snake buildSnake(Long id, String status) {
        Snake s = new Snake();
        s.setId(id);
        s.setStatus(status);
        return s;
    }

    // ── returnOrderItem ────────────────────────────────────────────

    @Test
    void returnOrderItem_shouldMarkReturnedAndRestoreSnakeStatus() {
        OrderItem item = buildItem(2L, 10L, "ACTIVE", BigDecimal.valueOf(5000));
        Order order = buildOrder(1L, "CONFIRMED");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.returnOrderItem(1L, 2L, "DEAD", "飼養兩週後死亡");

        verify(orderItemRepository).returnById(2L, "DEAD", "飼養兩週後死亡");
        verify(snakeRepository).updateStatus(10L, "DEAD");
        verify(snakeRepository).updateSalePrice(10L, null);
    }

    @Test
    void returnOrderItem_whenItemNotFound_shouldThrow() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.returnOrderItem(1L, 99L, "SICK", null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void returnOrderItem_withNullNotes_shouldStillWork() {
        OrderItem item = buildItem(2L, 10L, "ACTIVE", BigDecimal.valueOf(3000));
        Order order = buildOrder(1L, "CONFIRMED");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.returnOrderItem(1L, 2L, "OTHER", null);

        verify(orderItemRepository).returnById(2L, "OTHER", null);
        verify(snakeRepository).updateSalePrice(10L, null);
    }

    @Test
    void returnOrderItem_allReasonVariants_shouldBePassedToRepository() {
        for (String reason : List.of("DEAD", "SICK", "OTHER")) {
            OrderItem item = buildItem(2L, 10L, "ACTIVE", BigDecimal.ZERO);
            Order order = buildOrder(1L, "CONFIRMED");

            when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            orderService.returnOrderItem(1L, 2L, reason, null);

            verify(orderItemRepository).returnById(2L, reason, null);
            verify(snakeRepository).updateSalePrice(10L, null);
            reset(orderItemRepository, orderRepository, snakeRepository);
        }
    }

    // ── deleteOrderItem ────────────────────────────────────────────

    @Test
    void deleteOrderItem_whenItemNotFound_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrderItem(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteOrderItem_activeItem_shouldRestoreSnakeStatusAndClearSalePrice() {
        OrderItem item = buildItem(2L, 10L, "ACTIVE", BigDecimal.valueOf(5000));
        Order order = buildOrder(1L, "PENDING");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrderItem(1L, 2L);

        verify(snakeRepository).updateStatus(10L, "IN_STOCK");
        verify(snakeRepository).updateSalePrice(10L, null);
        verify(orderItemRepository).deleteById(2L);
    }


    @Test
    void deleteOrderItem_returnedItem_shouldNotTouchSnakeOrSalePrice() {
        OrderItem item = buildItem(2L, 10L, "RETURNED", BigDecimal.ZERO);
        Order order = buildOrder(1L, "PENDING");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrderItem(1L, 2L);

        verify(snakeRepository, never()).updateStatus(anyLong(), anyString());
        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    @Test
    void deleteOrderItem_cancelledItem_shouldNotTouchSnakeOrSalePrice() {
        OrderItem item = buildItem(2L, 10L, "CANCELLED", BigDecimal.ZERO);
        Order order = buildOrder(1L, "PENDING");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrderItem(1L, 2L);

        verify(snakeRepository, never()).updateStatus(anyLong(), anyString());
        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    // ── addOrderItem ───────────────────────────────────────────────

    @Test
    void addOrderItem_shouldSetSalePriceWhenSnakeSold() {
        Order order = buildOrder(1L, "PENDING");
        Snake snake = buildSnake(10L, "IN_STOCK");
        OrderItem saved = buildItem(5L, 10L, "ACTIVE", BigDecimal.valueOf(9500));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(snakeRepository.findById(10L)).thenReturn(Optional.of(snake));
        when(orderItemRepository.save(any())).thenReturn(saved);
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(saved));

        OrderItemDTO dto = new OrderItemDTO();
        dto.setSnakeId(10L);
        dto.setOriginalPrice(BigDecimal.valueOf(9500));
        dto.setActualPrice(BigDecimal.valueOf(9500));

        orderService.addOrderItem(1L, dto);

        verify(snakeRepository).updateStatus(10L, "SOLD");
        verify(snakeRepository).updateSalePrice(10L, BigDecimal.valueOf(9500));
    }

    @Test
    void addOrderItem_snakeNotInStock_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        Snake snake = buildSnake(10L, "SOLD");

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(snakeRepository.findById(10L)).thenReturn(Optional.of(snake));

        OrderItemDTO dto = new OrderItemDTO();
        dto.setSnakeId(10L);
        dto.setOriginalPrice(BigDecimal.valueOf(9500));
        dto.setActualPrice(BigDecimal.valueOf(9500));

        assertThatThrownBy(() -> orderService.addOrderItem(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不在庫存中");

        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    @Test
    void returnOrderItem_withInvalidReason_shouldThrow() {
        assertThatThrownBy(() -> orderService.returnOrderItem(1L, 2L, "INVALID", null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("INVALID");

        verify(orderItemRepository, never()).returnById(anyLong(), anyString(), any());
    }

    @Test
    void returnOrderItem_withEmptyReason_shouldThrow() {
        assertThatThrownBy(() -> orderService.returnOrderItem(1L, 2L, "", null))
                .isInstanceOf(BusinessException.class);

        verify(orderItemRepository, never()).returnById(anyLong(), anyString(), any());
    }

    @Test
    void returnOrderItem_shouldUpdatePaymentStatusToUnpaid() {
        OrderItem item = buildItem(2L, 10L, "ACTIVE", BigDecimal.valueOf(5000));
        Order order = buildOrder(1L, "CONFIRMED");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.returnOrderItem(1L, 2L, "SICK", null);

        verify(orderRepository).updatePaymentStatus(1L, "UNPAID");
    }

    // ── updateOrderItem ────────────────────────────────────────────

    @Test
    void updateOrderItem_shouldUpdateSalePriceToNewActualPrice() {
        OrderItem item = buildItem(2L, 10L, "ACTIVE", BigDecimal.valueOf(8000));
        Order order = buildOrder(1L, "CONFIRMED");

        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));
        when(orderItemRepository.save(any())).thenReturn(item);
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderItemDTO dto = new OrderItemDTO();
        dto.setOriginalPrice(BigDecimal.valueOf(11000));
        dto.setActualPrice(BigDecimal.valueOf(11000));

        orderService.updateOrderItem(1L, 2L, dto);

        verify(snakeRepository).updateSalePrice(10L, BigDecimal.valueOf(11000));
    }

    @Test
    void updateOrderItem_whenItemNotFound_shouldThrow() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        OrderItemDTO dto = new OrderItemDTO();
        dto.setActualPrice(BigDecimal.valueOf(11000));

        assertThatThrownBy(() -> orderService.updateOrderItem(1L, 99L, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    // ── cancelOrder ────────────────────────────────────────────────

    @Test
    void cancelOrder_shouldClearSalePriceForAllSnakes() {
        Order order = buildOrder(1L, "CONFIRMED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenReturn(order);

        orderService.cancelOrder(1L, Map.of(10L, "IN_STOCK", 11L, "IN_STOCK"));

        verify(snakeRepository).updateSalePrice(10L, null);
        verify(snakeRepository).updateSalePrice(11L, null);
    }

    @Test
    void cancelOrder_withNullSnakeStatuses_shouldNotCallSalePrice() {
        Order order = buildOrder(1L, "CONFIRMED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenReturn(order);

        orderService.cancelOrder(1L, null);

        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    @Test
    void cancelOrder_alreadyCancelled_shouldThrow() {
        Order order = buildOrder(1L, "CANCELLED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L, Map.of(10L, "IN_STOCK")))
                .isInstanceOf(BusinessException.class);

        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    // ── deleteOrder ────────────────────────────────────────────────

    @Test
    void deleteOrder_withActiveResidualItems_shouldClearSalePrice() {
        Order order = buildOrder(1L, "CANCELLED");
        OrderItem activeItem = buildItem(2L, 10L, "ACTIVE", BigDecimal.valueOf(5000));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(activeItem));

        orderService.deleteOrder(1L, null);

        verify(snakeRepository).updateStatus(10L, "IN_STOCK");
        verify(snakeRepository).updateSalePrice(10L, null);
    }

    @Test
    void deleteOrder_withNoActiveItems_shouldNotCallSalePrice() {
        Order order = buildOrder(1L, "CANCELLED");
        OrderItem returnedItem = buildItem(2L, 10L, "RETURNED", BigDecimal.ZERO);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(returnedItem));

        orderService.deleteOrder(1L, null);

        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    @Test
    void deleteOrder_notCancelled_shouldThrow() {
        Order order = buildOrder(1L, "CONFIRMED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.deleteOrder(1L, null))
                .isInstanceOf(BusinessException.class);

        verify(snakeRepository, never()).updateSalePrice(anyLong(), any());
    }

    // ── updateLogisticsInfo ────────────────────────────────────────

    @Test
    void updateLogisticsInfo_whenKuronekoTrackingNumberInvalid_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO dto = new OrderDTO();
        dto.setDeliveryMethod("KURONEKO");
        dto.setTrackingNumber("ABC123");

        assertThatThrownBy(() -> orderService.updateLogisticsInfo(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("黑貓物流單號需為 12 碼數字");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateLogisticsInfo_whenAirWithoutTrackingNumber_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO dto = new OrderDTO();
        dto.setDeliveryMethod("AIR");

        assertThatThrownBy(() -> orderService.updateLogisticsInfo(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("請輸入物流單號");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateLogisticsInfo_whenDeliveredDateBeforeShippedDate_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        order.setShippedDate(LocalDate.of(2026, 3, 10));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO dto = new OrderDTO();
        dto.setDeliveredDate(LocalDate.of(2026, 3, 5));

        assertThatThrownBy(() -> orderService.updateLogisticsInfo(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("送達日期不能早於出貨日期");

        verify(orderRepository, never()).save(any(Order.class));
    }

    // ── updatePaymentInfo ──────────────────────────────────────────

    @Test
    void updatePaymentInfo_whenDepositPaidDateBeforeOrderDate_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        order.setOrderDate(LocalDate.of(2026, 3, 1));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO dto = new OrderDTO();
        dto.setDepositPaidDate(LocalDate.of(2026, 2, 1));

        assertThatThrownBy(() -> orderService.updatePaymentInfo(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("訂金付款日期不能早於訂單日期");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updatePaymentInfo_whenAccountLastFiveInvalid_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        order.setOrderDate(LocalDate.of(2026, 3, 1));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO dto = new OrderDTO();
        dto.setAccountLastFive("ABC12");

        assertThatThrownBy(() -> orderService.updatePaymentInfo(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("帳號末五碼需為 5 碼數字");

        verify(orderRepository, never()).save(any(Order.class));
    }

    // ── updateRefundInfo ───────────────────────────────────────────

    @Test
    void updateRefundInfo_whenRefundAmountPositiveWithoutRefundDate_shouldThrow() {
        Order order = buildOrder(1L, "PENDING");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO dto = new OrderDTO();
        dto.setRefundAmount(BigDecimal.valueOf(500));

        assertThatThrownBy(() -> orderService.updateRefundInfo(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("有退款金額時請填寫退款日期");

        verify(orderRepository, never()).save(any(Order.class));
    }
}
