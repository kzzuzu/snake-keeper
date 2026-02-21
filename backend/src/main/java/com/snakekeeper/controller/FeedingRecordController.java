package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.service.FeedingRecordService;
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
public class FeedingRecordController {

    private final FeedingRecordService feedingRecordService;

    /**
     * 根據蛇隻 ID 查詢餵食記錄（最近N筆）
     * GET /api/feeding-records/snake/{snakeId}/recent?limit=10
     */
    @GetMapping("/snake/{snakeId}/recent")
    public ApiResponse<List<FeedingRecordDTO>> getRecentFeedingRecords(
            @PathVariable Long snakeId,
            @RequestParam(defaultValue = "10") int limit) {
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
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<FeedingRecordDTO>> getAllFeedingRecords(@PathVariable Long snakeId) {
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
