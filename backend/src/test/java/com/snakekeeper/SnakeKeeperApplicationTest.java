package com.snakekeeper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 整合測試 - 測試 Spring Boot 應用程式能正常啟動並提供後端 API 服務
 * 適用於前後端分離架構，後端專注於提供 RESTful API
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SnakeKeeperApplicationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        // 驗證 Spring 應用上下文能正常載入
        assertThat(applicationContext).isNotNull();
        assertThat(restTemplate).isNotNull();
    }

    @Test
    void applicationStartsSuccessfully() {
        // 驗證應用程式在隨機端口上成功啟動
        assertThat(port).isGreaterThan(0);
    }

    @Test
    void healthEndpointReturnsCorrectResponse() {
        // 測試後端 API 健康檢查端點
        String url = "http://localhost:" + port + "/api/health";
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo("UP");
        assertThat(response.getBody().get("application")).isEqualTo("Snake Keeper");
    }

    @Test
    void healthEndpointReturnsJsonContentType() {
        // 驗證回應的 Content-Type 為 JSON（後端 API 標準格式）
        String url = "http://localhost:" + port + "/api/health";
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

        assertThat(response.getHeaders().getContentType()).isNotNull();
        assertThat(response.getHeaders().getContentType().toString())
                .contains("application/json");
    }

}
