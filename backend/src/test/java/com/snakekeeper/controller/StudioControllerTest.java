package com.snakekeeper.controller;

import com.snakekeeper.dto.StudioDTO;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.service.StudioService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudioController.class)
class StudioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudioService studioService;

    @MockitoBean
    private JwtUtils jwtUtils;

    @MockitoBean
    private RedisService redisService;

    @Test
    @WithMockUser
    void getAllStudios_shouldReturnList() throws Exception {
        StudioDTO s1 = new StudioDTO();
        s1.setId(1);
        s1.setName("Studio A");
        StudioDTO s2 = new StudioDTO();
        s2.setId(2);
        s2.setName("Studio B");
        when(studioService.getAllStudios()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/api/studios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Studio A"));
    }

    @Test
    @WithMockUser
    void getAllStudios_whenEmpty_shouldReturnEmptyList() throws Exception {
        when(studioService.getAllStudios()).thenReturn(List.of());

        mockMvc.perform(get("/api/studios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
