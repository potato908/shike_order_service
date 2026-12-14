package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemVO {
    private Long cartId;
    private Long dishId;
    private String dishName;
    private String dishImg;
    private BigDecimal price;
    private Integer dishNum;
    private BigDecimal subAmount;
    private Boolean valid;
    private String invalidReason;

    private Long shopId;
}
