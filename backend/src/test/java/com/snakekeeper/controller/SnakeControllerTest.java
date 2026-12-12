package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.dto.SnakeDTO;
import com.snakekeeper.service.SnakeService;
import com.snakekeeper.service.RedisService;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SnakeController.class)
class SnakeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SnakeService snakeService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getAllSnakes_shouldReturnList() throws Exception {
        SnakeDTO snake = new SnakeDTO();
        snake.setId(1L);
        snake.setCode("BP001");
        snake.setGender("M");
        snake.setStatus("IN_STOCK");
        PageResponse<SnakeDTO> page = new PageResponse<>(List.of(snake), 0, 20, 1);
        when(snakeService.getAllSnakes(anyInt(), anyInt(), any())).thenReturn(page);

        mockMvc.perform(get("/api/snakes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].code").value("BP001"));
    }

    @Test
    @WithMockUser
    void createSnake_shouldReturnCreated() throws Exception {
        SnakeDTO input = new SnakeDTO();
        input.setCode("TEST001");
        input.setSpeciesId(2);
        input.setGender("M");
        input.setBirthYear("24");
        input.setGrowthStage("JUVENILE");
        input.setStatus("IN_STOCK");
        input.setSource("SELF_BRED");
        input.setArrivalDate(LocalDate.now());
        input.setAcquisitionCost(new BigDecimal("5000"));

        SnakeDTO created = new SnakeDTO();
        created.setId(1L);
        created.setCode("TEST001");
        when(snakeService.createSnake(any(SnakeDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/snakes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.code").value("TEST001"));
    }

    @Test
    @WithMockUser
    void createSnake_whenBirthYearMissing_shouldReturnBadRequest() throws Exception {
        SnakeDTO input = new SnakeDTO();
        input.setCode("TEST003");
        input.setSpeciesId(2);
        input.setGender("M");
        input.setGrowthStage("JUVENILE");
        input.setStatus("IN_STOCK");
        input.setSource("SELF_BRED");
        input.setArrivalDate(LocalDate.now());
        // birthYear 故意不填

        mockMvc.perform(post("/api/snakes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateSnake_shouldReturnUpdated() throws Exception {
        SnakeDTO input = new SnakeDTO();
        input.setCode("BP001");
        input.setSpeciesId(1);
        input.setGender("F");
        input.setBirthYear("24");
        input.setGrowthStage("JUVENILE");
        input.setStatus("IN_STOCK");
        input.setSource("SELF_BRED");
        input.setArrivalDate(LocalDate.now());

        SnakeDTO updated = new SnakeDTO();
        updated.setId(1L);
        updated.setCode("BP001");
        updated.setGender("F");
        when(snakeService.updateSnake(eq(1L), any(SnakeDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/snakes/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.gender").value("F"));
    }

    @Test
    @WithMockUser
    void deleteSnake_shouldReturnSuccess() throws Exception {
        doNothing().when(snakeService).deleteSnake(1L);

        mockMvc.perform(delete("/api/snakes/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
