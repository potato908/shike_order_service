package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户端订单 VO（列表与详情共用）
 */
@Data
public class UserOrderVO {

    private Long id;
    private String orderNo;
    private Long shopId;
    private String shopName;
    private String shopAvatar;

    private BigDecimal totalAmount;
    private BigDecimal deliveryFee;
    private BigDecimal payAmount;

    private Integer payStatus;
    /** 1待接单 2已接单 3配送中 4已完成 5已取消 */
    private Integer orderStatus;
    private String orderStatusText;
    private String refuseReason;
    private String remark;

    private Long addressId;
    private String receiverName;
    private String receiverPhone;
    private String addressDetail;

    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime acceptTime;
    private LocalDateTime finishTime;

    /** 该单是否已评价 */
    private Boolean evaluated;

    private List<UserOrderItemVO> items;
    private Integer totalNum;
    private UserEvaluateVO evaluate;
}
