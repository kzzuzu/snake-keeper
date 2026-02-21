package com.snakekeeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 餵食記錄 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedingRecordDTO {

    private Long id;
    private LocalDate fedDate;
    private String foodType;
    private Integer quantity;
    private Double cost;
    private String result;
    private String notes;

}

