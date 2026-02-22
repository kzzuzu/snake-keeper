package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.service.HealthRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/health-records")
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<HealthRecordDTO>> getBySnakeId(@PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的健康記錄", snakeId);
        try {
            return ApiResponse.success(healthRecordService.getBySnakeId(snakeId));
        } catch (Exception e) {
            log.error("查詢健康記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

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

    @PutMapping("/{id}")
    public ApiResponse<HealthRecordDTO> update(@PathVariable Long id, @RequestBody HealthRecordDTO dto) {
        log.info("API: 更新健康記錄 ID={}", id);
        try {
            return ApiResponse.success(healthRecordService.update(id, dto));
        } catch (Exception e) {
            log.error("更新健康記錄失敗", e);
            return ApiResponse.error("更新失敗: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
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
