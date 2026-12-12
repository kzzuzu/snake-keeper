package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.WeightRecordDTO;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.service.WeightRecordService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeightRecordController.class)
class WeightRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeightRecordService weightRecordService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getBySnakeId_shouldReturnList() throws Exception {
        WeightRecordDTO record = new WeightRecordDTO();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setWeighedDate(LocalDate.of(2024, 3, 1));
        record.setWeightG(new BigDecimal("350.5"));
        when(weightRecordService.getBySnakeId(1L)).thenReturn(List.of(record));

        mockMvc.perform(get("/api/weight-records/snake/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].weightG").value(350.5));
    }

    @Test
    @WithMockUser
    void create_shouldReturnCreated() throws Exception {
        WeightRecordDTO input = new WeightRecordDTO();
        input.setSnakeId(1L);
        input.setWeighedDate(LocalDate.of(2024, 3, 1));
        input.setWeightG(new BigDecimal("350.5"));

        WeightRecordDTO created = new WeightRecordDTO();
        created.setId(1L);
        created.setSnakeId(1L);
        created.setWeightG(new BigDecimal("350.5"));
        when(weightRecordService.create(any(WeightRecordDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/weight-records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @WithMockUser
    void create_whenWeightGHasTwoDecimals_shouldReturnBadRequest() throws Exception {
        WeightRecordDTO input = new WeightRecordDTO();
        input.setSnakeId(1L);
        input.setWeighedDate(LocalDate.of(2024, 3, 1));
        input.setWeightG(new BigDecimal("350.55")); // 超過小數點一位

        mockMvc.perform(post("/api/weight-records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void update_shouldReturnUpdated() throws Exception {
        WeightRecordDTO input = new WeightRecordDTO();
        input.setSnakeId(1L);
        input.setWeighedDate(LocalDate.of(2026, 1, 1));
        input.setWeightG(new BigDecimal("400.0"));

        WeightRecordDTO updated = new WeightRecordDTO();
        updated.setId(1L);
        updated.setWeightG(new BigDecimal("400.0"));
        when(weightRecordService.update(eq(1L), any(WeightRecordDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/weight-records/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.weightG").value(400.0));
    }

    @Test
    @WithMockUser
    void delete_shouldReturnSuccess() throws Exception {
        doNothing().when(weightRecordService).delete(1L);

        mockMvc.perform(delete("/api/weight-records/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser
    void update_whenNotFound_shouldReturnError() throws Exception {
        when(weightRecordService.update(eq(999L), any(WeightRecordDTO.class)))
                .thenThrow(new RuntimeException("記錄不存在或已刪除"));

        mockMvc.perform(put("/api/weight-records/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidWeightRecordDTO())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    private WeightRecordDTO buildValidWeightRecordDTO() {
        WeightRecordDTO dto = new WeightRecordDTO();
        dto.setSnakeId(1L);
        dto.setWeighedDate(LocalDate.of(2026, 1, 1));
        dto.setWeightG(new BigDecimal("400.0"));
        return dto;
    }
}
