package com.hope.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrderDetailVO extends OrderListVO {
    private String refuseReason;
    private LocalDateTime payTime;
    private LocalDateTime acceptTime;
    private LocalDateTime finishTime;
    private List<OrderItemVO> items;

    // 管理员详情新增
    private Long userId;
    private Long shopId;
}