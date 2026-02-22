package com.snakekeeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeightRecordDTO {

    private Long id;
    private Long snakeId;
    private LocalDate weighedDate;
    private BigDecimal weightG;
    private String weighTiming;
    private String notes;

}
