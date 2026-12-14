package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.mapper.AdminOrderMapper;
import com.hope.service.AdminOrderService;
import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {
    private static final int MAX_PAGE_SIZE = 100;
    private final AdminOrderMapper adminOrderMapper;

    @Override
    public PageResult<OrderListVO> page(Integer pageNum, Integer pageSize, Integer orderStatus, String orderNo) {
        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, MAX_PAGE_SIZE);
        int total = adminOrderMapper.countAllPage(orderStatus, orderNo);
        List<OrderListVO> list = total == 0 ? List.of()
                : adminOrderMapper.selectAllPage(orderStatus, orderNo, (num - 1) * size, size);
        return new PageResult<>(total, num, size, list);
    }

    @Override
    public OrderDetailVO detail(Long id) {
        OrderDetailVO vo = adminOrderMapper.selectAdminDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单不存在");
        }
        vo.setItems(adminOrderMapper.selectItems(id));
        return vo;
    }
}
