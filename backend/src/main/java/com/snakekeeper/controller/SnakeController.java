package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.dto.SnakeDTO;
import com.snakekeeper.service.SnakeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 蛇隻管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/snakes")
@RequiredArgsConstructor
@Tag(name = "蛇隻管理", description = "蛇隻 CRUD 及查詢")
public class SnakeController {

    private final SnakeService snakeService;

    @Operation(summary = "查詢蛇隻列表（分頁）", description = "回傳分頁蛇隻清單")
    @GetMapping
    public ApiResponse<PageResponse<SnakeDTO>> getAllSnakes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("API: 查詢蛇隻列表，page={}, size={}", page, size);
        return ApiResponse.success(snakeService.getAllSnakes(page, size));
    }

    @Operation(summary = "查詢所有蛇隻代號", description = "包含已離場的蛇隻代號，供表單下拉選用")
    @GetMapping("/codes")
    public ApiResponse<List<String>> getAllCodes() {
        log.info("API: 查詢所有蛇隻代號（包含已刪除的）");
        return ApiResponse.success(snakeService.getAllCodes());
    }

    @Operation(summary = "根據 ID 查詢蛇隻")
    @GetMapping("/{id}")
    public ApiResponse<SnakeDTO> getSnakeById(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long id) {
        log.info("API: 根據 ID 查詢蛇隻: {}", id);
        return ApiResponse.success(snakeService.getSnakeById(id));
    }

    @Operation(summary = "根據代號查詢蛇隻")
    @GetMapping("/code/{code}")
    public ApiResponse<SnakeDTO> getSnakeByCode(
            @Parameter(description = "蛇隻代號", example = "BP001") @PathVariable String code) {
        log.info("API: 根據代號查詢蛇隻: {}", code);
        return ApiResponse.success(snakeService.getSnakeByCode(code));
    }

    @Operation(summary = "新增蛇隻")
    @PostMapping
    public ApiResponse<SnakeDTO> createSnake(@Valid @RequestBody SnakeDTO snakeDTO) {
        log.info("API: 新增蛇隻: {}", snakeDTO.getCode());
        return ApiResponse.success("新增成功", snakeService.createSnake(snakeDTO));
    }

    @Operation(summary = "更新蛇隻")
    @PutMapping("/{id}")
    public ApiResponse<SnakeDTO> updateSnake(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody SnakeDTO snakeDTO) {
        log.info("API: 更新蛇隻，ID: {}", id);
        return ApiResponse.success("更新成功", snakeService.updateSnake(id, snakeDTO));
    }

    @Operation(summary = "刪除蛇隻")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSnake(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除蛇隻，ID: {}", id);
        snakeService.deleteSnake(id);
        return ApiResponse.success("刪除成功", null);
    }
}
