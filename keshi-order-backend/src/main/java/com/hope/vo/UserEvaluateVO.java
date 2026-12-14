package com.hope.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单评价
 */
@Data
public class UserEvaluateVO {

    private Long id;
    private Long orderId;
    private Long shopId;
    private Integer starLevel;
    private String evaluateContent;
    private LocalDateTime createTime;
}
