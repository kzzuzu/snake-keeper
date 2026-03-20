package com.snakekeeper.service;

import com.snakekeeper.dto.CreateFeedingRecordRequest;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.entity.FeedingRecord;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.repository.FeederProductJdbcRepository;
import com.snakekeeper.repository.FeedingRecordJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final FeederProductJdbcRepository feederProductRepository;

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

    /**
     * 建立餵食記錄
     */
    @CacheEvict(value = "snakes", allEntries = true)
    @Transactional
    public void createFeedingRecord(CreateFeedingRecordRequest request) {
        if (request.getSnakeId() == null) throw new BusinessException("snakeId 不能為空");
        if (request.getFedDate() == null)  throw new BusinessException("fedDate 不能為空");
        if (request.getResult() == null)   throw new BusinessException("result 不能為空");

        String result = request.getResult().toUpperCase();
        boolean ate = "ATE".equals(result);

        if (ate && (request.getItems() == null || request.getItems().isEmpty())) {
            throw new BusinessException("結果為 ATE 時，飼料明細不能為空");
        }

        // 1. 插入主記錄
        Long recordId = feedingRecordRepository.saveFeedingRecord(
            request.getSnakeId(), request.getFedDate(), result, request.getNotes()
        );
        log.info("新增餵食記錄，ID: {}, snakeId: {}", recordId, request.getSnakeId());

        // 2. 插入明細（只有 ATE 才有飼料）
        if (ate && request.getItems() != null) {
            for (CreateFeedingRecordRequest.FoodItem item : request.getItems()) {
                BigDecimal unitPrice = feederProductRepository.findUnitPriceById(item.getFeederProductId());
                feedingRecordRepository.saveFeedingRecordItem(recordId, item.getFeederProductId(), item.getQuantity(), unitPrice);
            }
        }

        // 3. 更新蛇隻餵食日期
        //    last_fed_date 只在 ATE 時更新
        //    next_feed_date 只要有傳就更新
        feedingRecordRepository.updateSnakeFeedDates(
            request.getSnakeId(),
            ate ? request.getFedDate() : null,
            request.getNextFeedDate()
        );
    }

    /**
     * 查詢所有餵食記錄（分頁）
     */
    @Transactional(readOnly = true)
    public PageResponse<FeedingRecordDTO> getAllRecords(int page, int size) {
        log.info("查詢所有餵食記錄，page={}, size={}", page, size);
        int offset = page * size;
        List<FeedingRecordDTO> content = feedingRecordRepository.findPage(offset, size)
                .stream().map(this::convertToDTO).collect(Collectors.toList());
        long total = feedingRecordRepository.count();
        return new PageResponse<>(content, page, size, total);
    }

    /**
     * 更新餵食記錄
     */
    @CacheEvict(value = "snakes", allEntries = true)
    @Transactional
    public void updateFeedingRecord(Long id, CreateFeedingRecordRequest request) {
        if (id == null) throw new BusinessException("記錄 ID 不能為空");
        if (request.getFedDate() == null) throw new BusinessException("fedDate 不能為空");
        if (request.getResult() == null) throw new BusinessException("result 不能為空");

        log.info("更新餵食記錄，ID: {}", id);

        // 將中文或英文結果轉換為英文代碼
        String newResult = convertResultToEnglish(request.getResult());
        boolean isAte = "ATE".equals(newResult);

        // 更新主記錄
        feedingRecordRepository.updateFeedingRecord(
            id,
            request.getFedDate(),
            newResult,
            request.getNotes()
        );

        // 處理飼料明細
        if (isAte) {
            // 結果為「接受」：更新或新增飼料明細
            if (request.getItems() != null && !request.getItems().isEmpty()) {
                CreateFeedingRecordRequest.FoodItem item = request.getItems().get(0);
                if (item.getItemId() != null) {
                    // 已有明細，更新
                    BigDecimal unitPrice = feederProductRepository.findUnitPriceById(item.getFeederProductId());
                    feedingRecordRepository.updateFeedingRecordItem(
                        item.getItemId(),
                        item.getFeederProductId(),
                        item.getQuantity(),
                        unitPrice
                    );
                    log.info("更新飼料項目，itemId: {}, feederProductId: {}, quantity: {}",
                        item.getItemId(), item.getFeederProductId(), item.getQuantity());
                } else {
                    // 沒有明細，新增
                    BigDecimal unitPrice = feederProductRepository.findUnitPriceById(item.getFeederProductId());
                    feedingRecordRepository.saveFeedingRecordItem(
                        id,
                        item.getFeederProductId(),
                        item.getQuantity(),
                        unitPrice
                    );
                    log.info("新增飼料項目，feedingRecordId: {}, feederProductId: {}, quantity: {}",
                        id, item.getFeederProductId(), item.getQuantity());
                }
            }
        } else {
            // 結果改為「拒食」、「脫皮跳過」或「繁殖跳過」：刪除飼料明細
            if (request.getItems() != null && !request.getItems().isEmpty()) {
                CreateFeedingRecordRequest.FoodItem item = request.getItems().get(0);
                if (item.getItemId() != null) {
                    feedingRecordRepository.deleteFeedingRecordItem(item.getItemId());
                    log.info("刪除飼料項目，itemId: {}", item.getItemId());
                }
            }
        }

        log.info("餵食記錄更新成功，ID: {}", id);
    }

    /**
     * 刪除餵食記錄（軟刪除）
     */
    @CacheEvict(value = "snakes", allEntries = true)
    @Transactional
    public void deleteFeedingRecord(Long id) {
        if (id == null) throw new BusinessException("記錄 ID 不能為空");

        log.info("刪除餵食記錄，ID: {}", id);
        feedingRecordRepository.softDeleteById(id);
        log.info("餵食記錄已刪除，ID: {}", id);
    }

    private FeedingRecordDTO convertToDTO(FeedingRecord record) {
        FeedingRecordDTO dto = new FeedingRecordDTO();
        dto.setId(record.getId());
        dto.setFeedingRecordItemId(record.getFeedingRecordItemId());
        dto.setFeederProductId(record.getFeederProductId());
        dto.setSnakeCode(record.getSnakeCode());
        dto.setGender(record.getGender());
        dto.setGenderLabel(convertGenderLabel(record.getGender()));  // 添加性別標籤
        dto.setSpecies(record.getSpecies());
        dto.setMorph(record.getMorph());
        dto.setGrowthStage(record.getGrowthStage());
        dto.setGrowthStageLabel(convertGrowthStageLabel(record.getGrowthStage()));  // 添加階段標籤
        dto.setFedDate(record.getFedDate());
        dto.setFoodType(record.getFoodType());
        dto.setQuantity(record.getQuantity());
        dto.setCost(record.getCost());
        dto.setResult(convertResultToChinese(record.getResult()));  // 轉換為中文
        dto.setNotes(record.getNotes());
        return dto;
    }

    /**
     * 性別轉換
     */
    private String convertGenderLabel(String gender) {
        if (gender == null) return "";
        switch (gender) {
            case "M": return "公";
            case "F": return "母";
            default: return gender;
        }
    }

    /**
     * 生長階段轉換
     */
    private String convertGrowthStageLabel(String growthStage) {
        if (growthStage == null) return "";
        switch (growthStage) {
            case "JUVENILE": return "幼體";
            case "SUB_ADULT": return "亞成";
            case "ADULT": return "成體";
            case "BREEDER": return "繁殖";
            default: return growthStage;
        }
    }

    /**
     * 將英文結果代碼轉換為中文
     */
    private String convertResultToChinese(String result) {
        if (result == null) return "";
        switch (result.toUpperCase()) {
            case "ATE":
                return "接受";
            case "REFUSED":
                return "拒食";
            case "SKIPPED_SHEDDING":
                return "脫皮跳過";
            case "SKIPPED_BREEDING":
                return "繁殖跳過";
            default:
                return result;
        }
    }

    /**
     * 將中文或英文結果轉換為英文代碼
     */
    private String convertResultToEnglish(String result) {
        if (result == null) return "";
        switch (result) {
            case "接受":
                return "ATE";
            case "拒食":
                return "REFUSED";
            case "脫皮跳過":
                return "SKIPPED_SHEDDING";
            case "繁殖跳過":
                return "SKIPPED_BREEDING";
            case "ATE":
            case "REFUSED":
            case "SKIPPED_SHEDDING":
            case "SKIPPED_BREEDING":
                return result.toUpperCase();
            default:
                // 如果都不匹配，嘗試轉大寫
                return result.toUpperCase();
        }
    }


}
