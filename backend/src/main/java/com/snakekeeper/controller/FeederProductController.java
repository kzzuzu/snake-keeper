package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.FeederProductDTO;
import com.snakekeeper.repository.FeederProductJdbcRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 飼料品項 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/feeder-products")
@RequiredArgsConstructor
@Tag(name = "飼料品項", description = "飼料品項查詢")
public class FeederProductController {

    private final FeederProductJdbcRepository feederProductRepository;

    @Operation(summary = "查詢所有飼料品項")
    @GetMapping
    public ApiResponse<List<FeederProductDTO>> getAllFeederProducts() {
        log.info("API: 查詢所有飼料品項");
        return ApiResponse.success(feederProductRepository.findAll());
    }
}
