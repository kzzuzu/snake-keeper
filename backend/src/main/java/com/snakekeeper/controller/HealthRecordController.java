package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.service.HealthRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
        try {
            return ApiResponse.success(healthRecordService.getBySnakeId(snakeId));
        } catch (Exception e) {
            log.error("查詢健康記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "新增健康記錄")
    @PostMapping
    public ApiResponse<HealthRecordDTO> create(@RequestBody HealthRecordDTO dto) {
        log.info("API: 新增健康記錄，蛇隻 ID={}", dto.getSnakeId());
        try {
            return ApiResponse.success(healthRecordService.create(dto));
        } catch (Exception e) {
            log.error("新增健康記錄失敗", e);
            return ApiResponse.error("新增失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新健康記錄")
    @PutMapping("/{id}")
    public ApiResponse<HealthRecordDTO> update(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id,
            @RequestBody HealthRecordDTO dto) {
        log.info("API: 更新健康記錄 ID={}", id);
        try {
            return ApiResponse.success(healthRecordService.update(id, dto));
        } catch (Exception e) {
            log.error("更新健康記錄失敗", e);
            return ApiResponse.error("更新失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "刪除健康記錄")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除健康記錄 ID={}", id);
        try {
            healthRecordService.delete(id);
            return ApiResponse.success(null);
        } catch (Exception e) {
            log.error("刪除健康記錄失敗", e);
            return ApiResponse.error("刪除失敗: " + e.getMessage());
        }
    }

}
