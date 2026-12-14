package com.hope.mapper;

import com.hope.domain.OrderEvaluate;
import com.hope.vo.UserEvaluateVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单评价
 */
@Mapper
public interface UserOrderEvaluateMapper {

    int insert(OrderEvaluate evaluate);

    UserEvaluateVO selectByOrderId(@Param("orderId") Long orderId);

    List<UserEvaluateVO> selectByOrderIds(@Param("orderIds") List<Long> orderIds);
}
