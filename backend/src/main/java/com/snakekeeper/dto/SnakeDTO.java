package com.snakekeeper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 蛇隻資料 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SnakeDTO {

    private Long id;
    private String code;
    private Integer speciesId;
    private String speciesName;
    private String morphZh;
    private String morphEn;
    private String gender;        // M / F
    private LocalDate birthDate;
    private String birthYear;
    private String growthStage;   // JUVENILE / SUB_ADULT / ADULT / BREEDER
    private String source;        // SELF_BRED / VENDOR / EXCHANGE
    private LocalDate arrivalDate;
    private LocalDate departureDate;
    private String status;        // IN_STOCK / DEAD / SICK / SOLD
    private BigDecimal acquisitionCost;
    private BigDecimal salePrice;
    private String intendedUse;
    private Long fatherId;
    private String fatherCode;    // JOIN from father snake
    private Long motherId;
    private String motherCode;    // JOIN from mother snake
    private String notes;
    private Integer studioId;
    private String studioName;    // JOIN from studio
    private LocalDate lastFedDate;
    private LocalDate nextFeedDate;

}
