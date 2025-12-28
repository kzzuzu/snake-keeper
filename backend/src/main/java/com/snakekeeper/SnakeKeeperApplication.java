package com.snakekeeper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class SnakeKeeperApplication {

    public static void main(String[] args) {
        log.info("=== Starting Snake Keeper Application ===");
        SpringApplication.run(SnakeKeeperApplication.class, args);
        log.info("=== Snake Keeper Application Started Successfully ===");
    }

}
