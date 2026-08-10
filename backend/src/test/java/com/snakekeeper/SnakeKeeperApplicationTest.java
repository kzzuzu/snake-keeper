package com.snakekeeper;

import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.dto.SnakeDTO;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.repository.SnakeJdbcRepository;
import com.snakekeeper.service.SnakeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnakeKeeperApplicationTest {

    @Mock
    private SnakeJdbcRepository snakeRepository;

    @InjectMocks
    private SnakeService snakeService;

    @Test
    void getAllSnakes_shouldReturnAll() {
        Snake snake = new Snake();
        snake.setId(1L);
        snake.setCode("BP001");
        when(snakeRepository.findPage(0, 20, null)).thenReturn(List.of(snake));
        when(snakeRepository.count(null)).thenReturn(1L);
        when(snakeRepository.findLastFeedBySnakeIds(List.of(1L))).thenReturn(Map.of());

        PageResponse<SnakeDTO> result = snakeService.getAllSnakes(0, 20);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCode()).isEqualTo("BP001");
        verify(snakeRepository).findPage(0, 20, null);
        verify(snakeRepository).findLastFeedBySnakeIds(List.of(1L));
    }

    @Test
    void getSnakeByCode_whenExists_shouldReturnDto() {
        Snake snake = new Snake();
        snake.setId(1L);
        snake.setCode("BP001");
        when(snakeRepository.findByCode("BP001")).thenReturn(Optional.of(snake));

        SnakeDTO result = snakeService.getSnakeByCode("BP001");

        assertThat(result.getCode()).isEqualTo("BP001");
    }

    @Test
    void getSnakeByCode_whenNotFound_shouldThrow() {
        when(snakeRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> snakeService.getSnakeByCode("UNKNOWN"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到蛇隻資料，代號: UNKNOWN");
    }

    @Test
    void createSnake_whenCodeAlreadyExists_shouldThrow() {
        SnakeDTO dto = new SnakeDTO();
        dto.setCode("BP001");
        when(snakeRepository.existsByCode("BP001")).thenReturn(true);

        assertThatThrownBy(() -> snakeService.createSnake(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("蛇代號已存在");
    }

    @Test
    void createSnake_whenDepartureDateBeforeArrival_shouldThrow() {
        SnakeDTO dto = new SnakeDTO();
        dto.setCode("BP001");
        dto.setArrivalDate(LocalDate.of(2024, 6, 1));
        dto.setDepartureDate(LocalDate.of(2024, 1, 1));
        when(snakeRepository.existsByCode("BP001")).thenReturn(false);

        assertThatThrownBy(() -> snakeService.createSnake(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("離場日期");
    }

    @Test
    void createSnake_whenBirthYearMismatchesBirthDate_shouldThrow() {
        SnakeDTO dto = new SnakeDTO();
        dto.setCode("BP001");
        dto.setBirthDate(LocalDate.of(2026, 5, 1));
        dto.setBirthYear("24"); // 應該要是 "26" 才一致
        when(snakeRepository.existsByCode("BP001")).thenReturn(false);

        assertThatThrownBy(() -> snakeService.createSnake(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("出生年");
    }

    @Test
    void deleteSnake_whenNotFound_shouldThrow() {
        when(snakeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> snakeService.deleteSnake(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到蛇隻資料，ID: 999");
    }
}
