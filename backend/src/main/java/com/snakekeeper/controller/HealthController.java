package com.snakekeeper.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        log.debug("Health check endpoint called");

        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("application", "Snake Keeper");

        log.info("Health check response: {}", response);
        return response;
    }

}
