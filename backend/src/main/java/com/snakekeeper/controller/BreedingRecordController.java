package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.BreedingRecordDTO;
import com.snakekeeper.service.BreedingRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/breeding-records")
@RequiredArgsConstructor
@Tag(name = "交配紀錄", description = "交配紀錄 CRUD")
public class BreedingRecordController {

    private final BreedingRecordService breedingRecordService;

    @Operation(summary = "查詢所有交配紀錄")
    @GetMapping
    public ApiResponse<List<BreedingRecordDTO>> getAll() {
        log.info("API: 查詢所有交配紀錄");
        return ApiResponse.success(breedingRecordService.getAll());
    }

    @Operation(summary = "依母蛇 ID 查詢交配紀錄")
    @GetMapping("/by-female/{snakeId}")
    public ApiResponse<List<BreedingRecordDTO>> getByFemaleSnakeId(
            @Parameter(description = "母蛇 ID") @PathVariable Long snakeId) {
        log.info("API: 查詢母蛇 ID={} 的交配紀錄", snakeId);
        return ApiResponse.success(breedingRecordService.getByFemaleSnakeId(snakeId));
    }

    @Operation(summary = "新增交配紀錄")
    @PostMapping
    public ApiResponse<BreedingRecordDTO> create(@Valid @RequestBody BreedingRecordDTO dto) {
        log.info("API: 新增交配紀錄，公蛇 ID={}, 母蛇 ID={}", dto.getMaleSnakeId(), dto.getFemaleSnakeId());
        return ApiResponse.success(breedingRecordService.create(dto));
    }

    @Operation(summary = "更新交配紀錄")
    @PutMapping("/{id}")
    public ApiResponse<BreedingRecordDTO> update(
            @Parameter(description = "紀錄 ID") @PathVariable Long id,
            @Valid @RequestBody BreedingRecordDTO dto) {
        log.info("API: 更新交配紀錄 ID={}", id);
        return ApiResponse.success(breedingRecordService.update(id, dto));
    }

    @Operation(summary = "刪除交配紀錄")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @Parameter(description = "紀錄 ID") @PathVariable Long id) {
        log.info("API: 刪除交配紀錄 ID={}", id);
        breedingRecordService.delete(id);
        return ApiResponse.success(null);
    }

}
