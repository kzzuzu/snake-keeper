package com.snakekeeper.service;

import com.snakekeeper.dto.SheddingRecordDTO;
import com.snakekeeper.entity.SheddingRecord;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.repository.SheddingRecordJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SheddingRecordServiceTest {

    @Mock
    private SheddingRecordJdbcRepository sheddingRecordRepository;

    @InjectMocks
    private SheddingRecordService sheddingRecordService;

    @Test
    void getBySnakeId_shouldReturnList() {
        SheddingRecord record = new SheddingRecord();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setShedDate(LocalDate.of(2024, 2, 15));
        record.setStatus("COMPLETE");
        when(sheddingRecordRepository.findBySnakeId(1L)).thenReturn(List.of(record));

        List<SheddingRecordDTO> result = sheddingRecordService.getBySnakeId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo("COMPLETE");
    }

    @Test
    void create_shouldReturnSavedRecord() {
        SheddingRecordDTO dto = new SheddingRecordDTO();
        dto.setSnakeId(1L);
        dto.setShedDate(LocalDate.of(2024, 2, 15));
        dto.setStatus("COMPLETE");

        SheddingRecord saved = new SheddingRecord();
        saved.setId(1L);
        saved.setSnakeId(1L);
        saved.setStatus("COMPLETE");

        when(sheddingRecordRepository.save(any(SheddingRecord.class))).thenReturn(1L);
        when(sheddingRecordRepository.findById(1L)).thenReturn(Optional.of(saved));

        SheddingRecordDTO result = sheddingRecordService.create(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo("COMPLETE");
    }

    @Test
    void create_whenBluePhaseStartDateAfterShedDate_shouldThrow() {
        SheddingRecordDTO dto = new SheddingRecordDTO();
        dto.setSnakeId(1L);
        dto.setShedDate(LocalDate.of(2024, 2, 15));
        dto.setBluePhaseStartDate(LocalDate.of(2024, 2, 20));

        assertThatThrownBy(() -> sheddingRecordService.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("霧白開始日期不能晚於蛻皮日期");

        verify(sheddingRecordRepository, never()).save(any(SheddingRecord.class));
    }

    @Test
    void update_whenRecordExists_shouldReturnUpdated() {
        SheddingRecordDTO dto = new SheddingRecordDTO();
        dto.setStatus("INCOMPLETE");

        SheddingRecord updated = new SheddingRecord();
        updated.setId(1L);
        updated.setStatus("INCOMPLETE");

        when(sheddingRecordRepository.update(any(SheddingRecord.class))).thenReturn(1);
        when(sheddingRecordRepository.findById(1L)).thenReturn(Optional.of(updated));

        SheddingRecordDTO result = sheddingRecordService.update(1L, dto);

        assertThat(result.getStatus()).isEqualTo("INCOMPLETE");
    }

    @Test
    void update_whenRecordNotFound_shouldThrow() {
        when(sheddingRecordRepository.update(any(SheddingRecord.class))).thenReturn(0);

        assertThatThrownBy(() -> sheddingRecordService.update(999L, new SheddingRecordDTO()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到蛻皮記錄");
    }

    @Test
    void delete_whenRecordExists_shouldSucceed() {
        when(sheddingRecordRepository.softDelete(1L)).thenReturn(1);

        sheddingRecordService.delete(1L);
    }

    @Test
    void delete_whenRecordNotFound_shouldThrow() {
        when(sheddingRecordRepository.softDelete(999L)).thenReturn(0);

        assertThatThrownBy(() -> sheddingRecordService.delete(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到蛻皮記錄");
    }
}
