package com.hope.mapper;

import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderItemVO;
import com.hope.vo.OrderListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MerchantOrderMapper {

    List<OrderListVO> selectPage(@Param("shopId") Long shopId,
                                 @Param("orderStatus") Integer orderStatus,
                                 @Param("orderNo") String orderNo,
                                 @Param("offset") int offset,
                                 @Param("pageSize") int pageSize);

    int countPage(@Param("shopId") Long shopId,
                  @Param("orderStatus") Integer orderStatus,
                  @Param("orderNo") String orderNo);

    OrderDetailVO selectDetail(@Param("shopId") Long shopId, @Param("id") Long id);

    List<OrderItemVO> selectItems(@Param("orderId") Long orderId);

    int accept(@Param("id") Long id, @Param("shopId") Long shopId);

    int refuse(@Param("id") Long id, @Param("shopId") Long shopId,
               @Param("refuseReason") String refuseReason);

    int deliver(@Param("id") Long id, @Param("shopId") Long shopId);

    int finish(@Param("id") Long id, @Param("shopId") Long shopId);
}