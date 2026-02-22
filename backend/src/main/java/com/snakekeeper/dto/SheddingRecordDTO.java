package com.snakekeeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SheddingRecordDTO {

    private Long id;
    private Long snakeId;
    private LocalDate shedDate;
    private LocalDate bluePhaseStartDate;
    private String status;
    private String notes;

}
