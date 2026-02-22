package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.WeightRecordDTO;
import com.snakekeeper.service.WeightRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/weight-records")
@RequiredArgsConstructor
public class WeightRecordController {

    private final WeightRecordService weightRecordService;

    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<WeightRecordDTO>> getBySnakeId(@PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的體重記錄", snakeId);
        try {
            return ApiResponse.success(weightRecordService.getBySnakeId(snakeId));
        } catch (Exception e) {
            log.error("查詢體重記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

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

    @PutMapping("/{id}")
    public ApiResponse<WeightRecordDTO> update(@PathVariable Long id, @RequestBody WeightRecordDTO dto) {
        log.info("API: 更新體重記錄 ID={}", id);
        try {
            return ApiResponse.success(weightRecordService.update(id, dto));
        } catch (Exception e) {
            log.error("更新體重記錄失敗", e);
            return ApiResponse.error("更新失敗: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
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
