package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 客戶實體類
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    private Long id;
    private String name;
    private String gender;              // MALE / FEMALE / OTHER
    private LocalDate birthday;
    private String phone;
    private String email;
    private String country;
    private String address;
    private String postalCode;
    private String taxId;
    private String preferredDeliveryTime;
    private String customerType;
    private String customerLevel;
    private boolean blacklisted;
    private String bank;
    private String accountLastFive;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

}
