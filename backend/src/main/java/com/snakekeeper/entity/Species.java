package com.snakekeeper.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 品種實體類
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Species {

    private Integer id;
    private String code;     // 品種代碼，如 HS、BP、CS
    private String nameZh;   // 品種中文名稱
    private String nameEn;   // 品種英文名稱

}

