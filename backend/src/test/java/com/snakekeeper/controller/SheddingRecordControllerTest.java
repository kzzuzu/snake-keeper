package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.SheddingRecordDTO;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.service.SheddingRecordService;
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

@WebMvcTest(SheddingRecordController.class)
class SheddingRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SheddingRecordService sheddingRecordService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getBySnakeId_shouldReturnList() throws Exception {
        SheddingRecordDTO record = new SheddingRecordDTO();
        record.setId(1L);
        record.setSnakeId(1L);
        record.setShedDate(LocalDate.of(2024, 2, 15));
        record.setStatus("COMPLETE");
        when(sheddingRecordService.getBySnakeId(1L)).thenReturn(List.of(record));

        mockMvc.perform(get("/api/shedding-records/snake/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].status").value("COMPLETE"));
    }

    @Test
    @WithMockUser
    void create_shouldReturnCreated() throws Exception {
        SheddingRecordDTO input = new SheddingRecordDTO();
        input.setSnakeId(1L);
        input.setShedDate(LocalDate.of(2024, 2, 15));
        input.setStatus("COMPLETE");

        SheddingRecordDTO created = new SheddingRecordDTO();
        created.setId(1L);
        created.setSnakeId(1L);
        created.setStatus("COMPLETE");
        when(sheddingRecordService.create(any(SheddingRecordDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/shedding-records")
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
        SheddingRecordDTO input = new SheddingRecordDTO();
        input.setSnakeId(1L);
        input.setShedDate(LocalDate.of(2026, 1, 1));
        input.setStatus("INCOMPLETE");

        SheddingRecordDTO updated = new SheddingRecordDTO();
        updated.setId(1L);
        updated.setStatus("INCOMPLETE");
        when(sheddingRecordService.update(eq(1L), any(SheddingRecordDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/shedding-records/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("INCOMPLETE"));
    }

    @Test
    @WithMockUser
    void delete_shouldReturnSuccess() throws Exception {
        doNothing().when(sheddingRecordService).delete(1L);

        mockMvc.perform(delete("/api/shedding-records/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
