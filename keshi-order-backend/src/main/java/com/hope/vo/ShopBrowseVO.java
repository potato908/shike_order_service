package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户端 - 店铺浏览 VO
 * 只返回平台上正常（shop_status=1）且未删除的店铺
 */
@Data
public class ShopBrowseVO {

    private Long id;
    private String shopName;
    private String shopAvatar;
    /** 起送价 */
    private BigDecimal startDeliveryPrice;
    /** 配送费 */
    private BigDecimal deliveryFee;
    /** 店铺简介 */
    private String shopIntro;
    /** 营业状态：0打烊 1营业中 */
    private Integer businessStatus;
    /** 营业状态文本，方便前端直接展示 */
    private String businessStatusText;
    private LocalDateTime createTime;
}
