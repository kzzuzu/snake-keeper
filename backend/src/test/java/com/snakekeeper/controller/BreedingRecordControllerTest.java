package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.BreedingRecordDTO;
import com.snakekeeper.service.BreedingRecordService;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BreedingRecordController.class)
class BreedingRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BreedingRecordService breedingRecordService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getAll_shouldReturnList() throws Exception {
        BreedingRecordDTO dto = new BreedingRecordDTO();
        dto.setId(1L);
        dto.setMaleSnakeId(1L);
        dto.setFemaleSnakeId(2L);
        dto.setBatchCode("BP-2026-001");
        when(breedingRecordService.getAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/breeding-records"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].batchCode").value("BP-2026-001"));
    }

    @Test
    @WithMockUser
    void getByFemaleSnakeId_shouldReturnMatchingRecords() throws Exception {
        BreedingRecordDTO dto = new BreedingRecordDTO();
        dto.setId(1L);
        dto.setFemaleSnakeId(2L);
        dto.setFemaleSnakeCode("BP002F");
        when(breedingRecordService.getByFemaleSnakeId(2L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/breeding-records/by-female/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].femaleSnakeCode").value("BP002F"));
    }

    @Test
    @WithMockUser
    void create_shouldReturnCreated() throws Exception {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setMaleSnakeId(1L);
        input.setFemaleSnakeId(2L);
        input.setBreedingStartDate(LocalDate.of(2026, 1, 1));

        BreedingRecordDTO created = new BreedingRecordDTO();
        created.setId(1L);
        created.setMaleSnakeId(1L);
        created.setFemaleSnakeId(2L);
        when(breedingRecordService.create(any(BreedingRecordDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/breeding-records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.maleSnakeId").value(1));
    }

    @Test
    @WithMockUser
    void create_whenEggCountExceeds999_shouldReturnBadRequest() throws Exception {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setMaleSnakeId(1L);
        input.setFemaleSnakeId(2L);
        input.setBreedingStartDate(LocalDate.of(2026, 1, 1));
        input.setEggCount(1000);

        mockMvc.perform(post("/api/breeding-records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void update_shouldReturnUpdated() throws Exception {
        BreedingRecordDTO input = new BreedingRecordDTO();
        input.setMaleSnakeId(1L);
        input.setFemaleSnakeId(2L);
        input.setBreedingStartDate(LocalDate.of(2026, 1, 1));
        input.setEggCount(10);

        BreedingRecordDTO updated = new BreedingRecordDTO();
        updated.setId(1L);
        updated.setEggCount(10);
        when(breedingRecordService.update(eq(1L), any(BreedingRecordDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/breeding-records/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.eggCount").value(10));
    }

    @Test
    @WithMockUser
    void delete_shouldReturnSuccess() throws Exception {
        doNothing().when(breedingRecordService).delete(1L);

        mockMvc.perform(delete("/api/breeding-records/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
