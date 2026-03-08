package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.MonthlyFinanceDTO;
import com.snakekeeper.dto.SnakeProfitLossDTO;
import com.snakekeeper.dto.YearlyFinanceDTO;
import com.snakekeeper.service.FinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
@Tag(name = "財務報表", description = "月度、年度財務統計及單蛇損益")
public class FinanceController {

    private final FinanceService financeService;

    @Operation(summary = "月度財務報表")
    @GetMapping("/monthly")
    public ApiResponse<MonthlyFinanceDTO> getMonthly(
            @RequestParam String month) {
        log.info("API: 月度財務報表，month={}", month);
        return ApiResponse.success(financeService.getMonthlyFinance(month));
    }

    @Operation(summary = "年度財務報表")
    @GetMapping("/yearly")
    public ApiResponse<YearlyFinanceDTO> getYearly(
            @RequestParam String year) {
        log.info("API: 年度財務報表，year={}", year);
        return ApiResponse.success(financeService.getYearlyFinance(year));
    }

    @Operation(summary = "單蛇損益報表")
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<SnakeProfitLossDTO> getSnakeProfitLoss(
            @PathVariable Long snakeId) {
        log.info("API: 單蛇損益，snakeId={}", snakeId);
        return ApiResponse.success(financeService.getSnakeProfitLoss(snakeId));
    }
}
