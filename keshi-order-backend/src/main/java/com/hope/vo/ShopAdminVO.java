package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopAdminVO {
    Long id;                // 店铺 ID
    String shopName;        // 店铺名
    String shopAvatar;      // 头像
    String shopIntro;       // 简介
    BigDecimal startDeliveryPrice;      // 起送价
    BigDecimal deliveryFee;             // 配送费
    Integer businessStatus;             // 0 打烊 1 营业中
    Integer shopStatus;                 // 0 禁用 1 正常
    Long merchantUserId;                // 商家账号 ID
    String merchantUsername;            // 商家账号
    Long dishCount;             // 在售菜品数量（可选，统计用）
    Long orderCount;            // 累计订单数（可选，统计用）
    String createTime;          // 创建时间
}
