package com.snakekeeper.controller;

import tools.jackson.databind.ObjectMapper;
import com.snakekeeper.dto.CreateFeedingRecordRequest;
import com.snakekeeper.dto.FeedingRecordDTO;
import com.snakekeeper.service.FeedingRecordService;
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

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FeedingRecordController.class)
class FeedingRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FeedingRecordService feedingRecordService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getRecentFeedingRecords_shouldReturnList() throws Exception {
        FeedingRecordDTO record = new FeedingRecordDTO();
        record.setId(1L);
        record.setFedDate(LocalDate.of(2024, 2, 10));
        record.setFoodType("凍鼠");
        record.setResult("吃");
        when(feedingRecordService.getRecentFeedingRecordsBySnakeId(1L, 10)).thenReturn(List.of(record));

        mockMvc.perform(get("/api/feeding-records/snake/1/recent").param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].foodType").value("凍鼠"))
                .andExpect(jsonPath("$.data[0].result").value("吃"));
    }

    @Test
    @WithMockUser
    void getRecentFeedingRecords_whenNoRecords_shouldReturnEmptyList() throws Exception {
        when(feedingRecordService.getRecentFeedingRecordsBySnakeId(99L, 10)).thenReturn(List.of());

        mockMvc.perform(get("/api/feeding-records/snake/99/recent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @WithMockUser
    void getAllFeedingRecords_shouldReturnList() throws Exception {
        FeedingRecordDTO r1 = new FeedingRecordDTO();
        r1.setId(1L);
        r1.setResult("吃");
        FeedingRecordDTO r2 = new FeedingRecordDTO();
        r2.setId(2L);
        r2.setResult("拒吃");
        when(feedingRecordService.getAllFeedingRecordsBySnakeId(1L)).thenReturn(List.of(r1, r2));

        mockMvc.perform(get("/api/feeding-records/snake/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @WithMockUser
    void createFeedingRecord_whenQuantityExceeds20_shouldReturnBadRequest() throws Exception {
        CreateFeedingRecordRequest.FoodItem item = new CreateFeedingRecordRequest.FoodItem();
        item.setFeederProductId(1);
        item.setQuantity(21);

        CreateFeedingRecordRequest request = new CreateFeedingRecordRequest();
        request.setSnakeId(1L);
        request.setFedDate(LocalDate.of(2026, 3, 1));
        request.setResult("ATE");
        request.setItems(List.of(item));

        mockMvc.perform(post("/api/feeding-records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
