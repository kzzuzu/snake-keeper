package com.snakekeeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecordDTO {

    private Long id;
    private Long snakeId;
    private LocalDate recordDate;
    private String type;
    private String description;
    private String treatment;
    private Boolean vetVisited;
    private String vetNotes;
    private String status;
    private String notes;

}
