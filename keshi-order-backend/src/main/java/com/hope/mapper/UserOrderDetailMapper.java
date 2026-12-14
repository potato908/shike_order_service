package com.hope.mapper;

import com.hope.domain.OrderDetail;
import com.hope.vo.UserOrderItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单明细
 */
@Mapper
public interface UserOrderDetailMapper {

    int insertBatch(@Param("list") List<OrderDetail> list);

    List<UserOrderItemVO> selectByOrderId(@Param("orderId") Long orderId);

    List<UserOrderItemVO> selectByOrderIds(@Param("orderIds") List<Long> orderIds);
}
