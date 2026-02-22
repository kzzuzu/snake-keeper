package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.SheddingRecordDTO;
import com.snakekeeper.service.SheddingRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/shedding-records")
@RequiredArgsConstructor
public class SheddingRecordController {

    private final SheddingRecordService sheddingRecordService;

    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<SheddingRecordDTO>> getBySnakeId(@PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的蛻皮記錄", snakeId);
        try {
            return ApiResponse.success(sheddingRecordService.getBySnakeId(snakeId));
        } catch (Exception e) {
            log.error("查詢蛻皮記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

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

    @PutMapping("/{id}")
    public ApiResponse<SheddingRecordDTO> update(@PathVariable Long id, @RequestBody SheddingRecordDTO dto) {
        log.info("API: 更新蛻皮記錄 ID={}", id);
        try {
            return ApiResponse.success(sheddingRecordService.update(id, dto));
        } catch (Exception e) {
            log.error("更新蛻皮記錄失敗", e);
            return ApiResponse.error("更新失敗: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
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
