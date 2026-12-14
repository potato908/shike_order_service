package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemVO {
    private String dishName;
    private String dishImg;
    private BigDecimal dishPrice;
    private Integer dishNum;
    private BigDecimal subAmount;
}