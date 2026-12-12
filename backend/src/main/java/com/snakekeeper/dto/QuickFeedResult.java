package com.snakekeeper.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批次快速記錄中，單一蛇隻的結果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "單一蛇隻的快速記錄結果")
public class QuickFeedResult {

    @Schema(description = "蛇隻 ID", example = "1")
    private Long snakeId;

    @Schema(description = "是否成功", example = "true")
    private boolean success;

    @Schema(description = "失敗原因（成功時為 null）", example = "尚無餵食記錄，請用「記錄」新增")
    private String message;
}
