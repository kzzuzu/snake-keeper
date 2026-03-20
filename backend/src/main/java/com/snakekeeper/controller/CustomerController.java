package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.CustomerDTO;
import com.snakekeeper.dto.OrderDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.service.CustomerService;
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

/**
 * 客戶管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "客戶管理", description = "客戶 CRUD 及查詢")
public class CustomerController {

    private final CustomerService customerService;
    private final OrderService orderService;

    @Operation(summary = "查詢客戶列表（分頁）", description = "回傳分頁客戶清單（已排除軟刪除）")
    @GetMapping
    public ApiResponse<PageResponse<CustomerDTO>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        log.info("API: 查詢客戶列表，page={}, size={}, keyword={}", page, size, keyword);
        return ApiResponse.success(customerService.getAllCustomers(page, size, keyword));
    }

    @Operation(summary = "根據 ID 查詢客戶")
    @GetMapping("/{id}")
    public ApiResponse<CustomerDTO> getCustomerById(
            @Parameter(description = "客戶 ID", example = "1") @PathVariable Long id) {
        log.info("API: 根據 ID 查詢客戶: {}", id);
        return ApiResponse.success(customerService.getCustomerById(id));
    }

    @Operation(summary = "新增客戶")
    @PostMapping
    public ApiResponse<CustomerDTO> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        log.info("API: 新增客戶: {}", customerDTO.getName());
        return ApiResponse.success("新增成功", customerService.createCustomer(customerDTO));
    }

    @Operation(summary = "更新客戶")
    @PutMapping("/{id}")
    public ApiResponse<CustomerDTO> updateCustomer(
            @Parameter(description = "客戶 ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody CustomerDTO customerDTO) {
        log.info("API: 更新客戶，ID: {}", id);
        return ApiResponse.success("更新成功", customerService.updateCustomer(id, customerDTO));
    }

    @Operation(summary = "查詢客戶的歷史訂單")
    @GetMapping("/{id}/orders")
    public ApiResponse<List<OrderDTO>> getOrdersByCustomerId(
            @Parameter(description = "客戶 ID") @PathVariable Long id) {
        log.info("API: 查詢客戶 ID={} 的歷史訂單", id);
        return ApiResponse.success(orderService.getOrdersByCustomerId(id));
    }

    @Operation(summary = "刪除客戶")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCustomer(
            @Parameter(description = "客戶 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除客戶，ID: {}", id);
        customerService.deleteCustomer(id);
        return ApiResponse.success("刪除成功", null);
    }
}
