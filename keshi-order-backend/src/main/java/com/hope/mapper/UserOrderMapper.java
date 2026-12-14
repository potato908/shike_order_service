package com.hope.mapper;

import com.hope.domain.Order;
import com.hope.vo.UserOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户端订单
 */
@Mapper
public interface UserOrderMapper {

    /** 新增订单主表 */
    int insertOrder(Order order);

    /** 我的订单列表（可按状态筛选） */
    List<UserOrderVO> selectMyOrders(@Param("userId") Long userId,
                                     @Param("orderStatus") Integer orderStatus);

    /** 订单详情（限本人） */
    UserOrderVO selectMyOrderDetail(@Param("userId") Long userId,
                                    @Param("orderId") Long orderId);

    /** 支付：只有未支付的本人订单能支付 */
    int pay(@Param("userId") Long userId, @Param("orderId") Long orderId);

    /** 取消：只有「待商家接单」的本人订单能取消 */
    int cancel(@Param("userId") Long userId, @Param("orderId") Long orderId);

    /** 订单归属人，订单不存在时返回 null */
    Long selectOrderOwner(@Param("orderId") Long orderId);
}
