package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.OrderItemDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 訂單管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "訂單管理", description = "訂單 CRUD 及品項管理")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "查詢訂單列表（分頁）", description = "回傳分頁訂單清單（不含品項）")
    @GetMapping
    public ApiResponse<PageResponse<OrderDTO>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("API: 查詢訂單列表，page={}, size={}", page, size);
        return ApiResponse.success(orderService.getAllOrders(page, size));
    }

    @Operation(summary = "查詢訂單詳情（含品項）")
    @GetMapping("/{id}")
    public ApiResponse<OrderDTO> getOrderById(
            @Parameter(description = "訂單 ID") @PathVariable Long id) {
        log.info("API: 查詢訂單 ID={}", id);
        return ApiResponse.success(orderService.getOrderById(id));
    }

    @Operation(summary = "新增訂單")
    @PostMapping
    public ApiResponse<OrderDTO> createOrder(@Valid @RequestBody OrderDTO dto) {
        log.info("API: 新增訂單，客戶 ID: {}", dto.getCustomerId());
        return ApiResponse.success("新增成功", orderService.createOrder(dto));
    }

    @Operation(summary = "更新訂單")
    @PutMapping("/{id}")
    public ApiResponse<OrderDTO> updateOrder(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @Valid @RequestBody OrderDTO dto) {
        log.info("API: 更新訂單，ID: {}", id);
        return ApiResponse.success("更新成功", orderService.updateOrder(id, dto));
    }

    @Operation(summary = "更新訂單基本資訊")
    @PutMapping("/{id}/basic")
    public ApiResponse<OrderDTO> updateBasicInfo(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @RequestBody OrderDTO dto) {
        log.info("API: 更新訂單基本資訊，ID: {}", id);
        return ApiResponse.success("更新成功", orderService.updateBasicInfo(id, dto));
    }

    @Operation(summary = "更新訂單付款資訊")
    @PutMapping("/{id}/payment")
    public ApiResponse<OrderDTO> updatePaymentInfo(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @RequestBody OrderDTO dto) {
        log.info("API: 更新訂單付款資訊，ID: {}", id);
        return ApiResponse.success("更新成功", orderService.updatePaymentInfo(id, dto));
    }

    @Operation(summary = "更新訂單物流資訊")
    @PutMapping("/{id}/logistics")
    public ApiResponse<OrderDTO> updateLogisticsInfo(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @RequestBody OrderDTO dto) {
        log.info("API: 更新訂單物流資訊，ID: {}", id);
        return ApiResponse.success("更新成功", orderService.updateLogisticsInfo(id, dto));
    }

    @Operation(summary = "更新訂單退款資訊")
    @PutMapping("/{id}/refund")
    public ApiResponse<OrderDTO> updateRefundInfo(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @RequestBody OrderDTO dto) {
        log.info("API: 更新訂單退款資訊，ID: {}", id);
        return ApiResponse.success("更新成功", orderService.updateRefundInfo(id, dto));
    }

    @Operation(summary = "刪除訂單", description = "僅限已取消訂單。若仍有有效品項，可傳入 {snakeId: newStatus} 指定蛇隻狀態，否則預設回到在庫")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteOrder(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @RequestBody(required = false) Map<Long, String> snakeStatuses) {
        log.info("API: 刪除訂單，ID: {}", id);
        orderService.deleteOrder(id, snakeStatuses);
        return ApiResponse.success("刪除成功", null);
    }

    @Operation(summary = "新增訂單品項")
    @PostMapping("/{orderId}/items")
    public ApiResponse<OrderItemDTO> addOrderItem(
            @Parameter(description = "訂單 ID") @PathVariable Long orderId,
            @RequestBody OrderItemDTO dto) {
        log.info("API: 新增品項至訂單 ID={}", orderId);
        return ApiResponse.success("新增成功", orderService.addOrderItem(orderId, dto));
    }

    @Operation(summary = "取消訂單並更新蛇隻狀態", description = "Request body 為 {snakeId: newStatus} 的 map，無品項時可傳空 {}")
    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancelOrder(
            @Parameter(description = "訂單 ID") @PathVariable Long id,
            @RequestBody Map<Long, String> snakeStatuses) {
        log.info("API: 取消訂單 ID={}", id);
        orderService.cancelOrder(id, snakeStatuses);
        return ApiResponse.success("訂單已取消", null);
    }

    @Operation(summary = "標記訂單品項退貨")
    @PostMapping("/{orderId}/items/{itemId}/return")
    public ApiResponse<Void> returnOrderItem(
            @Parameter(description = "訂單 ID") @PathVariable Long orderId,
            @Parameter(description = "品項 ID") @PathVariable Long itemId,
            @RequestBody OrderItemDTO dto) {
        log.info("API: 標記訂單品項退貨 ID={}，原因: {}", itemId, dto.getReturnReason());
        orderService.returnOrderItem(orderId, itemId, dto.getReturnReason(), dto.getReturnNotes());
        return ApiResponse.success("退貨成功", null);
    }

    @Operation(summary = "換貨")
    @PostMapping("/{orderId}/items/{itemId}/exchange")
    public ApiResponse<Void> exchangeOrderItem(
            @Parameter(description = "訂單 ID") @PathVariable Long orderId,
            @Parameter(description = "品項 ID") @PathVariable Long itemId,
            @RequestBody OrderItemDTO dto) {
        log.info("API: 換貨 品項 ID={}，新蛇 ID={}", itemId, dto.getSnakeId());
        orderService.exchangeOrderItem(orderId, itemId, dto);
        return ApiResponse.success("換貨成功", null);
    }

    @Operation(summary = "更新訂單品項")
    @PutMapping("/{orderId}/items/{itemId}")
    public ApiResponse<Void> updateOrderItem(
            @Parameter(description = "訂單 ID") @PathVariable Long orderId,
            @Parameter(description = "品項 ID") @PathVariable Long itemId,
            @RequestBody OrderItemDTO dto) {
        log.info("API: 更新訂單品項 ID={}", itemId);
        orderService.updateOrderItem(orderId, itemId, dto);
        return ApiResponse.success("更新成功", null);
    }

    @Operation(summary = "刪除訂單品項")
    @DeleteMapping("/{orderId}/items/{itemId}")
    public ApiResponse<Void> deleteOrderItem(
            @Parameter(description = "訂單 ID") @PathVariable Long orderId,
            @Parameter(description = "品項 ID") @PathVariable Long itemId) {
        log.info("API: 刪除訂單品項 ID={}", itemId);
        orderService.deleteOrderItem(orderId, itemId);
        return ApiResponse.success("刪除成功", null);
    }

}
