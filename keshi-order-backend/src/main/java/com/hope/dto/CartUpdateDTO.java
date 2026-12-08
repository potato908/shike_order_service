package com.hope.dto;

import lombok.Data;

/**
 * 修改购物车数量请求参数
 *
 * 请求示例：
 * {
 *   "id": 90001,
 *   "dishNum": 3
 * }
 */
@Data
public class CartUpdateDTO {

    /** 购物车记录ID（shopping_cart.id） */
    private Long id;

    /** 修改后的数量（最小 1，最大不超过库存） */
    private Integer dishNum;
}
