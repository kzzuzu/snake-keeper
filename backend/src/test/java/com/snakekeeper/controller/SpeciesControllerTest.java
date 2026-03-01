package com.snakekeeper.controller;

import com.snakekeeper.dto.SpeciesDTO;
import com.snakekeeper.service.RedisService;
import com.snakekeeper.service.SpeciesService;
import com.snakekeeper.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SpeciesController.class)
class SpeciesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SpeciesService speciesService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private RedisService redisService;

    @Test
    @WithMockUser
    void getAllSpecies_shouldReturnList() throws Exception {
        SpeciesDTO bp = new SpeciesDTO();
        bp.setId(1);
        bp.setCode("BP");
        bp.setNameZh("球蟒");
        bp.setNameEn("Ball Python");

        SpeciesDTO cs = new SpeciesDTO();
        cs.setId(2);
        cs.setCode("CS");
        cs.setNameZh("玉米蛇");
        cs.setNameEn("Corn Snake");

        when(speciesService.getAllSpecies()).thenReturn(List.of(bp, cs));

        mockMvc.perform(get("/api/species"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].code").value("BP"))
                .andExpect(jsonPath("$.data[1].code").value("CS"));
    }

    @Test
    @WithMockUser
    void getAllSpecies_whenEmpty_shouldReturnEmptyList() throws Exception {
        when(speciesService.getAllSpecies()).thenReturn(List.of());

        mockMvc.perform(get("/api/species"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(0));
    }
}
