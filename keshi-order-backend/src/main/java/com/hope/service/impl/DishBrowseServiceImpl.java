package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.domain.Shop;
import com.hope.mapper.DishCategoryMapper;
import com.hope.mapper.UserDishMapper;
import com.hope.mapper.UserShopMapper;
import com.hope.service.DishBrowseService;
import com.hope.vo.DishBrowseVO;
import com.hope.vo.DishCategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DishBrowseServiceImpl implements DishBrowseService {

    private final UserShopMapper userShopMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final UserDishMapper userDishMapper;

    @Override
    public List<DishCategoryVO> listCategories(Long shopId) {
        requireBrowsableShop(shopId);
        return dishCategoryMapper.selectOnSaleListByShopId(shopId);
    }

    @Override
    public List<DishBrowseVO> listDishes(Long shopId, Long categoryId, String keyword) {
        requireBrowsableShop(shopId);
        return userDishMapper.selectBrowseList(shopId, categoryId, keyword);
    }

    @Override
    public DishBrowseVO detail(Long dishId) {
        DishBrowseVO dish = userDishMapper.selectBrowseDetail(dishId);
        if (dish == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "菜品不存在或已下架");
        }
        requireBrowsableShop(dish.getShopId());
        return dish;
    }

    /** 店铺必须存在、未被平台禁用 */
    private Shop requireBrowsableShop(Long shopId) {
        Shop shop = userShopMapper.selectById(shopId);
        if (shop == null || shop.getShopStatus() == null || shop.getShopStatus() != 1) {
            throw new BusinessException(ResultCode.SHOP_NOT_EXIST);
        }
        return shop;
    }
}
