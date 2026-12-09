package com.hope.mapper;

import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderItemVO;
import com.hope.vo.OrderListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AdminOrderMapper {
    /**
     * 管理员：查询平台全部订单，不分店铺
     * @param orderStatus 订单状态（可选）
     * @param orderNo 订单号模糊查询（可选）
     * @param offset 分页偏移
     * @param pageSize 页大小
     */
    List<OrderListVO> selectAllPage(@Param("orderStatus") Integer orderStatus,
                                    @Param("orderNo") String orderNo,
                                    @Param("offset") int offset,
                                    @Param("pageSize") int pageSize);

    int countAllPage(@Param("orderStatus") Integer orderStatus,
                     @Param("orderNo") String orderNo);

    /** 管理员根据id查订单详情（跨店铺） */
    OrderDetailVO selectAdminDetail(@Param("id") Long id);

    /** 查询订单明细项 */
    List<OrderItemVO> selectItems(@Param("orderId") Long orderId);
}
