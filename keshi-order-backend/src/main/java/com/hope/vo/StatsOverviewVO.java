package com.hope.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatsOverviewVO {
    /** 今日订单数（全部状态） */
    private Integer todayOrderCount;
    /** 今日营业额（已支付且未取消） */
    private BigDecimal todayTurnover;
    /** 当前待接单数 */
    private Integer pendingCount;
    /** 历史订单总数 */
    private Integer totalOrderCount;
}