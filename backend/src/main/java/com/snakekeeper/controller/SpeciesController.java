package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.SpeciesDTO;
import com.snakekeeper.service.SpeciesService;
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
 * 品種 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/species")
@RequiredArgsConstructor
@Tag(name = "品種管理", description = "品種資料查詢")
public class SpeciesController {

    private final SpeciesService speciesService;

    @Operation(summary = "查詢所有品種")
    @GetMapping
    public ResponseEntity<ApiResponse<List<SpeciesDTO>>> getAllSpecies() {
        log.info("API: 查詢所有品種");
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(24, TimeUnit.HOURS))
                .body(ApiResponse.success(speciesService.getAllSpecies()));
    }

}
