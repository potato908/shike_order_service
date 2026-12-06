package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopDishVO {
    private String dishName;
    private Integer dishNum;
    private BigDecimal amount;
}