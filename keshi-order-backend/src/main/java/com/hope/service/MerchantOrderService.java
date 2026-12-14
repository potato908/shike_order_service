package com.hope.service;

import com.hope.common.result.PageResult;
import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderListVO;

public interface MerchantOrderService {

    PageResult<OrderListVO> page(Integer pageNum, Integer pageSize, Integer orderStatus, String orderNo);

    OrderDetailVO detail(Long id);

    void accept(Long id);

    void refuse(Long id, String refuseReason);

    void deliver(Long id);

    void finish(Long id);
}