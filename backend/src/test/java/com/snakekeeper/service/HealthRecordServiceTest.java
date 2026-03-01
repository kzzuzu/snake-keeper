package com.snakekeeper.service;

import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.entity.HealthRecord;
import com.snakekeeper.repository.HealthRecordJdbcRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthRecordServiceTest {

    @Mock
    private HealthRecordJdbcRepository healthRecordRepository;

    @InjectMocks
    private HealthRecordService healthRecordService;

    @Test
    void getBySnakeId_shouldReturnList() {
        HealthRecord record = new HealthRecord();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setType("RESPIRATORY");
        record.setStatus("ONGOING");
        when(healthRecordRepository.findBySnakeId(1L)).thenReturn(List.of(record));

        List<HealthRecordDTO> result = healthRecordService.getBySnakeId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo("RESPIRATORY");
        assertThat(result.get(0).getStatus()).isEqualTo("ONGOING");
    }

    @Test
    void create_shouldReturnSavedRecord() {
        HealthRecordDTO dto = new HealthRecordDTO();
        dto.setSnakeId(1L);
        dto.setRecordDate(LocalDate.of(2024, 2, 10));
        dto.setType("CHECKUP");
        dto.setStatus("ONGOING");

        HealthRecord saved = new HealthRecord();
        saved.setId(1L);
        saved.setSnakeId(1L);
        saved.setType("CHECKUP");
        saved.setStatus("ONGOING");

        when(healthRecordRepository.save(any(HealthRecord.class))).thenReturn(1L);
        when(healthRecordRepository.findById(1L)).thenReturn(Optional.of(saved));

        HealthRecordDTO result = healthRecordService.create(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo("CHECKUP");
    }

    @Test
    void update_whenRecordExists_shouldReturnUpdated() {
        HealthRecordDTO dto = new HealthRecordDTO();
        dto.setStatus("RESOLVED");

        HealthRecord updated = new HealthRecord();
        updated.setId(1L);
        updated.setStatus("RESOLVED");

        when(healthRecordRepository.update(any(HealthRecord.class))).thenReturn(1);
        when(healthRecordRepository.findById(1L)).thenReturn(Optional.of(updated));

        HealthRecordDTO result = healthRecordService.update(1L, dto);

        assertThat(result.getStatus()).isEqualTo("RESOLVED");
    }

    @Test
    void update_whenRecordNotFound_shouldThrow() {
        when(healthRecordRepository.update(any(HealthRecord.class))).thenReturn(0);

        assertThatThrownBy(() -> healthRecordService.update(999L, new HealthRecordDTO()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到健康記錄");
    }

    @Test
    void delete_whenRecordExists_shouldSucceed() {
        when(healthRecordRepository.softDelete(1L)).thenReturn(1);

        healthRecordService.delete(1L);
    }

    @Test
    void delete_whenRecordNotFound_shouldThrow() {
        when(healthRecordRepository.softDelete(999L)).thenReturn(0);

        assertThatThrownBy(() -> healthRecordService.delete(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到健康記錄");
    }
}
