package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.SheddingRecordDTO;
import com.snakekeeper.service.SheddingRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/shedding-records")
@RequiredArgsConstructor
@Tag(name = "蛻皮記錄", description = "蛇隻蛻皮記錄 CRUD")
public class SheddingRecordController {

    private final SheddingRecordService sheddingRecordService;

    @Operation(summary = "查詢指定蛇隻的所有蛻皮記錄")
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<SheddingRecordDTO>> getBySnakeId(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的蛻皮記錄", snakeId);
        try {
            return ApiResponse.success(sheddingRecordService.getBySnakeId(snakeId));
        } catch (Exception e) {
            log.error("查詢蛻皮記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "新增蛻皮記錄")
    @PostMapping
    public ApiResponse<SheddingRecordDTO> create(@RequestBody SheddingRecordDTO dto) {
        log.info("API: 新增蛻皮記錄，蛇隻 ID={}", dto.getSnakeId());
        try {
            return ApiResponse.success(sheddingRecordService.create(dto));
        } catch (Exception e) {
            log.error("新增蛻皮記錄失敗", e);
            return ApiResponse.error("新增失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新蛻皮記錄")
    @PutMapping("/{id}")
    public ApiResponse<SheddingRecordDTO> update(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id,
            @RequestBody SheddingRecordDTO dto) {
        log.info("API: 更新蛻皮記錄 ID={}", id);
        try {
            return ApiResponse.success(sheddingRecordService.update(id, dto));
        } catch (Exception e) {
            log.error("更新蛻皮記錄失敗", e);
            return ApiResponse.error("更新失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "刪除蛻皮記錄")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除蛻皮記錄 ID={}", id);
        try {
            sheddingRecordService.delete(id);
            return ApiResponse.success(null);
        } catch (Exception e) {
            log.error("刪除蛻皮記錄失敗", e);
            return ApiResponse.error("刪除失敗: " + e.getMessage());
        }
    }

}
