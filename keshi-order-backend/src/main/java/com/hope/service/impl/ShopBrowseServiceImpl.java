package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.domain.Shop;
import com.hope.mapper.UserShopMapper;
import com.hope.service.ShopBrowseService;
import com.hope.vo.ShopBrowseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShopBrowseServiceImpl implements ShopBrowseService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private final UserShopMapper userShopMapper;

    @Override
    public PageResult<ShopBrowseVO> list(Integer pageNum, Integer pageSize,
                                         String keyword, Integer businessStatus) {
        if (businessStatus != null && businessStatus != 0 && businessStatus != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "营业状态只能为0或1");
        }

        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1)
                ? DEFAULT_PAGE_SIZE
                : Math.min(pageSize, MAX_PAGE_SIZE);

        int total = userShopMapper.countBrowseList(keyword, businessStatus);
        List<ShopBrowseVO> records = total == 0
                ? List.of()
                : userShopMapper.selectBrowseList(keyword, businessStatus, (num - 1) * size, size)
                        .stream()
                        .map(this::toVO)
                        .collect(Collectors.toList());

        return new PageResult<>(records, total, num, size);
    }

    @Override
    public ShopBrowseVO detail(Long shopId) {
        Shop shop = userShopMapper.selectById(shopId);
        // 平台禁用的店铺用户端不可见
        if (shop == null || shop.getShopStatus() == null || shop.getShopStatus() != 1) {
            throw new BusinessException(ResultCode.SHOP_NOT_EXIST);
        }
        return toVO(shop);
    }

    private ShopBrowseVO toVO(Shop shop) {
        ShopBrowseVO vo = new ShopBrowseVO();
        BeanUtils.copyProperties(shop, vo);
        vo.setBusinessStatusText(
                shop.getBusinessStatus() != null && shop.getBusinessStatus() == 1 ? "营业中" : "打烊中"
        );
        return vo;
    }
}
