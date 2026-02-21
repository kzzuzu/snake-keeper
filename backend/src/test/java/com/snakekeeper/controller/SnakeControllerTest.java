package com.snakekeeper.controller;

import com.snakekeeper.dto.ApiResponse;
import com.snakekeeper.dto.SnakeDTO;
import com.snakekeeper.service.SnakeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SnakeController 測試類
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SnakeControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private SnakeService snakeService;

    @Test
    void testGetAllSnakes() {
        // 測試查詢所有蛇隻
        ResponseEntity<ApiResponse<List<SnakeDTO>>> response = restTemplate.exchange(
                "/api/snakes",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<SnakeDTO>>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getCode());
    }

    @Test
    void testCreateSnake() {
        // 準備測試資料
        SnakeDTO snakeDTO = new SnakeDTO();
        snakeDTO.setCode("TEST001");
        snakeDTO.setSpeciesId(2);
        snakeDTO.setMorphEn("Test Morph");
        snakeDTO.setGender("M");
        snakeDTO.setBirthYear("26");
        snakeDTO.setGrowthStage("JUVENILE");
        snakeDTO.setStatus("IN_STOCK");
        snakeDTO.setSource("SELF_BRED");
        snakeDTO.setArrivalDate(LocalDate.now());
        snakeDTO.setAcquisitionCost(new BigDecimal("5000.00"));
        snakeDTO.setNotes("測試資料");

        // 發送請求
        HttpEntity<SnakeDTO> request = new HttpEntity<>(snakeDTO);
        ResponseEntity<ApiResponse<SnakeDTO>> response = restTemplate.exchange(
                "/api/snakes",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<ApiResponse<SnakeDTO>>() {}
        );

        // 驗證結果
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getCode());
        assertNotNull(response.getBody().getData());
        assertEquals("TEST001", response.getBody().getData().getCode());
    }

    @Test
    void testSearchSnakes() {
        // 測試搜尋功能
        ResponseEntity<ApiResponse<List<SnakeDTO>>> response = restTemplate.exchange(
                "/api/snakes/search?keyword=球蟒",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<SnakeDTO>>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getCode());
    }

}

