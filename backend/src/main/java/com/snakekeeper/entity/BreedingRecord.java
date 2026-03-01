package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BreedingRecord {

    private Long id;
    private Long maleSnakeId;
    private String maleSnakeCode;
    private Long femaleSnakeId;
    private String femaleSnakeCode;
    private LocalDate breedingStartDate;
    private LocalDate breedingEndDate;
    private String batchCode;
    private LocalDate eggLayingDate;
    private LocalDate hatchingDate;
    private Integer eggCount;
    private Integer survivalCount;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
