package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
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

    /**
     * 查詢所有蛇隻
     * GET /api/snakes
     */
    @Operation(summary = "查詢所有蛇隻", description = "回傳所有在庫蛇隻清單")
    @GetMapping
    public ApiResponse<List<SnakeDTO>> getAllSnakes() {
        log.info("API: 查詢所有蛇隻");
        try {
            List<SnakeDTO> snakes = snakeService.getAllSnakes();
            log.info("查詢到的蛇隻數量: {}", snakes.size());
            return ApiResponse.success(snakes);
        } catch (Exception e) {
            log.error("查詢所有蛇隻失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

    /**
     * 查詢所有蛇隻代號（包含已刪除的）
     * GET /api/snakes/codes
     */
    @Operation(summary = "查詢所有蛇隻代號", description = "包含已離場的蛇隻代號，供表單下拉選用")
    @GetMapping("/codes")
    public ApiResponse<List<String>> getAllCodes() {
        log.info("API: 查詢所有蛇隻代號（包含已刪除的）");
        try {
            List<String> codes = snakeService.getAllCodes();
            log.info("查詢到的代號數量: {}", codes.size());
            return ApiResponse.success(codes);
        } catch (Exception e) {
            log.error("查詢所有蛇隻代號失敗", e);
            return ApiResponse.error("查詢失敗: " + e.getMessage());
        }
    }

    /**
     * 根據 ID 查詢蛇隻
     * GET /api/snakes/{id}
     */
    @Operation(summary = "根據 ID 查詢蛇隻")
    @GetMapping("/{id}")
    public ApiResponse<SnakeDTO> getSnakeById(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long id) {
        log.info("API: 根據 ID 查詢蛇隻: {}", id);
        try {
            SnakeDTO snake = snakeService.getSnakeById(id);
            return ApiResponse.success(snake);
        } catch (RuntimeException e) {
            log.warn("查無此蛇隻，ID: {}", id);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根據蛇代號查詢
     * GET /api/snakes/code/{code}
     */
    @Operation(summary = "根據代號查詢蛇隻")
    @GetMapping("/code/{code}")
    public ApiResponse<SnakeDTO> getSnakeByCode(
            @Parameter(description = "蛇隻代號", example = "BP001") @PathVariable String code) {
        log.info("API: 根據代號查詢蛇隻: {}", code);
        try {
            SnakeDTO snake = snakeService.getSnakeByCode(code);
            return ApiResponse.success(snake);
        } catch (RuntimeException e) {
            log.warn("查無此蛇隻，代號: {}", code);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 新增蛇隻
     * POST /api/snakes
     */
    @Operation(summary = "新增蛇隻")
    @PostMapping
    public ApiResponse<SnakeDTO> createSnake(@Valid @RequestBody SnakeDTO snakeDTO) {
        log.info("API: 新增蛇隻: {}", snakeDTO.getCode());
        try {
            SnakeDTO created = snakeService.createSnake(snakeDTO);
            return ApiResponse.success("新增成功", created);
        } catch (RuntimeException e) {
            log.error("新增蛇隻失敗: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新蛇隻
     * PUT /api/snakes/{id}
     */
    @Operation(summary = "更新蛇隻")
    @PutMapping("/{id}")
    public ApiResponse<SnakeDTO> updateSnake(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody SnakeDTO snakeDTO) {
        log.info("API: 更新蛇隻，ID: {}", id);
        try {
            SnakeDTO updated = snakeService.updateSnake(id, snakeDTO);
            return ApiResponse.success("更新成功", updated);
        } catch (RuntimeException e) {
            log.error("更新蛇隻失敗: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 刪除蛇隻
     * DELETE /api/snakes/{id}
     */
    @Operation(summary = "刪除蛇隻")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSnake(
            @Parameter(description = "蛇隻 ID", example = "1") @PathVariable Long id) {
        log.info("API: 刪除蛇隻，ID: {}", id);
        try {
            snakeService.deleteSnake(id);
            return ApiResponse.success("刪除成功", null);
        } catch (RuntimeException e) {
            log.error("刪除蛇隻失敗: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 搜尋蛇隻
     * GET /api/snakes/search?keyword=xxx
     */
    @Operation(summary = "搜尋蛇隻", description = "依代號、品種名稱、備註等關鍵字模糊搜尋")
    @GetMapping("/search")
    public ApiResponse<List<SnakeDTO>> searchSnakes(
            @Parameter(description = "搜尋關鍵字", example = "BP") @RequestParam String keyword) {
        log.info("API: 搜尋蛇隻，關鍵字: {}", keyword);
        try {
            List<SnakeDTO> snakes = snakeService.searchSnakes(keyword);
            return ApiResponse.success(snakes);
        } catch (Exception e) {
            log.error("搜尋蛇隻失敗", e);
            return ApiResponse.error("搜尋失敗: " + e.getMessage());
        }
    }
}
