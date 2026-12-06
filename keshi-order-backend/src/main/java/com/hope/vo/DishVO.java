package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DishVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String dishName;
    private String dishImg;
    private BigDecimal price;
    private Integer stock;
    private String dishDesc;
    /** 0下架 1上架 */
    private Integer isSale;
    private LocalDateTime createTime;
}