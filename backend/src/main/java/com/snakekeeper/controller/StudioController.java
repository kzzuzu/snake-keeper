package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.StudioDTO;
import com.snakekeeper.service.StudioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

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

    @Operation(summary = "查詢所有工作室", description = "回傳可用的工作室清單，供蛇隻歸屬選擇")
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudioDTO>>> getAllStudios() {
        log.info("API: 查詢所有工作室");
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(24, TimeUnit.HOURS))
                .body(ApiResponse.success(studioService.getAllStudios()));
    }

}
