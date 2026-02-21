package com.snakekeeper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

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

}
