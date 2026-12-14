package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderListVO {
    private Long id;
    private String orderNo;
    private String receiverName;
    private String receiverPhone;
    private String addressDetail;
    private BigDecimal totalAmount;
    private BigDecimal deliveryFee;
    private BigDecimal payAmount;
    /** 0待支付 1已支付 */
    private Integer payStatus;
    /** 1待接单 2已接单 3配送中 4已完成 5已取消 */
    private Integer orderStatus;
    private LocalDateTime createTime;

    // 管理员新增：店铺名称
    private String shopName;
}