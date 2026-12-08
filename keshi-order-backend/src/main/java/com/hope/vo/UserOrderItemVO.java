package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单中的菜品明细
 */
@Data
public class UserOrderItemVO {

    private Long orderId;
    private Long dishId;
    private String dishName;
    private String dishImg;
    private BigDecimal dishPrice;
    private Integer dishNum;
    private BigDecimal subAmount;
}
