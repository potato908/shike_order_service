package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.domain.Shop;
import com.hope.dto.ShopPageDTO;
import com.hope.mapper.OrderMapper;
import com.hope.mapper.ShopMapper;
import com.hope.service.ShopService;
import com.hope.vo.ShopAdminVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final ShopMapper shopMapper;
    private final OrderMapper orderMapper;

    @Override
    public PageResult<ShopAdminVO> adminShopPage(ShopPageDTO dto) {
        // 计算偏移量
        Integer pageNum = dto.getPageNum();
        Integer pageSize = dto.getPageSize();

        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        Integer offset = (pageNum - 1) * pageSize;
        dto.setOffset(offset);
        dto.setPageSize(pageSize);

        List<ShopAdminVO> records = shopMapper.selectAdminShopPage(dto);
        Integer total = shopMapper.countAdminShopPage(dto);

        PageResult<ShopAdminVO> pageResult = new PageResult<>();
        pageResult.setRecords(records);
        pageResult.setTotal(total);
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);

        return pageResult;
    }

    @Override
    public ShopAdminVO getAdminShopDetail(Long shopId) {
        ShopAdminVO shopAdminVO = shopMapper.selectAdminShopDetailById(shopId);
        if (shopAdminVO == null) {
            throw new BusinessException(
                    ResultCode.SHOP_NOT_EXIST.getCode(),
                    ResultCode.SHOP_NOT_EXIST.getMessage()
            );
        }
        return shopAdminVO;
    }

    @Override
    public void updateShopStatus(Long shopId, Integer shopStatus) {
        // 校验状态只能是 0、1
        if (!Arrays.asList(0, 1).contains(shopStatus)) {
            throw new BusinessException(
                    ResultCode.PARAM_ERROR.getCode(),
                    "店铺状态只能为0或1"
            );
        }

        // 校验店铺存在并且未逻辑删除
        Shop shop = shopMapper.selectShopById(shopId);
        if (shop == null) {
            throw new BusinessException(
                    ResultCode.SHOP_NOT_EXIST.getCode(),
                    ResultCode.SHOP_NOT_EXIST.getMessage()
            );
        }

        // 更新店铺状态
        shopMapper.updateShopStatus(shopId, shopStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDeleteShop(Long shopId) {
        // 校验店铺存在、还没被逻辑删除
        Shop shop = shopMapper.selectShopById(shopId);
        if (shop == null) {
            throw new BusinessException(
                    ResultCode.SHOP_NOT_EXIST.getCode(),
                    ResultCode.SHOP_NOT_EXIST.getMessage()
            );
        }

        // 判断是否存在关联订单，如果有，抛出提示
        long orderCount = orderMapper.countOrderByShopId(shopId);
        if (orderCount > 0) {
            throw new BusinessException(
                    ResultCode.PARAM_ERROR.getCode(),
                    "该店铺存在关联订单，无法删除"
            );
        }

        // 逻辑删除：is_deleted = 1
        shopMapper.updateShopIsDeleted(shopId);
    }
}
