package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShopVO {
    private Long id;
    private String shopName;
    private String shopAvatar;
    private BigDecimal startDeliveryPrice;
    private BigDecimal deliveryFee;
    private String shopIntro;
    private Integer businessStatus;
    private Integer shopStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}