package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.WeightRecordDTO;
import com.snakekeeper.service.WeightRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/weight-records")
@RequiredArgsConstructor
@Tag(name = "體重記錄", description = "蛇隻體重記錄 CRUD")
public class WeightRecordController {

    private final WeightRecordService weightRecordService;

    @Operation(summary = "查詢指定蛇隻的所有體重記錄")
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<WeightRecordDTO>> getBySnakeId(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的體重記錄", snakeId);
        try {
            return ApiResponse.success(weightRecordService.getBySnakeId(snakeId));
        } catch (Exception e) {
            log.error("查詢體重記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "新增體重記錄")
    @PostMapping
    public ApiResponse<WeightRecordDTO> create(@RequestBody WeightRecordDTO dto) {
        log.info("API: 新增體重記錄，蛇隻 ID={}", dto.getSnakeId());
        try {
            return ApiResponse.success(weightRecordService.create(dto));
        } catch (Exception e) {
            log.error("新增體重記錄失敗", e);
            return ApiResponse.error("新增失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新體重記錄")
    @PutMapping("/{id}")
    public ApiResponse<WeightRecordDTO> update(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id,
            @RequestBody WeightRecordDTO dto) {
        log.info("API: 更新體重記錄 ID={}", id);
        try {
            return ApiResponse.success(weightRecordService.update(id, dto));
        } catch (Exception e) {
            log.error("更新體重記錄失敗", e);
            return ApiResponse.error("更新失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "刪除體重記錄")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除體重記錄 ID={}", id);
        try {
            weightRecordService.delete(id);
            return ApiResponse.success(null);
        } catch (Exception e) {
            log.error("刪除體重記錄失敗", e);
            return ApiResponse.error("刪除失敗: " + e.getMessage());
        }
    }

}
