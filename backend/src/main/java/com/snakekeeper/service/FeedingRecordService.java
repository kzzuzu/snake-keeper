package com.snakekeeper.service;

import com.snakekeeper.dto.CreateFeedingRecordRequest;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.dto.QuickFeedBatchRequest;
import com.snakekeeper.dto.QuickFeedResult;
import com.snakekeeper.dto.UpdateFeedingRecordRequest;
import com.snakekeeper.entity.FeedingRecord;
import com.snakekeeper.enums.FeedingResult;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.FeederProductJdbcRepository;
import com.snakekeeper.repository.FeedingRecordJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private final TransactionTemplate transactionTemplate;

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
        if (request.getNextFeedDate() != null && request.getNextFeedDate().isBefore(request.getFedDate())) {
            throw new BusinessException("下次餵食日期不能早於本次餵食日期");
        }

        String result = FeedingResult.from(request.getResult()).name();
        boolean ate = "ATE".equals(result);

        if (ate && (request.getItems() == null || request.getItems().isEmpty())) {
            throw new BusinessException("結果為 ATE 時，飼料明細不能為空");
        }

        // 補登判斷：本次日期早於目前的上次進食日期，就不更新下次餵食日期，避免日期往回拉
        LocalDate currentLastFed = feedingRecordRepository.findSnakeLastFedDate(request.getSnakeId());
        boolean backfill = currentLastFed != null && request.getFedDate().isBefore(currentLastFed);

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

        // 3. 上次進食日期：依記錄重算（取最晚的 ATE 日期），補登較早的記錄不會讓日期倒退
        if (ate) {
            feedingRecordRepository.recalculateSnakeLastFedDate(request.getSnakeId());
        }

        // 4. 下次餵食日期：有傳且不是補登才更新
        if (request.getNextFeedDate() != null) {
            if (backfill) {
                log.info("補登記錄（fedDate={} 早於上次進食日期 {}），不更新下次餵食日期", request.getFedDate(), currentLastFed);
            } else {
                feedingRecordRepository.updateSnakeNextFeedDate(request.getSnakeId(), request.getNextFeedDate());
            }
        }

        // 5. 餵食週期：回到品種預設，或與目前生效週期不同時存成自訂週期
        applyFeedIntervalChange(request.getSnakeId(), request.getFeedIntervalDays(), request.getResetFeedInterval());
    }

    /**
     * 快速記錄：今天、接受、照抄上一餐的飼料與數量，下次餵食日期＝今天＋生效週期
     */
    @CacheEvict(value = "snakes", allEntries = true)
    @Transactional
    public void quickFeed(Long snakeId) {
        FeedingRecordJdbcRepository.FeedIntervalInfo intervalInfo = feedingRecordRepository.findFeedIntervalInfo(snakeId);
        if (intervalInfo == null) throw new ResourceNotFoundException("找不到這隻蛇的資料");
        Integer interval = intervalInfo.effectiveDays();
        if (interval == null) throw new BusinessException("未設定餵食週期，無法快速記錄");

        List<CreateFeedingRecordRequest.FoodItem> items = feedingRecordRepository.findLatestAteItems(snakeId);
        if (items.isEmpty()) throw new BusinessException("尚無餵食記錄，請用「記錄」新增");

        LocalDate today = LocalDate.now();
        CreateFeedingRecordRequest request = new CreateFeedingRecordRequest();
        request.setSnakeId(snakeId);
        request.setFedDate(today);
        request.setResult(FeedingResult.ATE.name());
        request.setNextFeedDate(today.plusDays(interval));
        request.setItems(items);
        log.info("快速記錄，snakeId: {}, 飼料品項數: {}", snakeId, items.size());
        createFeedingRecord(request);
    }

    /**
     * 批次快速記錄：每隻蛇各自一個 transaction，能存的先存，失敗的回報原因（不影響其他蛇）。
     * 每隻蛇可在確認視窗調整週期：先套用週期調整，再以新週期計算下次餵食日期；記錄失敗時週期調整一併回滾。
     * 本方法刻意不加 @Transactional，否則各隻蛇會共用同一個 transaction，一隻失敗就整批回滾。
     */
    @CacheEvict(value = "snakes", allEntries = true)
    public List<QuickFeedResult> quickFeedBatch(List<QuickFeedBatchRequest.Item> items) {
        List<QuickFeedResult> results = new ArrayList<>();
        for (QuickFeedBatchRequest.Item item : items) {
            Long snakeId = item.getSnakeId();
            try {
                transactionTemplate.execute(status -> {
                    applyFeedIntervalChange(snakeId, item.getFeedIntervalDays(), item.getResetFeedInterval());
                    quickFeed(snakeId);
                    return null;
                });
                results.add(new QuickFeedResult(snakeId, true, null));
            } catch (BusinessException | ResourceNotFoundException e) {
                log.warn("批次快速記錄失敗，snakeId: {}，原因: {}", snakeId, e.getMessage());
                results.add(new QuickFeedResult(snakeId, false, e.getMessage()));
            } catch (RuntimeException e) {
                log.error("批次快速記錄發生非預期錯誤，snakeId: {}", snakeId, e);
                results.add(new QuickFeedResult(snakeId, false, "系統錯誤，請稍後再試"));
            }
        }
        long ok = results.stream().filter(QuickFeedResult::isSuccess).count();
        log.info("批次快速記錄完成，成功 {} 隻、失敗 {} 隻", ok, results.size() - ok);
        return results;
    }

    /**
     * 套用記錄視窗中的週期調整：reset 為 true 時清除自訂週期；
     * 否則等於品種預設就存空白，不等於就存成自訂週期（與目前相同則不動）
     */
    private void applyFeedIntervalChange(Long snakeId, Integer days, Boolean reset) {
        if (Boolean.TRUE.equals(reset)) {
            feedingRecordRepository.updateSnakeCustomFeedInterval(snakeId, null);
            log.info("蛇隻 ID={} 回到品種預設餵食週期", snakeId);
            return;
        }
        if (days == null) return;
        FeedingRecordJdbcRepository.FeedIntervalInfo info = feedingRecordRepository.findFeedIntervalInfo(snakeId);
        if (info == null) return;
        // 填的天數等於品種預設時視為「用品種預設」（存空白），之後換階段才會自動跟著變
        Integer newCustom = Objects.equals(days, info.defaultDays()) ? null : days;
        if (!Objects.equals(newCustom, info.customDays())) {
            feedingRecordRepository.updateSnakeCustomFeedInterval(snakeId, newCustom);
            log.info("蛇隻 ID={} 自訂餵食週期改為 {}", snakeId, newCustom != null ? newCustom + " 天" : "品種預設");
        }
    }

    /**
     * 依剩下的記錄重算下次餵食日期：最晚一筆接受／脫皮跳過／繁殖跳過的日期＋生效週期；
     * 沒有可當基準的記錄或沒有週期時維持原值
     */
    private void recalculateNextFeedDate(Long snakeId) {
        LocalDate base = feedingRecordRepository.findLatestScheduleBaseDate(snakeId);
        FeedingRecordJdbcRepository.FeedIntervalInfo info = feedingRecordRepository.findFeedIntervalInfo(snakeId);
        Integer interval = info != null ? info.effectiveDays() : null;
        if (base == null || interval == null) {
            log.info("蛇隻 ID={} 無基準日期或週期，下次餵食日期維持原值", snakeId);
            return;
        }
        LocalDate next = base.plusDays(interval);
        feedingRecordRepository.updateSnakeNextFeedDate(snakeId, next);
        log.info("蛇隻 ID={} 下次餵食日期重算為 {}", snakeId, next);
    }

    /**
     * 查詢所有餵食記錄（分頁）
     */
    @Transactional(readOnly = true)
    public PageResponse<FeedingRecordDTO> getAllRecords(int page, int size, String snakeCode) {
        String keyword = (snakeCode == null || snakeCode.isBlank()) ? null : snakeCode.trim();
        log.info("查詢所有餵食記錄，page={}, size={}, snakeCode={}", page, size, keyword);
        int offset = page * size;
        List<FeedingRecordDTO> content = feedingRecordRepository.findPage(offset, size, keyword)
                .stream().map(this::convertToDTO).collect(Collectors.toList());
        long total = feedingRecordRepository.count(keyword);
        return new PageResponse<>(content, page, size, total);
    }

    /**
     * 更新餵食記錄
     */
    @CacheEvict(value = "snakes", allEntries = true)
    @Transactional
    public void updateFeedingRecord(Long id, UpdateFeedingRecordRequest request) {
        if (id == null) throw new BusinessException("記錄 ID 不能為空");
        if (request.getFedDate() == null) throw new BusinessException("fedDate 不能為空");
        if (request.getResult() == null) throw new BusinessException("result 不能為空");

        FeedingRecordJdbcRepository.RecordInfo before = feedingRecordRepository.findRecordInfo(id);
        if (before == null) throw new ResourceNotFoundException("找不到餵食記錄，ID: " + id);
        Long snakeId = before.snakeId();
        Long latestBefore = feedingRecordRepository.findLatestRecordId(snakeId);

        log.info("更新餵食記錄，ID: {}", id);

        // 將中文或英文結果轉換為英文代碼
        String newResult = FeedingResult.from(request.getResult()).name();
        boolean isAte = "ATE".equals(newResult);

        if (isAte && (request.getItems() == null || request.getItems().isEmpty())) {
            throw new BusinessException("結果為 ATE 時，飼料明細不能為空");
        }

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
                    int affected = feedingRecordRepository.updateFeedingRecordItem(
                        id,
                        item.getItemId(),
                        item.getFeederProductId(),
                        item.getQuantity(),
                        unitPrice
                    );
                    if (affected == 0) {
                        throw new BusinessException("飼料明細不屬於這筆餵食記錄，itemId: " + item.getItemId());
                    }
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
            // 結果改為「拒食」、「脫皮跳過」或「繁殖跳過」：刪除所有飼料明細
            feedingRecordRepository.deleteFeedingRecordItemsByRecordId(id);
            log.info("刪除餵食記錄 ID={} 的所有飼料明細", id);
        }

        // 日期或結果可能有變動，依記錄重算上次進食日期
        feedingRecordRepository.recalculateSnakeLastFedDate(snakeId);

        // 改了日期或結果，且這筆在修改前或修改後是「最後一筆」時，重算下次餵食日期
        boolean dateOrResultChanged = !before.fedDate().equals(request.getFedDate()) || !before.result().equals(newResult);
        if (dateOrResultChanged) {
            Long latestAfter = feedingRecordRepository.findLatestRecordId(snakeId);
            if (id.equals(latestBefore) || id.equals(latestAfter)) {
                recalculateNextFeedDate(snakeId);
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

        FeedingRecordJdbcRepository.RecordInfo before = feedingRecordRepository.findRecordInfo(id);
        if (before == null) throw new ResourceNotFoundException("找不到餵食記錄，ID: " + id);
        Long snakeId = before.snakeId();
        boolean wasLatest = id.equals(feedingRecordRepository.findLatestRecordId(snakeId));

        log.info("刪除餵食記錄，ID: {}", id);
        feedingRecordRepository.softDeleteById(id);

        // 刪掉的可能是最新一筆 ATE，依記錄重算上次進食日期
        feedingRecordRepository.recalculateSnakeLastFedDate(snakeId);

        // 刪掉的是最後一筆時，依剩下的記錄重算下次餵食日期
        if (wasLatest) {
            recalculateNextFeedDate(snakeId);
        }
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
        dto.setResult(FeedingResult.labelOf(record.getResult()));  // 轉換為中文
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

}
