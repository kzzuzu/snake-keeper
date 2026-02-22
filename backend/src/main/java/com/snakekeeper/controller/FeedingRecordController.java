package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.service.FeedingRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 餵食記錄 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/feeding-records")
@RequiredArgsConstructor
@Tag(name = "餵食記錄", description = "蛇隻餵食記錄查詢")
public class FeedingRecordController {

    private final FeedingRecordService feedingRecordService;

    /**
     * 根據蛇隻 ID 查詢餵食記錄（最近N筆）
     * GET /api/feeding-records/snake/{snakeId}/recent?limit=10
     */
    @Operation(summary = "查詢最近N筆餵食記錄", description = "預設回傳最近 10 筆")
    @GetMapping("/snake/{snakeId}/recent")
    public ApiResponse<List<FeedingRecordDTO>> getRecentFeedingRecords(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId,
            @Parameter(description = "筆數限制", example = "10") @RequestParam(defaultValue = "10") int limit) {
        log.info("API: 查詢蛇隻 ID={} 的最近 {} 筆餵食記錄", snakeId, limit);
        try {
            List<FeedingRecordDTO> records = feedingRecordService.getRecentFeedingRecordsBySnakeId(snakeId, limit);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("查詢餵食記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

    /**
     * 根據蛇隻 ID 查詢所有餵食記錄
     * GET /api/feeding-records/snake/{snakeId}
     */
    @Operation(summary = "查詢指定蛇隻的所有餵食記錄")
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<FeedingRecordDTO>> getAllFeedingRecords(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的所有餵食記錄", snakeId);
        try {
            List<FeedingRecordDTO> records = feedingRecordService.getAllFeedingRecordsBySnakeId(snakeId);
            return ApiResponse.success(records);
        } catch (Exception e) {
            log.error("查詢餵食記錄失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

}
