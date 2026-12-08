package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartShopVO {
    private Long shopId;
    private String shopName;
    private String shopAvatar;
    private BigDecimal goodsAmount;
    private BigDecimal deliveryFee;
    private BigDecimal payAmount;
    private BigDecimal startDeliveryPrice;
    private List<CartItemVO> itemList;
}
