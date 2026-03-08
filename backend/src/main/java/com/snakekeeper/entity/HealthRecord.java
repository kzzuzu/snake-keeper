package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecord {

    private Long id;
    private Long snakeId;
    private LocalDate recordDate;
    private String type; // ILLNESS, INJURY, PARASITE, CHECKUP, OTHER
    private String description;
    private String treatment;
    private Boolean hasVetVisit;
    private String vetNotes;
    private String status; // ONGOING, RESOLVED
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
