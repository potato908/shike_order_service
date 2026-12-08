package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.PageResult;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SecurityUtil;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.Dish;
import com.hope.domain.DishCategory;
import com.hope.domain.Shop;
import com.hope.dto.DishDTO;
import com.hope.mapper.DishCategoryMapper;
import com.hope.mapper.DishMapper;
import com.hope.mapper.ShopMapper;
import com.hope.service.MerchantDishService;
import com.hope.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantDishServiceImpl implements MerchantDishService {

    private static final int MAX_PAGE_SIZE = 100;

    private final DishMapper dishMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final ShopMapper shopMapper;
    private final SnowflakeUtil snowflakeUtil;

    private Long currentShopId() {
        Shop shop = shopMapper.selectByMerchantUserId(SecurityUtil.getUserId());
        if (shop == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请先开通店铺");
        }
        return shop.getId();
    }

    /** 校验分类属于当前店铺 */
    private void checkCategory(Long shopId, Long categoryId) {
        DishCategory category = dishCategoryMapper.selectById(categoryId);
        if (category == null || !category.getShopId().equals(shopId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "菜品分类不存在");
        }
    }

    private Dish getOwnedDish(Long shopId, Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null || !dish.getShopId().equals(shopId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "菜品不存在");
        }
        return dish;
    }

    @Override
    public PageResult<DishVO> page(Integer pageNum, Integer pageSize, Long categoryId,
                                   String keyword, Integer isSale) {
        Long shopId = currentShopId();
        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, MAX_PAGE_SIZE);

        int total = dishMapper.countPage(shopId, categoryId, keyword, isSale);
        List<DishVO> list = total == 0
                ? List.of()
                : dishMapper.selectPage(shopId, categoryId, keyword, isSale, (num - 1) * size, size);

        return new PageResult<>(total, num, size, list);
    }

    @Override
    public DishVO detail(Long id) {
        Long shopId = currentShopId();
        getOwnedDish(shopId, id);
        DishVO vo = dishMapper.selectVOById(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "菜品不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(DishDTO dto) {
        Long shopId = currentShopId();
        checkCategory(shopId, dto.getCategoryId());

        Dish dish = new Dish();
        dish.setId(snowflakeUtil.nextId());
        dish.setShopId(shopId);
        dish.setCategoryId(dto.getCategoryId());
        dish.setDishName(dto.getDishName());
        dish.setDishImg(dto.getDishImg());
        dish.setPrice(dto.getPrice());
        dish.setStock(dto.getStock());
        dish.setDishDesc(dto.getDishDesc());
        dish.setIs_sale(dto.getIsSale() == null ? 1 : dto.getIsSale());
        dish.setCreateTime(LocalDateTime.now());
        dish.setUpdateTime(LocalDateTime.now());

        if (dishMapper.insertDish(dish) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "菜品创建失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DishDTO dto) {
        Long shopId = currentShopId();
        Dish exist = getOwnedDish(shopId, id);
        checkCategory(shopId, dto.getCategoryId());

        Dish dish = new Dish();
        dish.setId(id);
        dish.setShopId(shopId);
        dish.setCategoryId(dto.getCategoryId());
        dish.setDishName(dto.getDishName());
        dish.setDishImg(dto.getDishImg());
        dish.setPrice(dto.getPrice());
        dish.setStock(dto.getStock());
        dish.setDishDesc(dto.getDishDesc());
        dish.setIs_sale(dto.getIsSale() == null ? exist.getIs_sale() : dto.getIsSale());
        dish.setUpdateTime(LocalDateTime.now());

        if (dishMapper.updateDish(dish) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "菜品修改失败");
        }
    }

    @Override
    public void changeStatus(Long id, Integer isSale) {
        if (isSale == null || (isSale != 0 && isSale != 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "上下架状态只能是 0 或 1");
        }
        Long shopId = currentShopId();
        getOwnedDish(shopId, id);
        dishMapper.updateStatus(id, shopId, isSale);
    }

    @Override
    public void changeStock(Long id, Integer stock) {
        Long shopId = currentShopId();
        getOwnedDish(shopId, id);
        dishMapper.updateStock(id, shopId, stock);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long shopId = currentShopId();
        getOwnedDish(shopId, id);
        dishMapper.softDelete(id, shopId);
    }
}