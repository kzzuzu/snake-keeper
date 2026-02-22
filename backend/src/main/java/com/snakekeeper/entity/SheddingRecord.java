package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SheddingRecord {

    private Long id;
    private Long snakeId;
    private LocalDate shedDate;
    private LocalDate bluePhaseStartDate;
    private String status; // COMPLETE, PARTIAL, ASSISTED
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
