package com.snakekeeper.service;

import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.OrderItemDTO;
import com.snakekeeper.entity.Order;
import com.snakekeeper.entity.OrderItem;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.CustomerJdbcRepository;
import com.snakekeeper.repository.OrderItemJdbcRepository;
import com.snakekeeper.repository.OrderJdbcRepository;
import com.snakekeeper.repository.SnakeJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 訂單管理服務
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderJdbcRepository orderRepository;
    private final OrderItemJdbcRepository orderItemRepository;
    private final CustomerJdbcRepository customerRepository;
    private final SnakeJdbcRepository snakeRepository;

    /**
     * 查詢所有訂單（不含品項，用於列表頁）
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        log.info("查詢所有訂單");
        return orderRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查詢訂單詳情（含品項，用於詳情頁）
     */
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        log.info("查詢訂單 ID={}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));
        OrderDTO dto = toDTO(order);
        List<OrderItemDTO> items = orderItemRepository.findDTOsByOrderId(id);
        items.forEach(item -> {
            item.setStatusLabel(itemStatusLabel(item.getStatus()));
            item.setReturnReasonLabel(returnReasonLabel(item.getReturnReason()));
        });
        dto.setItems(items);
        return dto;
    }

    /**
     * 查詢指定客戶的所有訂單
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByCustomerId(Long customerId) {
        log.info("查詢客戶 ID={} 的訂單", customerId);
        return orderRepository.findByCustomerId(customerId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 新增訂單
     */
    @Transactional
    public OrderDTO createOrder(OrderDTO dto) {
        log.info("新增訂單，客戶 ID: {}", dto.getCustomerId());
        customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("找不到客戶，ID: " + dto.getCustomerId()));
        Order order = toEntity(dto);
        Order saved = orderRepository.save(order);
        return toDTO(saved);
    }

    /**
     * 更新訂單
     */
    @Transactional
    public OrderDTO updateOrder(Long id, OrderDTO dto) {
        log.info("更新訂單 ID={}", id);
        orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));
        if (dto.getCustomerId() != null) {
            customerRepository.findById(dto.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("找不到客戶，ID: " + dto.getCustomerId()));
        }
        Order order = toEntity(dto);
        order.setId(id);
        orderRepository.save(order);
        recalculateTotals(id);
        return getOrderById(id);
    }

    /**
     * 刪除訂單（軟刪除）
     */
    @Transactional
    public void deleteOrder(Long id) {
        log.info("刪除訂單 ID={}", id);
        orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));
        orderRepository.deleteById(id);
    }

    /**
     * 新增訂單品項，並重新計算訂單金額
     */
    @Transactional
    public OrderItemDTO addOrderItem(Long orderId, OrderItemDTO dto) {
        log.info("新增品項至訂單 ID={}", orderId);
        orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + orderId));

        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setSnakeId(dto.getSnakeId());
        item.setOriginalPrice(dto.getOriginalPrice());
        item.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        item.setDiscountNotes(dto.getDiscountNotes());
        item.setActualPrice(dto.getActualPrice());

        OrderItem saved = orderItemRepository.save(item);
        snakeRepository.updateStatus(item.getSnakeId(), "SOLD");
        recalculateTotals(orderId);

        dto.setId(saved.getId());
        dto.setOrderId(orderId);
        return dto;
    }

    /**
     * 刪除訂單品項，並重新計算訂單金額
     * ACTIVE / EXCHANGED 品項刪除時，蛇隻狀態改回 IN_STOCK
     */
    @Transactional
    public void deleteOrderItem(Long orderId, Long itemId) {
        log.info("刪除訂單品項 ID={} (訂單 ID={})", itemId, orderId);
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單品項，ID: " + itemId));
        if ("ACTIVE".equals(item.getStatus()) || "EXCHANGED".equals(item.getStatus())) {
            snakeRepository.updateStatus(item.getSnakeId(), "IN_STOCK");
        }
        orderItemRepository.deleteById(itemId);
        recalculateTotals(orderId);
    }

    /**
     * 標記訂單品項為退貨，蛇隻狀態改回 IN_STOCK，並重新計算訂單金額
     */
    private static final java.util.Set<String> VALID_RETURN_REASONS = java.util.Set.of("DEATH", "ILLNESS", "OTHER");

    @Transactional
    public void returnOrderItem(Long orderId, Long itemId, String returnReason, String returnNotes) {
        if (returnReason == null || returnReason.isBlank()) {
            throw new BusinessException("退貨原因不能為空");
        }
        if (!VALID_RETURN_REASONS.contains(returnReason)) {
            throw new BusinessException("無效的退貨原因: " + returnReason + "，允許值為 DEATH / ILLNESS / OTHER");
        }
        log.info("標記訂單品項退貨 ID={} (訂單 ID={})，原因: {}", itemId, orderId, returnReason);
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單品項，ID: " + itemId));
        orderItemRepository.returnById(itemId, returnReason, returnNotes);
        snakeRepository.updateStatus(item.getSnakeId(), "IN_STOCK");
        recalculateTotals(orderId);
    }

    /**
     * 換貨：舊蛇改回 IN_STOCK，新蛇改為 SOLD，品項更新為新蛇並標記 EXCHANGED
     */
    @Transactional
    public void exchangeOrderItem(Long orderId, Long itemId, Long newSnakeId) {
        log.info("換貨 品項 ID={} (訂單 ID={})，新蛇 ID={}", itemId, orderId, newSnakeId);
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單品項，ID: " + itemId));
        snakeRepository.updateStatus(item.getSnakeId(), "IN_STOCK");
        snakeRepository.updateStatus(newSnakeId, "SOLD");
        orderItemRepository.exchangeById(itemId, newSnakeId);
        recalculateTotals(orderId);
    }

    /**
     * 重新計算訂單 subtotal 與 total_amount（只計算 ACTIVE 品項）
     */
    private void recalculateTotals(Long orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        BigDecimal subtotal = items.stream()
                .filter(i -> "ACTIVE".equals(i.getStatus()))
                .map(OrderItem::getActualPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + orderId));

        BigDecimal discount = order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO;

        order.setSubtotal(subtotal);
        order.setTotalAmount(total);
        orderRepository.save(order);
    }

    /**
     * 付款方式代碼轉中文
     */
    private String paymentMethodLabel(String method) {
        if (method == null) return null;
        return switch (method) {
            case "BANK_TRANSFER"  -> "銀行轉帳";
            case "CASH"           -> "現金";
            case "CREDIT_CARD"    -> "信用卡";
            case "MOBILE_PAYMENT" -> "行動支付";
            default               -> method;
        };
    }

    /**
     * 配送方式代碼轉中文
     */
    private String deliveryMethodLabel(String method) {
        if (method == null) return null;
        return switch (method) {
            case "KURONEKO" -> "宅配(黑貓)";
            case "AIR"      -> "宅配(空軍)";
            case "PICKUP"   -> "自取";
            case "PERSONAL" -> "親送";
            default         -> method;
        };
    }

    /**
     * 退貨原因代碼轉中文
     */
    private String returnReasonLabel(String reason) {
        if (reason == null) return null;
        return switch (reason) {
            case "DEATH"   -> "死亡";
            case "ILLNESS" -> "生病";
            case "OTHER"   -> "其他";
            default        -> reason;
        };
    }

    /**
     * 品項狀態代碼轉中文
     */
    private String itemStatusLabel(String status) {
        if (status == null) return "有效";
        return switch (status) {
            case "ACTIVE"    -> "有效";
            case "RETURNED"  -> "已退貨";
            case "EXCHANGED" -> "已換貨";
            case "CANCELLED" -> "已取消";
            default          -> status;
        };
    }

    /**
     * Entity 轉 DTO
     */
    private OrderDTO toDTO(Order o) {
        OrderDTO dto = new OrderDTO();
        dto.setId(o.getId());
        dto.setCustomerId(o.getCustomerId());
        if (o.getCustomerId() != null) {
            customerRepository.findById(o.getCustomerId())
                    .ifPresent(c -> dto.setCustomerName(c.getName()));
        }
        dto.setOrderDate(o.getOrderDate());
        dto.setDeliveryMethod(o.getDeliveryMethod());
        dto.setDeliveryMethodLabel(deliveryMethodLabel(o.getDeliveryMethod()));
        dto.setOrderStatus(o.getOrderStatus());
        dto.setPaymentStatus(o.getPaymentStatus());
        dto.setPaymentMethod(o.getPaymentMethod());
        dto.setPaymentMethodLabel(paymentMethodLabel(o.getPaymentMethod()));
        dto.setSubtotal(o.getSubtotal());
        dto.setDiscountAmount(o.getDiscountAmount());
        dto.setDiscountNotes(o.getDiscountNotes());
        dto.setTotalAmount(o.getTotalAmount());
        dto.setDepositAmount(o.getDepositAmount());
        dto.setDepositPaidDate(o.getDepositPaidDate());
        dto.setBalanceAmount(o.getBalanceAmount());
        dto.setBalancePaidDate(o.getBalancePaidDate());
        dto.setTrackingNumber(o.getTrackingNumber());
        dto.setShippedDate(o.getShippedDate());
        dto.setDeliveredDate(o.getDeliveredDate());
        dto.setRefundAmount(o.getRefundAmount());
        dto.setRefundDate(o.getRefundDate());
        dto.setRefundNotes(o.getRefundNotes());
        dto.setPaymentNotes(o.getPaymentNotes());
        dto.setNotes(o.getNotes());
        dto.setCreatedAt(o.getCreatedAt());
        dto.setUpdatedAt(o.getUpdatedAt());
        return dto;
    }

    /**
     * DTO 轉 Entity
     */
    private Order toEntity(OrderDTO dto) {
        Order o = new Order();
        o.setCustomerId(dto.getCustomerId());
        o.setOrderDate(dto.getOrderDate());
        o.setDeliveryMethod(dto.getDeliveryMethod());
        o.setOrderStatus(dto.getOrderStatus() != null ? dto.getOrderStatus() : "PENDING");
        o.setPaymentStatus(dto.getPaymentStatus() != null ? dto.getPaymentStatus() : "UNPAID");
        o.setPaymentMethod(dto.getPaymentMethod());
        o.setSubtotal(dto.getSubtotal() != null ? dto.getSubtotal() : BigDecimal.ZERO);
        o.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        o.setDiscountNotes(dto.getDiscountNotes());
        o.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : BigDecimal.ZERO);
        o.setDepositAmount(dto.getDepositAmount());
        o.setDepositPaidDate(dto.getDepositPaidDate());
        o.setBalanceAmount(dto.getBalanceAmount());
        o.setBalancePaidDate(dto.getBalancePaidDate());
        o.setTrackingNumber(dto.getTrackingNumber());
        o.setShippedDate(dto.getShippedDate());
        o.setDeliveredDate(dto.getDeliveredDate());
        o.setRefundAmount(dto.getRefundAmount());
        o.setRefundDate(dto.getRefundDate());
        o.setRefundNotes(dto.getRefundNotes());
        o.setPaymentNotes(dto.getPaymentNotes());
        o.setNotes(dto.getNotes());
        return o;
    }

}
