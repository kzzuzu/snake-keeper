package com.snakekeeper.service;

import com.snakekeeper.dto.CreateFeedingRecordRequest;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.dto.QuickFeedBatchRequest;
import com.snakekeeper.dto.QuickFeedResult;
import com.snakekeeper.entity.FeedingRecord;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.repository.FeederProductJdbcRepository;
import com.snakekeeper.repository.FeedingRecordJdbcRepository;
import com.snakekeeper.repository.FeedingRecordJdbcRepository.FeedIntervalInfo;
import com.snakekeeper.repository.FeedingRecordJdbcRepository.RecordInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedingRecordServiceTest {

    @Mock
    private FeedingRecordJdbcRepository feedingRecordRepository;

    @Mock
    private FeederProductJdbcRepository feederProductRepository;

    @Mock
    private TransactionTemplate transactionTemplate;

    @InjectMocks
    private FeedingRecordService feedingRecordService;

    @Test
    void getRecentFeedingRecordsBySnakeId_shouldReturnConvertedDTOs() {
        FeedingRecord record = new FeedingRecord();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setFedDate(LocalDate.of(2024, 2, 10));
        record.setResult("ATE");
        when(feedingRecordRepository.findRecentBySnakeId(1L, 5)).thenReturn(List.of(record));

        List<FeedingRecordDTO> result = feedingRecordService.getRecentFeedingRecordsBySnakeId(1L, 5);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getResult()).isEqualTo("接受");
    }

    @Test
    void getAllFeedingRecordsBySnakeId_shouldReturnConvertedDTOs() {
        FeedingRecord r1 = new FeedingRecord();
        r1.setId(1L);
        r1.setResult("REFUSED");
        FeedingRecord r2 = new FeedingRecord();
        r2.setId(2L);
        r2.setResult("SKIPPED_SHEDDING");
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of(r1, r2));

        List<FeedingRecordDTO> result = feedingRecordService.getAllFeedingRecordsBySnakeId(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getResult()).isEqualTo("拒食");
        assertThat(result.get(1).getResult()).isEqualTo("脫皮跳過");
    }

    @Test
    void getAllFeedingRecordsBySnakeId_shouldConvertBreedingSkip() {
        FeedingRecord record = new FeedingRecord();
        record.setId(1L);
        record.setResult("SKIPPED_BREEDING");
        when(feedingRecordRepository.findAllBySnakeId(2L)).thenReturn(List.of(record));

        List<FeedingRecordDTO> result = feedingRecordService.getAllFeedingRecordsBySnakeId(2L);

        assertThat(result.get(0).getResult()).isEqualTo("繁殖跳過");
    }

    @Test
    void getRecentFeedingRecordsBySnakeId_whenNoRecords_shouldReturnEmpty() {
        when(feedingRecordRepository.findRecentBySnakeId(99L, 10)).thenReturn(List.of());

        List<FeedingRecordDTO> result = feedingRecordService.getRecentFeedingRecordsBySnakeId(99L, 10);

        assertThat(result).isEmpty();
    }

    @Test
    void createFeedingRecord_whenNextFeedDateBeforeFedDate_shouldThrow() {
        CreateFeedingRecordRequest request = new CreateFeedingRecordRequest();
        request.setSnakeId(1L);
        request.setFedDate(LocalDate.of(2026, 3, 10));
        request.setResult("REFUSED");
        request.setNextFeedDate(LocalDate.of(2026, 3, 5)); // 早於 fedDate

        assertThatThrownBy(() -> feedingRecordService.createFeedingRecord(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("下次餵食日期不能早於本次餵食日期");

        verify(feedingRecordRepository, never()).saveFeedingRecord(
                anyLong(), any(LocalDate.class), anyString(), any());
    }

    @Test
    void getAllFeedingRecordsBySnakeId_whenUnknownResult_shouldReturnAsIs() {
        FeedingRecord record = new FeedingRecord();
        record.setId(1L);
        record.setResult("UNKNOWN_VALUE");
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of(record));

        List<FeedingRecordDTO> result = feedingRecordService.getAllFeedingRecordsBySnakeId(1L);

        assertThat(result.get(0).getResult()).isEqualTo("UNKNOWN_VALUE");
    }

    // ── 餵食週期調整 ─────────────────────────────────────

    private CreateFeedingRecordRequest refusedRequest() {
        CreateFeedingRecordRequest request = new CreateFeedingRecordRequest();
        request.setSnakeId(1L);
        request.setFedDate(LocalDate.of(2026, 12, 12));
        request.setResult("REFUSED");
        return request;
    }

    @Test
    void createFeedingRecord_whenIntervalDiffersFromEffective_shouldSaveAsCustom() {
        CreateFeedingRecordRequest request = refusedRequest();
        request.setFeedIntervalDays(10);
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(null, 7));

        feedingRecordService.createFeedingRecord(request);

        verify(feedingRecordRepository).updateSnakeCustomFeedInterval(1L, 10);
    }

    @Test
    void createFeedingRecord_whenIntervalUnchanged_shouldNotSaveCustom() {
        CreateFeedingRecordRequest request = refusedRequest();
        request.setFeedIntervalDays(7);
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(null, 7));

        feedingRecordService.createFeedingRecord(request);

        verify(feedingRecordRepository, never()).updateSnakeCustomFeedInterval(anyLong(), any());
    }

    @Test
    void createFeedingRecord_whenIntervalEqualsDefault_shouldClearCustom() {
        CreateFeedingRecordRequest request = refusedRequest();
        request.setFeedIntervalDays(7);
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(10, 7));

        feedingRecordService.createFeedingRecord(request);

        verify(feedingRecordRepository).updateSnakeCustomFeedInterval(eq(1L), isNull());
    }

    @Test
    void createFeedingRecord_whenResetFeedInterval_shouldClearCustom() {
        CreateFeedingRecordRequest request = refusedRequest();
        request.setFeedIntervalDays(7);
        request.setResetFeedInterval(true);

        feedingRecordService.createFeedingRecord(request);

        verify(feedingRecordRepository).updateSnakeCustomFeedInterval(eq(1L), isNull());
    }

    // ── 快速記錄 ─────────────────────────────────────────

    @Test
    void quickFeed_whenNoInterval_shouldThrow() {
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(null, null));

        assertThatThrownBy(() -> feedingRecordService.quickFeed(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("未設定餵食週期");
    }

    @Test
    void quickFeed_whenNoPreviousMeal_shouldThrow() {
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(null, 7));
        when(feedingRecordRepository.findLatestAteItems(1L)).thenReturn(List.of());

        assertThatThrownBy(() -> feedingRecordService.quickFeed(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("尚無餵食記錄");
    }

    @Test
    void quickFeed_shouldCopyLastMealAndScheduleNextByInterval() {
        CreateFeedingRecordRequest.FoodItem item = new CreateFeedingRecordRequest.FoodItem();
        item.setFeederProductId(2);
        item.setQuantity(1);
        LocalDate today = LocalDate.now();
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(10, 7));
        when(feedingRecordRepository.findLatestAteItems(1L)).thenReturn(List.of(item));
        when(feedingRecordRepository.saveFeedingRecord(eq(1L), eq(today), eq("ATE"), isNull())).thenReturn(5L);
        when(feederProductRepository.findUnitPriceById(2)).thenReturn(BigDecimal.TEN);

        feedingRecordService.quickFeed(1L);

        verify(feedingRecordRepository).saveFeedingRecordItem(5L, 2, 1, BigDecimal.TEN);
        verify(feedingRecordRepository).recalculateSnakeLastFedDate(1L);
        verify(feedingRecordRepository).updateSnakeNextFeedDate(1L, today.plusDays(10)); // 自訂週期優先
    }

    // ── 刪除最後一筆時重算下次餵食日期 ─────────────────────

    @Test
    void deleteFeedingRecord_whenLatest_shouldRecalculateNextFeedDate() {
        when(feedingRecordRepository.findRecordInfo(9L))
                .thenReturn(new RecordInfo(1L, LocalDate.of(2026, 12, 8), "ATE"));
        when(feedingRecordRepository.findLatestRecordId(1L)).thenReturn(9L);
        when(feedingRecordRepository.findLatestScheduleBaseDate(1L)).thenReturn(LocalDate.of(2026, 12, 1));
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(null, 10));

        feedingRecordService.deleteFeedingRecord(9L);

        verify(feedingRecordRepository).softDeleteById(9L);
        verify(feedingRecordRepository).updateSnakeNextFeedDate(1L, LocalDate.of(2026, 12, 11));
    }

    @Test
    void deleteFeedingRecord_whenNotLatest_shouldKeepNextFeedDate() {
        when(feedingRecordRepository.findRecordInfo(8L))
                .thenReturn(new RecordInfo(1L, LocalDate.of(2026, 12, 1), "ATE"));
        when(feedingRecordRepository.findLatestRecordId(1L)).thenReturn(9L);

        feedingRecordService.deleteFeedingRecord(8L);

        verify(feedingRecordRepository, never()).updateSnakeNextFeedDate(anyLong(), any());
    }

    // ── 批次快速記錄 ─────────────────────────────────────

    private QuickFeedBatchRequest.Item batchItem(Long snakeId, Integer feedIntervalDays) {
        QuickFeedBatchRequest.Item item = new QuickFeedBatchRequest.Item();
        item.setSnakeId(snakeId);
        item.setFeedIntervalDays(feedIntervalDays);
        return item;
    }

    @Test
    void quickFeedBatch_whenIntervalAdjusted_shouldSaveCustomAndUseNewInterval() {
        when(transactionTemplate.execute(any())).thenAnswer(inv ->
                ((TransactionCallback<?>) inv.getArgument(0)).doInTransaction(null));
        CreateFeedingRecordRequest.FoodItem item = new CreateFeedingRecordRequest.FoodItem();
        item.setFeederProductId(2);
        item.setQuantity(1);
        // 調整前：品種預設 7；調整後：自訂 12
        when(feedingRecordRepository.findFeedIntervalInfo(1L))
                .thenReturn(new FeedIntervalInfo(null, 7))
                .thenReturn(new FeedIntervalInfo(12, 7));
        when(feedingRecordRepository.findLatestAteItems(1L)).thenReturn(List.of(item));
        when(feederProductRepository.findUnitPriceById(2)).thenReturn(BigDecimal.TEN);

        List<QuickFeedResult> results = feedingRecordService.quickFeedBatch(List.of(batchItem(1L, 12)));

        assertThat(results.get(0).isSuccess()).isTrue();
        verify(feedingRecordRepository).updateSnakeCustomFeedInterval(1L, 12);
        verify(feedingRecordRepository).updateSnakeNextFeedDate(1L, LocalDate.now().plusDays(12));
    }

    @Test
    void quickFeedBatch_whenOneFails_shouldKeepOthersAndReportReason() {
        // 讓 mock 的 TransactionTemplate 直接執行 callback
        when(transactionTemplate.execute(any())).thenAnswer(inv ->
                ((TransactionCallback<?>) inv.getArgument(0)).doInTransaction(null));

        CreateFeedingRecordRequest.FoodItem item = new CreateFeedingRecordRequest.FoodItem();
        item.setFeederProductId(2);
        item.setQuantity(1);
        // 蛇 1：可以記錄
        when(feedingRecordRepository.findFeedIntervalInfo(1L)).thenReturn(new FeedIntervalInfo(null, 7));
        when(feedingRecordRepository.findLatestAteItems(1L)).thenReturn(List.of(item));
        when(feederProductRepository.findUnitPriceById(2)).thenReturn(BigDecimal.TEN);
        // 蛇 2：沒有上一餐
        when(feedingRecordRepository.findFeedIntervalInfo(2L)).thenReturn(new FeedIntervalInfo(null, 7));
        when(feedingRecordRepository.findLatestAteItems(2L)).thenReturn(List.of());

        List<QuickFeedResult> results = feedingRecordService.quickFeedBatch(List.of(batchItem(1L, null), batchItem(2L, null)));

        assertThat(results).hasSize(2);
        assertThat(results.get(0).isSuccess()).isTrue();
        assertThat(results.get(1).isSuccess()).isFalse();
        assertThat(results.get(1).getMessage()).contains("尚無餵食記錄");
        verify(feedingRecordRepository).updateSnakeNextFeedDate(1L, LocalDate.now().plusDays(7));
        verify(feedingRecordRepository, never()).updateSnakeNextFeedDate(eq(2L), any());
    }
}
