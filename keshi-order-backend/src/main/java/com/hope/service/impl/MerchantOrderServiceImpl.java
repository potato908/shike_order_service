package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SecurityUtil;
import com.hope.domain.Shop;
import com.hope.mapper.MerchantOrderMapper;
import com.hope.mapper.ShopMapper;
import com.hope.service.MerchantOrderService;
import com.hope.vo.OrderDetailVO;
import com.hope.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantOrderServiceImpl implements MerchantOrderService {

    private static final int MAX_PAGE_SIZE = 100;

    private final MerchantOrderMapper merchantOrderMapper;
    private final ShopMapper shopMapper;

    private Long currentShopId() {
        Shop shop = shopMapper.selectByMerchantUserId(SecurityUtil.getUserId());
        if (shop == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请先开通店铺");
        }
        return shop.getId();
    }

    @Override
    public PageResult<OrderListVO> page(Integer pageNum, Integer pageSize,
                                        Integer orderStatus, String orderNo) {
        Long shopId = currentShopId();
        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, MAX_PAGE_SIZE);

        int total = merchantOrderMapper.countPage(shopId, orderStatus, orderNo);
        List<OrderListVO> list = total == 0
                ? List.of()
                : merchantOrderMapper.selectPage(shopId, orderStatus, orderNo, (num - 1) * size, size);

        return new PageResult<>(list, total, num, size);
    }

    @Override
    public OrderDetailVO detail(Long id) {
        Long shopId = currentShopId();
        OrderDetailVO vo = merchantOrderMapper.selectDetail(shopId, id);
        if (vo == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单不存在");
        }
        vo.setItems(merchantOrderMapper.selectItems(id));
        return vo;
    }

    @Override
    public void accept(Long id) {
        Long shopId = currentShopId();
        if (merchantOrderMapper.accept(id, shopId) == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单状态已变化，请刷新后重试");
        }
    }

    @Override
    public void refuse(Long id, String refuseReason) {
        Long shopId = currentShopId();
        if (merchantOrderMapper.refuse(id, shopId, refuseReason) == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单状态已变化，请刷新后重试");
        }
    }

    @Override
    public void deliver(Long id) {
        Long shopId = currentShopId();
        if (merchantOrderMapper.deliver(id, shopId) == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有已接单的订单才能开始配送");
        }
    }

    @Override
    public void finish(Long id) {
        Long shopId = currentShopId();
        if (merchantOrderMapper.finish(id, shopId) == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有配送中的订单才能完成");
        }
    }
}