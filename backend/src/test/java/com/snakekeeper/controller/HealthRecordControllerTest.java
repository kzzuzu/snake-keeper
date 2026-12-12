package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.service.HealthRecordService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthRecordController.class)
class HealthRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HealthRecordService healthRecordService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getBySnakeId_shouldReturnList() throws Exception {
        HealthRecordDTO record = new HealthRecordDTO();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setRecordDate(LocalDate.of(2024, 2, 10));
        record.setType("RESPIRATORY");
        record.setStatus("ONGOING");
        when(healthRecordService.getBySnakeId(1L)).thenReturn(List.of(record));

        mockMvc.perform(get("/api/health-records/snake/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].type").value("RESPIRATORY"))
                .andExpect(jsonPath("$.data[0].status").value("ONGOING"));
    }

    @Test
    @WithMockUser
    void create_shouldReturnCreated() throws Exception {
        HealthRecordDTO input = new HealthRecordDTO();
        input.setSnakeId(1L);
        input.setRecordDate(LocalDate.of(2024, 2, 10));
        input.setType("RESPIRATORY");
        input.setStatus("ONGOING");

        HealthRecordDTO created = new HealthRecordDTO();
        created.setId(1L);
        created.setSnakeId(1L);
        created.setType("RESPIRATORY");
        when(healthRecordService.create(any(HealthRecordDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/health-records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @WithMockUser
    void update_shouldReturnUpdated() throws Exception {
        HealthRecordDTO input = new HealthRecordDTO();
        input.setSnakeId(1L);
        input.setRecordDate(LocalDate.of(2026, 1, 1));
        input.setType("RESPIRATORY");
        input.setStatus("RECOVERED");

        HealthRecordDTO updated = new HealthRecordDTO();
        updated.setId(1L);
        updated.setStatus("RECOVERED");
        when(healthRecordService.update(eq(1L), any(HealthRecordDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/health-records/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("RECOVERED"));
    }

    @Test
    @WithMockUser
    void delete_shouldReturnSuccess() throws Exception {
        doNothing().when(healthRecordService).delete(1L);

        mockMvc.perform(delete("/api/health-records/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser
    void update_whenNotFound_shouldReturnError() throws Exception {
        when(healthRecordService.update(eq(999L), any(HealthRecordDTO.class)))
                .thenThrow(new RuntimeException("記錄不存在或已刪除"));

        mockMvc.perform(put("/api/health-records/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidHealthRecordDTO())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    private HealthRecordDTO buildValidHealthRecordDTO() {
        HealthRecordDTO dto = new HealthRecordDTO();
        dto.setSnakeId(1L);
        dto.setRecordDate(java.time.LocalDate.of(2026, 1, 1));
        dto.setType("RESPIRATORY");
        return dto;
    }
}
