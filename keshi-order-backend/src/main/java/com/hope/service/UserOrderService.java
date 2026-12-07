package com.hope.service;

import com.hope.dto.OrderEvaluateDTO;
import com.hope.dto.OrderSubmitDTO;
import com.hope.vo.UserEvaluateVO;
import com.hope.vo.UserOrderVO;

import java.util.List;

/**
 * 用户端订单管理
 */
public interface UserOrderService {

    /** 订单预览：算价，不校验库存、不落库 */
    UserOrderVO preview(Long userId, OrderSubmitDTO dto);

    /** 提交订单：校验地址/起送价/库存，扣库存并清购物车 */
    UserOrderVO submit(Long userId, OrderSubmitDTO dto);

    /** 支付订单 */
    UserOrderVO pay(Long userId, Long orderId);

    /** 我的订单列表，orderStatus 为空表示全部 */
    List<UserOrderVO> listMyOrders(Long userId, Integer orderStatus);

    /** 订单详情 */
    UserOrderVO detail(Long userId, Long orderId);

    /** 取消订单（仅待接单） */
    UserOrderVO cancel(Long userId, Long orderId);

    /** 提交评价（仅已完成、每单一次） */
    UserEvaluateVO evaluate(Long userId, Long orderId, OrderEvaluateDTO dto);

    /** 查询该单评价 */
    UserEvaluateVO getEvaluate(Long userId, Long orderId);
}
