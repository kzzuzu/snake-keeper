package com.snakekeeper.service;

import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.entity.FeedingRecord;
import com.snakekeeper.repository.FeedingRecordJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 餵食記錄服務 (JDBC 版本)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedingRecordService {

    private final FeedingRecordJdbcRepository feedingRecordRepository;

    /**
     * 根據蛇隻 ID 查詢餵食記錄（最近N筆）
     */
    @Transactional(readOnly = true)
    public List<FeedingRecordDTO> getRecentFeedingRecordsBySnakeId(Long snakeId, int limit) {
        log.info("查詢蛇隻 ID={} 的最近 {} 筆餵食記錄", snakeId, limit);
        List<FeedingRecord> records = feedingRecordRepository.findRecentBySnakeId(snakeId, limit);
        log.info("查詢到 {} 筆餵食記錄", records.size());
        return records.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 根據蛇隻 ID 查詢所有餵食記錄
     */
    @Transactional(readOnly = true)
    public List<FeedingRecordDTO> getAllFeedingRecordsBySnakeId(Long snakeId) {
        log.info("查詢蛇隻 ID={} 的所有餵食記錄", snakeId);
        List<FeedingRecord> records = feedingRecordRepository.findAllBySnakeId(snakeId);
        log.info("查詢到 {} 筆餵食記錄", records.size());
        return records.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private FeedingRecordDTO convertToDTO(FeedingRecord record) {
        FeedingRecordDTO dto = new FeedingRecordDTO();
        BeanUtils.copyProperties(record, dto);
        // 將英文結果轉換為中文
        dto.setResult(convertResultToChinese(record.getResult()));
        return dto;
    }

    /**
     * 將英文結果轉換為中文
     */
    private String convertResultToChinese(String result) {
        if (result == null) {
            return "";
        }
        switch (result.toUpperCase()) {
            case "ATE":
                return "吃";
            case "REFUSED":
                return "拒吃";
            case "SKIPPED_SHEDDING":
                return "脫皮跳過";
            case "SKIPPED_BREEDING":
                return "繁殖跳過";
            default:
                return result;
        }
    }

}
