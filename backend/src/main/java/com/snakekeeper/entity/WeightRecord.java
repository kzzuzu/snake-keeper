package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeightRecord {

    private Long id;
    private Long snakeId;
    private LocalDate weighedDate;
    private BigDecimal weightG;
    private String weighTiming; // PRE_FEED, POST_FEED, UNSPECIFIED
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
