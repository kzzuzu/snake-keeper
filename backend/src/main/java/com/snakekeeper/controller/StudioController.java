package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.StudioDTO;
import com.snakekeeper.service.StudioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工作室 API
 */
@Slf4j
@RestController
@RequestMapping("/api/studios")
@RequiredArgsConstructor
@Tag(name = "工作室", description = "工作室清單查詢")
public class StudioController {

    private final StudioService studioService;

    /**
     * 查詢所有工作室
     */
    @Operation(summary = "查詢所有工作室", description = "回傳可用的工作室清單，供蛇隻歸屬選擇")
    @GetMapping
    public ApiResponse<List<StudioDTO>> getAllStudios() {
        log.info("API: 查詢所有工作室");
        try {
            return ApiResponse.success(studioService.getAllStudios());
        } catch (Exception e) {
            log.error("查詢工作室失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

}

