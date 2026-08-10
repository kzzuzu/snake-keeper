package com.snakekeeper.service;

import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.OrderItemDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.entity.Order;
import com.snakekeeper.entity.OrderItem;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.CustomerJdbcRepository;
import com.snakekeeper.repository.OrderItemJdbcRepository;
import com.snakekeeper.repository.OrderJdbcRepository;
import com.snakekeeper.repository.SnakeJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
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

    private static final java.util.Set<String> VALID_DELIVERY_METHODS = java.util.Set.of("KURONEKO", "AIR", "PICKUP", "PERSONAL");
    private static final java.util.Set<String> VALID_ORDER_STATUSES = java.util.Set.of("PENDING", "CONFIRMED", "SHIPPED", "COMPLETED", "CANCELLED");
    private static final java.util.Set<String> VALID_PAYMENT_STATUSES = java.util.Set.of("UNPAID", "DEPOSIT_PAID", "FULLY_PAID", "REFUNDED");
    private static final java.util.Set<String> VALID_PAYMENT_METHODS = java.util.Set.of("BANK_TRANSFER", "CASH", "CREDIT_CARD", "MOBILE_PAYMENT");
    private static final java.util.Set<String> VALID_REFUND_DIRECTIONS = java.util.Set.of("TO_CUSTOMER", "FROM_CUSTOMER");

    /**
     * 查詢所有訂單（分頁，不含品項，用於列表頁）
     */
    @Transactional(readOnly = true)
    public PageResponse<OrderDTO> getAllOrders(int page, int size, String orderStatus, Long customerId) {
        log.info("查詢所有訂單，page={}, size={}, orderStatus={}, customerId={}", page, size, orderStatus, customerId);
        int offset = page * size;
        List<OrderDTO> content = orderRepository.findPage(offset, size, orderStatus, customerId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        long total = orderRepository.count(orderStatus, customerId);
        return new PageResponse<>(content, page, size, total);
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
    @CacheEvict(value = "finance", allEntries = true)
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
     * 更新訂單（部分更新）- 保留作為通用方法
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public OrderDTO updateOrder(Long id, OrderDTO dto) {
        log.info("更新訂單 ID={}", id);
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));

        // 驗證客戶是否存在
        if (dto.getCustomerId() != null) {
            customerRepository.findById(dto.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("找不到客戶，ID: " + dto.getCustomerId()));
            existingOrder.setCustomerId(dto.getCustomerId());
        }

        // 只更新非 null 的欄位
        if (dto.getOrderDate() != null) existingOrder.setOrderDate(dto.getOrderDate());
        if (dto.getDeliveryMethod() != null) existingOrder.setDeliveryMethod(dto.getDeliveryMethod());
        if (dto.getOrderStatus() != null) existingOrder.setOrderStatus(dto.getOrderStatus());
        if (dto.getPaymentStatus() != null) existingOrder.setPaymentStatus(dto.getPaymentStatus());
        if (dto.getPaymentMethod() != null) existingOrder.setPaymentMethod(dto.getPaymentMethod());
        if (dto.getSubtotal() != null) existingOrder.setSubtotal(dto.getSubtotal());
        if (dto.getDiscountAmount() != null) existingOrder.setDiscountAmount(dto.getDiscountAmount());
        if (dto.getDiscountNotes() != null) existingOrder.setDiscountNotes(dto.getDiscountNotes());
        if (dto.getTotalAmount() != null) existingOrder.setTotalAmount(dto.getTotalAmount());
        if (dto.getDepositAmount() != null) existingOrder.setDepositAmount(dto.getDepositAmount());
        if (dto.getDepositPaidDate() != null) existingOrder.setDepositPaidDate(dto.getDepositPaidDate());
        if (dto.getBalanceAmount() != null) existingOrder.setBalanceAmount(dto.getBalanceAmount());
        if (dto.getBalancePaidDate() != null) existingOrder.setBalancePaidDate(dto.getBalancePaidDate());
        if (dto.getTrackingNumber() != null) existingOrder.setTrackingNumber(dto.getTrackingNumber());
        if (dto.getShippedDate() != null) existingOrder.setShippedDate(dto.getShippedDate());
        if (dto.getDeliveredDate() != null) existingOrder.setDeliveredDate(dto.getDeliveredDate());
        if (dto.getRefundAmount() != null) existingOrder.setRefundAmount(dto.getRefundAmount());
        if (dto.getRefundDirection() != null) existingOrder.setRefundDirection(dto.getRefundDirection());
        if (dto.getRefundDate() != null) existingOrder.setRefundDate(dto.getRefundDate());
        if (dto.getRefundNotes() != null) existingOrder.setRefundNotes(dto.getRefundNotes());
        if (dto.getPaymentNotes() != null) existingOrder.setPaymentNotes(dto.getPaymentNotes());
        if (dto.getNotes() != null) existingOrder.setNotes(dto.getNotes());

        orderRepository.save(existingOrder);
        return getOrderById(id);
    }

    /**
     * 更新訂單基本資訊
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public OrderDTO updateBasicInfo(Long id, OrderDTO dto) {
        log.info("更新訂單基本資訊 ID={}", id);
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));

        if (dto.getDeliveryMethod() != null && !VALID_DELIVERY_METHODS.contains(dto.getDeliveryMethod())) {
            throw new BusinessException("無效的配送方式: " + dto.getDeliveryMethod());
        }
        if (dto.getOrderStatus() != null && !VALID_ORDER_STATUSES.contains(dto.getOrderStatus())) {
            throw new BusinessException("無效的訂單狀態: " + dto.getOrderStatus());
        }

        if (dto.getOrderDate() != null) existingOrder.setOrderDate(dto.getOrderDate());
        if (dto.getDeliveryMethod() != null) existingOrder.setDeliveryMethod(dto.getDeliveryMethod());
        if (dto.getOrderStatus() != null) existingOrder.setOrderStatus(dto.getOrderStatus());
        if (dto.getNotes() != null) existingOrder.setNotes(dto.getNotes());

        orderRepository.save(existingOrder);
        return getOrderById(id);
    }

    /**
     * 更新訂單付款資訊
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public OrderDTO updatePaymentInfo(Long id, OrderDTO dto) {
        log.info("更新訂單付款資訊 ID={}", id);
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));

        if (dto.getDiscountAmount() != null && dto.getDiscountAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("整筆折扣不能為負數");
        }
        if (dto.getDepositAmount() != null && dto.getDepositAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("訂金金額不能為負數");
        }
        if (dto.getPaymentStatus() != null && !VALID_PAYMENT_STATUSES.contains(dto.getPaymentStatus())) {
            throw new BusinessException("無效的付款狀態: " + dto.getPaymentStatus());
        }
        if (dto.getPaymentMethod() != null && !VALID_PAYMENT_METHODS.contains(dto.getPaymentMethod())) {
            throw new BusinessException("無效的付款方式: " + dto.getPaymentMethod());
        }
        if (dto.getAccountLastFive() != null && !dto.getAccountLastFive().matches("^$|^\\d{5}$")) {
            throw new BusinessException("帳號末五碼需為 5 碼數字");
        }
        if (dto.getDepositPaidDate() != null && dto.getDepositPaidDate().isBefore(existingOrder.getOrderDate())) {
            throw new BusinessException("訂金付款日期不能早於訂單日期");
        }
        if (dto.getBalancePaidDate() != null && dto.getBalancePaidDate().isBefore(existingOrder.getOrderDate())) {
            throw new BusinessException("尾款付款日期不能早於訂單日期");
        }

        if (dto.getDepositAmount() != null) {
            BigDecimal activeItemsTotal = orderItemRepository.findByOrderId(id).stream()
                    .filter(i -> "ACTIVE".equals(i.getStatus()))
                    .map(OrderItem::getActualPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal effectiveDiscount = dto.getDiscountAmount() != null ? dto.getDiscountAmount()
                    : (existingOrder.getDiscountAmount() != null ? existingOrder.getDiscountAmount() : BigDecimal.ZERO);
            BigDecimal expectedTotal = activeItemsTotal.subtract(effectiveDiscount).max(BigDecimal.ZERO);
            if (dto.getDepositAmount().compareTo(expectedTotal) > 0) {
                throw new BusinessException("訂金金額不能超過總金額");
            }
        }

        if (dto.getPaymentStatus() != null) existingOrder.setPaymentStatus(dto.getPaymentStatus());
        if (dto.getPaymentMethod() != null) existingOrder.setPaymentMethod(dto.getPaymentMethod());
        if (dto.getDiscountAmount() != null) existingOrder.setDiscountAmount(dto.getDiscountAmount());
        if (dto.getDiscountNotes() != null) existingOrder.setDiscountNotes(dto.getDiscountNotes());
        if (dto.getDepositAmount() != null) existingOrder.setDepositAmount(dto.getDepositAmount());
        if (dto.getDepositPaidDate() != null) existingOrder.setDepositPaidDate(dto.getDepositPaidDate());
        if (dto.getBalancePaidDate() != null) existingOrder.setBalancePaidDate(dto.getBalancePaidDate());
        if (dto.getBank() != null) existingOrder.setBank(dto.getBank());
        if (dto.getAccountLastFive() != null) existingOrder.setAccountLastFive(dto.getAccountLastFive());
        if (dto.getPaymentNotes() != null) existingOrder.setPaymentNotes(dto.getPaymentNotes());

        orderRepository.save(existingOrder);
        recalculateTotals(id);
        return getOrderById(id);
    }

    /**
     * 更新訂單物流資訊
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public OrderDTO updateLogisticsInfo(Long id, OrderDTO dto) {
        log.info("更新訂單物流資訊 ID={}", id);
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));

        if (dto.getDeliveryMethod() != null && !VALID_DELIVERY_METHODS.contains(dto.getDeliveryMethod())) {
            throw new BusinessException("無效的配送方式: " + dto.getDeliveryMethod());
        }

        String effectiveDeliveryMethod = dto.getDeliveryMethod() != null
                ? dto.getDeliveryMethod() : existingOrder.getDeliveryMethod();
        String effectiveTrackingNumber = dto.getTrackingNumber() != null
                ? dto.getTrackingNumber() : existingOrder.getTrackingNumber();
        if ("KURONEKO".equals(effectiveDeliveryMethod) || "AIR".equals(effectiveDeliveryMethod)) {
            if (!StringUtils.hasText(effectiveTrackingNumber)) {
                throw new BusinessException("請輸入物流單號");
            }
            if ("KURONEKO".equals(effectiveDeliveryMethod) && !effectiveTrackingNumber.matches("^\\d{12}$")) {
                throw new BusinessException("黑貓物流單號需為 12 碼數字");
            }
        }
        if (dto.getDeliveredDate() != null) {
            LocalDate effectiveShippedDate = dto.getShippedDate() != null
                    ? dto.getShippedDate() : existingOrder.getShippedDate();
            if (effectiveShippedDate != null && dto.getDeliveredDate().isBefore(effectiveShippedDate)) {
                throw new BusinessException("送達日期不能早於出貨日期");
            }
        }

        if (dto.getDeliveryMethod() != null) existingOrder.setDeliveryMethod(dto.getDeliveryMethod());
        if (dto.getTrackingNumber() != null) existingOrder.setTrackingNumber(dto.getTrackingNumber());
        if (dto.getShippedDate() != null) existingOrder.setShippedDate(dto.getShippedDate());
        if (dto.getDeliveredDate() != null) existingOrder.setDeliveredDate(dto.getDeliveredDate());

        orderRepository.save(existingOrder);
        return getOrderById(id);
    }

    /**
     * 更新訂單退款資訊
     */
    @CacheEvict(value = "finance", allEntries = true)
    @Transactional
    public OrderDTO updateRefundInfo(Long id, OrderDTO dto) {
        log.info("更新訂單退款資訊 ID={}", id);
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));

        if (dto.getRefundAmount() != null && dto.getRefundAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("退款金額不能為負數");
        }
        if (dto.getRefundDirection() != null && !VALID_REFUND_DIRECTIONS.contains(dto.getRefundDirection())) {
            throw new BusinessException("無效的退款方向: " + dto.getRefundDirection());
        }
        BigDecimal effectiveRefundAmount = dto.getRefundAmount() != null
                ? dto.getRefundAmount() : existingOrder.getRefundAmount();
        LocalDate effectiveRefundDate = dto.getRefundDate() != null
                ? dto.getRefundDate() : existingOrder.getRefundDate();
        if (effectiveRefundAmount != null && effectiveRefundAmount.compareTo(BigDecimal.ZERO) > 0
                && effectiveRefundDate == null) {
            throw new BusinessException("有退款金額時請填寫退款日期");
        }

        if (dto.getRefundAmount() != null) existingOrder.setRefundAmount(dto.getRefundAmount());
        if (dto.getRefundDirection() != null) existingOrder.setRefundDirection(dto.getRefundDirection());
        if (dto.getRefundDate() != null) existingOrder.setRefundDate(dto.getRefundDate());
        if (dto.getRefundNotes() != null) existingOrder.setRefundNotes(dto.getRefundNotes());

        orderRepository.save(existingOrder);
        return getOrderById(id);
    }

    /**
     * 取消訂單，並依傳入的蛇隻狀態 map 更新蛇隻
     */
    @Caching(evict = {
        @CacheEvict(value = "finance", allEntries = true),
        @CacheEvict(value = "snakes",  allEntries = true)
    })
    @Transactional
    public void cancelOrder(Long id, Map<Long, String> snakeStatuses) {
        log.info("取消訂單 ID={}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));
        if ("CANCELLED".equals(order.getOrderStatus())) {
            throw new BusinessException("訂單已是取消狀態");
        }
        order.setOrderStatus("CANCELLED");
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setDepositAmount(BigDecimal.ZERO);
        order.setBalanceAmount(BigDecimal.ZERO);
        orderRepository.save(order);
        orderItemRepository.cancelActiveByOrderId(id);
        if (snakeStatuses != null) {
            snakeStatuses.forEach((snakeId, status) -> {
                snakeRepository.updateStatus(snakeId, status);
                snakeRepository.updateSalePrice(snakeId, null);
            });
        }
    }

    /**
     * 刪除訂單，僅允許刪除已取消（CANCELLED）狀態的訂單。
     * 若仍有殘留的 ACTIVE 品項，依傳入的蛇隻狀態 map 更新蛇隻（未指定者預設為 IN_STOCK）。
     *
     * @param id            訂單 ID
     * @param snakeStatuses 蛇隻 ID 到目標狀態的對應（可為 null）
     * @throws ResourceNotFoundException 找不到對應訂單時
     * @throws BusinessException         訂單狀態不為 CANCELLED 時
     */
    @Caching(evict = {
        @CacheEvict(value = "finance", allEntries = true),
        @CacheEvict(value = "snakes",  allEntries = true)
    })
    @Transactional
    public void deleteOrder(Long id, Map<Long, String> snakeStatuses) {
        log.info("刪除訂單 ID={}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + id));
        if (!"CANCELLED".equals(order.getOrderStatus())) {
            throw new BusinessException("只有已取消（CANCELLED）狀態的訂單才能刪除");
        }
        // 清理殘留 ACTIVE 品項：依傳入狀態更新蛇隻，否則預設 IN_STOCK
        List<OrderItem> activeItems = orderItemRepository.findByOrderId(id).stream()
                .filter(i -> "ACTIVE".equals(i.getStatus()))
                .toList();
        if (!activeItems.isEmpty()) {
            for (OrderItem item : activeItems) {
                String status = (snakeStatuses != null && snakeStatuses.containsKey(item.getSnakeId()))
                        ? snakeStatuses.get(item.getSnakeId())
                        : "IN_STOCK";
                snakeRepository.updateStatus(item.getSnakeId(), status);
                snakeRepository.updateSalePrice(item.getSnakeId(), null);
            }
            orderItemRepository.cancelActiveByOrderId(id);
            log.warn("訂單 ID={} 刪除時發現 {} 筆殘留 ACTIVE 品項，已清理", id, activeItems.size());
        }
        orderRepository.deleteById(id);
    }

    /**
     * 新增訂單品項，並重新計算訂單金額
     */
    @Caching(evict = {
        @CacheEvict(value = "finance", allEntries = true),
        @CacheEvict(value = "snakes",  allEntries = true)
    })
    @Transactional
    public OrderItemDTO addOrderItem(Long orderId, OrderItemDTO dto) {
        log.info("新增品項至訂單 ID={}", orderId);
        if (dto.getSnakeId() == null) {
            throw new BusinessException("蛇隻不得為空");
        }
        if (dto.getOriginalPrice() == null) {
            throw new BusinessException("原價不得為空");
        }
        if (dto.getActualPrice() == null) {
            throw new BusinessException("實際售價不得為空");
        }
        BigDecimal expectedActualPrice = dto.getOriginalPrice()
                .subtract(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO)
                .max(BigDecimal.ZERO);
        if (dto.getActualPrice().compareTo(expectedActualPrice) != 0) {
            throw new BusinessException("實際售價須等於原價減品項折扣（不可為負數）");
        }

        orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + orderId));

        Snake snake = snakeRepository.findById(dto.getSnakeId())
                .orElseThrow(() -> new ResourceNotFoundException("找不到蛇隻，ID: " + dto.getSnakeId()));
        if (!"IN_STOCK".equals(snake.getStatus())) {
            throw new BusinessException("蛇隻目前不在庫存中，無法加入訂單");
        }

        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setSnakeId(dto.getSnakeId());
        item.setOriginalPrice(dto.getOriginalPrice());
        item.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        item.setDiscountNotes(dto.getDiscountNotes());
        item.setActualPrice(dto.getActualPrice());

        OrderItem saved = orderItemRepository.save(item);
        snakeRepository.updateStatus(item.getSnakeId(), "SOLD");
        snakeRepository.updateSalePrice(item.getSnakeId(), item.getActualPrice());
        recalculateTotals(orderId);

        dto.setId(saved.getId());
        dto.setOrderId(orderId);
        dto.setStatus("ACTIVE");
        dto.setStatusLabel(itemStatusLabel("ACTIVE"));
        dto.setSnakeCode(snake.getCode());
        dto.setSnakeMorph(StringUtils.hasText(snake.getMorphEn()) ? snake.getMorphEn() : snake.getMorphZh());
        return dto;
    }

    /**
     * 刪除訂單品項，並重新計算訂單金額
     * ACTIVE 品項刪除時，蛇隻狀態改回 IN_STOCK
     */
    @Caching(evict = {
        @CacheEvict(value = "finance", allEntries = true),
        @CacheEvict(value = "snakes",  allEntries = true)
    })
    @Transactional
    public void deleteOrderItem(Long orderId, Long itemId) {
        log.info("刪除訂單品項 ID={} (訂單 ID={})", itemId, orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + orderId));
        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new BusinessException("只有待確認（PENDING）狀態的訂單才能刪除品項");
        }
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單品項，ID: " + itemId));
        if ("ACTIVE".equals(item.getStatus())) {
            snakeRepository.updateStatus(item.getSnakeId(), "IN_STOCK");
            snakeRepository.updateSalePrice(item.getSnakeId(), null);
        }
        orderItemRepository.deleteById(itemId);
        recalculateTotals(orderId);
    }

    private static final java.util.Set<String> VALID_RETURN_REASONS = java.util.Set.of("DEAD", "SICK", "OTHER");

    /**
     * 標記訂單品項為退貨，蛇隻狀態改回 IN_STOCK，並重新計算訂單金額
     * 退款付款狀態重設為 UNPAID，由使用者手動更新退款資訊
     */
    @Caching(evict = {
        @CacheEvict(value = "finance", allEntries = true),
        @CacheEvict(value = "snakes",  allEntries = true)
    })
    @Transactional
    public void returnOrderItem(Long orderId, Long itemId, String returnReason, String returnNotes) {
        if (returnReason == null || returnReason.isBlank()) {
            throw new BusinessException("退貨原因不能為空");
        }
        if (!VALID_RETURN_REASONS.contains(returnReason)) {
            throw new BusinessException("無效的退貨原因: " + returnReason + "，允許值為 DEAD / SICK / OTHER");
        }
        log.info("標記訂單品項退貨 ID={} (訂單 ID={})，原因: {}", itemId, orderId, returnReason);
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單品項，ID: " + itemId));
        orderItemRepository.returnById(itemId, returnReason, returnNotes);
        String snakeStatus = switch (returnReason) {
            case "DEAD" -> "DEAD";
            case "SICK" -> "SICK";
            default         -> "IN_STOCK";
        };
        snakeRepository.updateStatus(item.getSnakeId(), snakeStatus);
        snakeRepository.updateSalePrice(item.getSnakeId(), null);
        recalculateTotals(orderId);
        orderRepository.updatePaymentStatus(orderId, "UNPAID");
    }

    /**
     * 更新訂單品項價格資訊（蛇隻不可更改），並重新計算訂單金額
     */
    @Caching(evict = {
        @CacheEvict(value = "finance", allEntries = true),
        @CacheEvict(value = "snakes",  allEntries = true)
    })
    @Transactional
    public void updateOrderItem(Long orderId, Long itemId, OrderItemDTO dto) {
        log.info("更新訂單品項 ID={} (訂單 ID={})", itemId, orderId);
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單品項，ID: " + itemId));

        if (dto.getOriginalPrice() == null) {
            throw new BusinessException("原價不得為空");
        }
        if (dto.getActualPrice() == null) {
            throw new BusinessException("實際售價不得為空");
        }
        BigDecimal expectedActualPrice = dto.getOriginalPrice()
                .subtract(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO)
                .max(BigDecimal.ZERO);
        if (dto.getActualPrice().compareTo(expectedActualPrice) != 0) {
            throw new BusinessException("實際售價須等於原價減品項折扣（不可為負數）");
        }

        item.setOriginalPrice(dto.getOriginalPrice());
        item.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        item.setDiscountNotes(dto.getDiscountNotes());
        item.setActualPrice(dto.getActualPrice());
        orderItemRepository.save(item);
        snakeRepository.updateSalePrice(item.getSnakeId(), dto.getActualPrice());
        recalculateTotals(orderId);
    }

    /**
     * 重新計算訂單 subtotal 與 total_amount（只計算 ACTIVE 品項）。
     * 若已無 ACTIVE 品項且訂單尚未取消，自動將訂單狀態改為 CANCELLED。
     */
    private void recalculateTotals(Long orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        // 計算原價合計（所有 ACTIVE 品項的原價相加）
        BigDecimal subtotal = items.stream()
                .filter(i -> "ACTIVE".equals(i.getStatus()))
                .map(OrderItem::getOriginalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 計算實際售價合計（所有 ACTIVE 品項的實際售價相加）
        BigDecimal itemsTotal = items.stream()
                .filter(i -> "ACTIVE".equals(i.getStatus()))
                .map(OrderItem::getActualPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到訂單，ID: " + orderId));

        // 總金額 = 品項實際售價合計 - 整筆折扣
        BigDecimal discount = order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal total = itemsTotal.subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO;

        order.setSubtotal(subtotal);
        order.setTotalAmount(total);

        BigDecimal deposit = order.getDepositAmount() != null ? order.getDepositAmount() : BigDecimal.ZERO;
        BigDecimal balance = total.subtract(deposit);
        if (balance.compareTo(BigDecimal.ZERO) < 0) balance = BigDecimal.ZERO;
        order.setBalanceAmount(balance);

        // 無 ACTIVE 品項時自動取消訂單
        boolean hasActiveItem = items.stream().anyMatch(i -> "ACTIVE".equals(i.getStatus()));
        if (!hasActiveItem && !"CANCELLED".equals(order.getOrderStatus())) {
            order.setOrderStatus("CANCELLED");
            log.info("訂單 ID={} 已無有效品項，自動取消", orderId);
        }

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
     * 訂單狀態代碼轉中文
     */
    private String orderStatusLabel(String status) {
        if (status == null) return null;
        return switch (status) {
            case "PENDING"   -> "待確認";
            case "CONFIRMED" -> "已確認";
            case "SHIPPED"   -> "已出貨";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default          -> status;
        };
    }

    /**
     * 付款狀態代碼轉中文
     */
    private String paymentStatusLabel(String status) {
        if (status == null) return null;
        return switch (status) {
            case "UNPAID"        -> "未付款";
            case "DEPOSIT_PAID"  -> "訂金已付";
            case "FULLY_PAID"    -> "全額已付";
            case "REFUNDED"      -> "已退款";
            default              -> status;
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
            case "DEAD" -> "死亡";
            case "SICK" -> "生病";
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
        dto.setOrderStatusLabel(orderStatusLabel(o.getOrderStatus()));
        dto.setPaymentStatus(o.getPaymentStatus());
        dto.setPaymentStatusLabel(paymentStatusLabel(o.getPaymentStatus()));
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
        dto.setRefundDirection(o.getRefundDirection());
        dto.setRefundDirectionLabel(toRefundDirectionLabel(o.getRefundDirection()));
        dto.setRefundDate(o.getRefundDate());
        dto.setRefundNotes(o.getRefundNotes());
        dto.setBank(o.getBank());
        dto.setAccountLastFive(o.getAccountLastFive());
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
        o.setRefundDirection(dto.getRefundDirection());
        o.setRefundDate(dto.getRefundDate());
        o.setRefundNotes(dto.getRefundNotes());
        o.setPaymentNotes(dto.getPaymentNotes());
        o.setNotes(dto.getNotes());
        return o;
    }

    private String toRefundDirectionLabel(String direction) {
        if (direction == null) return null;
        return switch (direction) {
            case "TO_CUSTOMER"   -> "退款給客戶";
            case "FROM_CUSTOMER" -> "客戶需補款";
            default              -> direction;
        };
    }

}
