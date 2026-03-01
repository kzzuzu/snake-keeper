package com.snakekeeper.service;

import com.snakekeeper.dto.WeightRecordDTO;
import com.snakekeeper.entity.WeightRecord;
import com.snakekeeper.repository.WeightRecordJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeightRecordServiceTest {

    @Mock
    private WeightRecordJdbcRepository weightRecordRepository;

    @InjectMocks
    private WeightRecordService weightRecordService;

    @Test
    void getBySnakeId_shouldReturnList() {
        WeightRecord record = new WeightRecord();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setWeighedDate(LocalDate.of(2024, 3, 1));
        record.setWeightG(new BigDecimal("350.5"));
        when(weightRecordRepository.findBySnakeId(1L)).thenReturn(List.of(record));

        List<WeightRecordDTO> result = weightRecordService.getBySnakeId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getWeightG()).isEqualByComparingTo("350.5");
    }

    @Test
    void create_shouldReturnSavedRecord() {
        WeightRecordDTO dto = new WeightRecordDTO();
        dto.setSnakeId(1L);
        dto.setWeighedDate(LocalDate.of(2024, 3, 1));
        dto.setWeightG(new BigDecimal("350.5"));

        WeightRecord saved = new WeightRecord();
        saved.setId(1L);
        saved.setSnakeId(1L);
        saved.setWeightG(new BigDecimal("350.5"));

        when(weightRecordRepository.save(any(WeightRecord.class))).thenReturn(1L);
        when(weightRecordRepository.findById(1L)).thenReturn(Optional.of(saved));

        WeightRecordDTO result = weightRecordService.create(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getWeightG()).isEqualByComparingTo("350.5");
    }

    @Test
    void update_whenRecordExists_shouldReturnUpdated() {
        WeightRecordDTO dto = new WeightRecordDTO();
        dto.setWeightG(new BigDecimal("400.0"));

        WeightRecord updated = new WeightRecord();
        updated.setId(1L);
        updated.setWeightG(new BigDecimal("400.0"));

        when(weightRecordRepository.update(any(WeightRecord.class))).thenReturn(1);
        when(weightRecordRepository.findById(1L)).thenReturn(Optional.of(updated));

        WeightRecordDTO result = weightRecordService.update(1L, dto);

        assertThat(result.getWeightG()).isEqualByComparingTo("400.0");
    }

    @Test
    void update_whenRecordNotFound_shouldThrow() {
        when(weightRecordRepository.update(any(WeightRecord.class))).thenReturn(0);

        assertThatThrownBy(() -> weightRecordService.update(999L, new WeightRecordDTO()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到體重記錄");
    }

    @Test
    void delete_whenRecordExists_shouldSucceed() {
        when(weightRecordRepository.softDelete(1L)).thenReturn(1);

        weightRecordService.delete(1L);
    }

    @Test
    void delete_whenRecordNotFound_shouldThrow() {
        when(weightRecordRepository.softDelete(999L)).thenReturn(0);

        assertThatThrownBy(() -> weightRecordService.delete(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到體重記錄");
    }
}
