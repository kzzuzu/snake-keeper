package com.snakekeeper.service;

import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.entity.FeedingRecord;
import com.snakekeeper.repository.FeedingRecordJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedingRecordServiceTest {

    @Mock
    private FeedingRecordJdbcRepository feedingRecordRepository;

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
    void getAllFeedingRecordsBySnakeId_whenUnknownResult_shouldReturnAsIs() {
        FeedingRecord record = new FeedingRecord();
        record.setId(1L);
        record.setResult("UNKNOWN_VALUE");
        when(feedingRecordRepository.findAllBySnakeId(1L)).thenReturn(List.of(record));

        List<FeedingRecordDTO> result = feedingRecordService.getAllFeedingRecordsBySnakeId(1L);

        assertThat(result.get(0).getResult()).isEqualTo("UNKNOWN_VALUE");
    }
}
