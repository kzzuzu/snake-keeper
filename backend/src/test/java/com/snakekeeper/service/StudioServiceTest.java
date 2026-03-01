package com.snakekeeper.service;

import com.snakekeeper.dto.StudioDTO;
import com.snakekeeper.entity.Studio;
import com.snakekeeper.repository.StudioJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioServiceTest {

    @Mock
    private StudioJdbcRepository studioRepository;

    @InjectMocks
    private StudioService studioService;

    @Test
    void getAllStudios_shouldReturnMappedDTOs() {
        Studio s1 = new Studio();
        s1.setId(1);
        s1.setName("Studio A");
        Studio s2 = new Studio();
        s2.setId(2);
        s2.setName("Studio B");
        when(studioRepository.findAll()).thenReturn(List.of(s1, s2));

        List<StudioDTO> result = studioService.getAllStudios();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1);
        assertThat(result.get(0).getName()).isEqualTo("Studio A");
        assertThat(result.get(1).getName()).isEqualTo("Studio B");
    }

    @Test
    void getAllStudios_whenEmpty_shouldReturnEmptyList() {
        when(studioRepository.findAll()).thenReturn(List.of());

        List<StudioDTO> result = studioService.getAllStudios();

        assertThat(result).isEmpty();
    }
}
