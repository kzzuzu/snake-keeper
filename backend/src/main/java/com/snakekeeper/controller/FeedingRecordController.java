package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.CreateFeedingRecordRequest;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.service.FeedingRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.Valid;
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

    @Operation(summary = "查詢最近N筆餵食記錄", description = "預設回傳最近 10 筆")
    @GetMapping("/snake/{snakeId}/recent")
    public ApiResponse<List<FeedingRecordDTO>> getRecentFeedingRecords(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId,
            @Parameter(description = "筆數限制", example = "10") @RequestParam(defaultValue = "10") int limit) {
        log.info("API: 查詢蛇隻 ID={} 的最近 {} 筆餵食記錄", snakeId, limit);
        return ApiResponse.success(feedingRecordService.getRecentFeedingRecordsBySnakeId(snakeId, limit));
    }

    @Operation(summary = "查詢指定蛇隻的所有餵食記錄")
    @GetMapping("/snake/{snakeId}")
    public ApiResponse<List<FeedingRecordDTO>> getAllFeedingRecords(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long snakeId) {
        log.info("API: 查詢蛇隻 ID={} 的所有餵食記錄", snakeId);
        return ApiResponse.success(feedingRecordService.getAllFeedingRecordsBySnakeId(snakeId));
    }

    @Operation(summary = "建立餵食記錄", description = "新增餵食記錄並更新蛇隻的餵食日期")
    @PostMapping
    public ApiResponse<Void> createFeedingRecord(@Valid @RequestBody CreateFeedingRecordRequest request) {
        log.info("API: 建立餵食記錄，snakeId={}, result={}", request.getSnakeId(), request.getResult());
        feedingRecordService.createFeedingRecord(request);
        return ApiResponse.success("餵食記錄新增成功", null);
    }

    @Operation(summary = "查詢所有餵食記錄（分頁）", description = "查詢系統中所有蛇隻的餵食記錄")
    @GetMapping
    public ApiResponse<PageResponse<FeedingRecordDTO>> getAllRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("API: 查詢所有餵食記錄，page={}, size={}", page, size);
        return ApiResponse.success(feedingRecordService.getAllRecords(page, size));
    }

    @Operation(summary = "更新餵食記錄", description = "修改指定的餵食記錄")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateFeedingRecord(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody CreateFeedingRecordRequest request) {
        log.info("API: 更新餵食記錄，id={}", id);
        feedingRecordService.updateFeedingRecord(id, request);
        return ApiResponse.success("餵食記錄更新成功", null);
    }

    @Operation(summary = "刪除餵食記錄", description = "刪除指定的餵食記錄")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFeedingRecord(
            @Parameter(description = "記錄 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除餵食記錄，id={}", id);
        feedingRecordService.deleteFeedingRecord(id);
        return ApiResponse.success("餵食記錄已刪除", null);
    }

}
