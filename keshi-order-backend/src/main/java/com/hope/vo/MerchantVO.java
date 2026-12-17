package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantVO {
    Long id;
    String username;
    String nickname;
    String phone;
    String avatar;
    Integer status;
    Long shopId;
    String shopName;
    String shopAvatar;
    BigDecimal startDeliveryPrice;
    BigDecimal deliveryFee;
    Integer businessStatus;
    Integer shopStatus;
    String lastLoginTime;
    String createTime;
    String shopIntro;
}
