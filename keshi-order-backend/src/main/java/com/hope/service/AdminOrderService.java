package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderListVO;

public interface AdminOrderService {
    /**
     * 管理员分页查询全部订单
     */
    PageResult<OrderListVO> page(Integer pageNum, Integer pageSize, Integer orderStatus, String orderNo);

    /**
     * 管理员查询订单详情
     */
    OrderDetailVO detail(Long id);
}
