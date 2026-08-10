package com.snakekeeper.service;

import com.snakekeeper.dto.BreedingRecordDTO;
import com.snakekeeper.entity.BreedingRecord;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.BreedingRecordJdbcRepository;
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
class BreedingRecordServiceTest {

    @Mock
    private BreedingRecordJdbcRepository breedingRecordRepository;

    @InjectMocks
    private BreedingRecordService breedingRecordService;

    // ── getAll ─────────────────────────────────────────────────────

    @Test
    void getAll_shouldReturnMappedDTOs() {
        BreedingRecord r = new BreedingRecord();
        r.setId(1L);
        r.setMaleSnakeId(1L);
        r.setFemaleSnakeId(2L);
        r.setBatchCode("BP-2026-001");
        r.setEggCount(8);
        r.setSurvivalCount(6);
        when(breedingRecordRepository.findAll()).thenReturn(List.of(r));

        List<BreedingRecordDTO> result = breedingRecordService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getBatchCode()).isEqualTo("BP-2026-001");
        assertThat(result.get(0).getEggCount()).isEqualTo(8);
        assertThat(result.get(0).getSurvivalCount()).isEqualTo(6);
    }

    @Test
    void getAll_whenEmpty_shouldReturnEmptyList() {
        when(breedingRecordRepository.findAll()).thenReturn(List.of());

        assertThat(breedingRecordService.getAll()).isEmpty();
    }

    // ── getByFemaleSnakeId ─────────────────────────────────────────

    @Test
    void getByFemaleSnakeId_shouldReturnFilteredRecords() {
        BreedingRecord r = new BreedingRecord();
        r.setId(1L);
        r.setFemaleSnakeId(2L);
        r.setFemaleSnakeCode("BP002F");
        r.setBreedingStartDate(LocalDate.of(2026, 1, 1));
        when(breedingRecordRepository.findByFemaleSnakeId(2L)).thenReturn(List.of(r));

        List<BreedingRecordDTO> result = breedingRecordService.getByFemaleSnakeId(2L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFemaleSnakeCode()).isEqualTo("BP002F");
        assertThat(result.get(0).getBreedingStartDate()).isEqualTo(LocalDate.of(2026, 1, 1));
    }

    // ── create ─────────────────────────────────────────────────────

    @Test
    void create_shouldPersistAndReturnDTO() {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setMaleSnakeId(1L);
        input.setFemaleSnakeId(2L);
        input.setBatchCode("BP-2026-002");

        BreedingRecord saved = new BreedingRecord();
        saved.setId(5L);
        saved.setMaleSnakeId(1L);
        saved.setFemaleSnakeId(2L);
        saved.setBatchCode("BP-2026-002");

        when(breedingRecordRepository.save(any(BreedingRecord.class))).thenReturn(5L);
        when(breedingRecordRepository.findById(5L)).thenReturn(Optional.of(saved));

        BreedingRecordDTO result = breedingRecordService.create(input);

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getBatchCode()).isEqualTo("BP-2026-002");
    }

    @Test
    void create_whenSurvivalCountExceedsEggCount_shouldThrow() {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setMaleSnakeId(1L);
        input.setFemaleSnakeId(2L);
        input.setEggCount(5);
        input.setSurvivalCount(6);

        assertThatThrownBy(() -> breedingRecordService.create(input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("成功存活數不能大於生蛋數");

        verify(breedingRecordRepository, never()).save(any(BreedingRecord.class));
    }

    // ── update ─────────────────────────────────────────────────────

    @Test
    void update_whenSurvivalCountExceedsEggCount_shouldThrow() {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setEggCount(3);
        input.setSurvivalCount(4);

        assertThatThrownBy(() -> breedingRecordService.update(1L, input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("成功存活數不能大於生蛋數");

        verify(breedingRecordRepository, never()).update(any(BreedingRecord.class));
    }

    @Test
    void update_whenNotFound_shouldThrow() {
        when(breedingRecordRepository.update(any(BreedingRecord.class))).thenReturn(0);

        assertThatThrownBy(() -> breedingRecordService.update(99L, new BreedingRecordDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("找不到交配紀錄");
    }

    @Test
    void update_whenExists_shouldReturnUpdatedDTO() {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setEggCount(12);
        input.setSurvivalCount(10);

        BreedingRecord updated = new BreedingRecord();
        updated.setId(1L);
        updated.setEggCount(12);
        updated.setSurvivalCount(10);

        when(breedingRecordRepository.update(any(BreedingRecord.class))).thenReturn(1);
        when(breedingRecordRepository.findById(1L)).thenReturn(Optional.of(updated));

        BreedingRecordDTO result = breedingRecordService.update(1L, input);

        assertThat(result.getEggCount()).isEqualTo(12);
        assertThat(result.getSurvivalCount()).isEqualTo(10);
    }

    // ── delete ─────────────────────────────────────────────────────

    @Test
    void delete_whenNotFound_shouldThrow() {
        when(breedingRecordRepository.softDelete(99L)).thenReturn(0);

        assertThatThrownBy(() -> breedingRecordService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("找不到交配紀錄");
    }

    @Test
    void delete_whenExists_shouldSucceed() {
        when(breedingRecordRepository.softDelete(1L)).thenReturn(1);

        breedingRecordService.delete(1L);

        // 不拋出例外即為通過
    }
}
