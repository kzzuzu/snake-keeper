package com.snakekeeper.enums;

import com.snakekeeper.exception.BusinessException;

/**
 * 餵食結果（對應 feeding_records.result 的 ENUM 值）
 */
public enum FeedingResult {

    ATE("接受"),
    REFUSED("拒食"),
    SKIPPED_SHEDDING("脫皮跳過"),
    SKIPPED_BREEDING("繁殖跳過");

    private final String label;

    FeedingResult(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 解析請求傳入的結果，接受英文代碼（不分大小寫）或中文名稱；比對不到就丟 BusinessException
     */
    public static FeedingResult from(String value) {
        if (value != null) {
            for (FeedingResult r : values()) {
                if (r.name().equalsIgnoreCase(value) || r.label.equals(value)) {
                    return r;
                }
            }
        }
        throw new BusinessException("餵食結果不正確：" + value);
    }

    /**
     * 英文代碼轉中文名稱（回傳給前端顯示用）；比對不到時原樣回傳，null 回傳空字串
     */
    public static String labelOf(String code) {
        if (code == null) return "";
        for (FeedingResult r : values()) {
            if (r.name().equalsIgnoreCase(code)) {
                return r.label;
            }
        }
        return code;
    }
}
