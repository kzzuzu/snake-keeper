package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.service.HealthRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/health-records")
@RequiredArgsConstructor
@Tag(name = "健康記錄", description = "蛇隻健康記錄 CRUD")
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    @Operation(summary = "查詢指定蛇隻的所有健康記錄")
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<HealthRecordDTO>> getBySnakeId(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的健康記錄", snakeId);
        return ApiResponse.success(healthRecordService.getBySnakeId(snakeId));
    }

    @Operation(summary = "新增健康記錄")
    @PostMapping
    public ApiResponse<HealthRecordDTO> create(@Valid @RequestBody HealthRecordDTO dto) {
        log.info("API: 新增健康記錄，蛇隻 ID={}", dto.getSnakeId());
        return ApiResponse.success(healthRecordService.create(dto));
    }

    @Operation(summary = "更新健康記錄")
    @PutMapping("/{id}")
    public ApiResponse<HealthRecordDTO> update(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody HealthRecordDTO dto) {
        log.info("API: 更新健康記錄 ID={}", id);
        return ApiResponse.success(healthRecordService.update(id, dto));
    }

    @Operation(summary = "刪除健康記錄")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除健康記錄 ID={}", id);
        healthRecordService.delete(id);
        return ApiResponse.success(null);
    }

}
