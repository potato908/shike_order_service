package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SecurityUtil;
import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.DishCategory;
import com.hope.domain.Shop;
import com.hope.dto.DishCategoryDTO;
import com.hope.mapper.DishCategoryMapper;
import com.hope.mapper.ShopMapper;
import com.hope.service.MerchantDishCategoryService;
import com.hope.vo.DishCategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantDishCategoryServiceImpl implements MerchantDishCategoryService {

    private final DishCategoryMapper dishCategoryMapper;
    private final ShopMapper shopMapper;
    private final SnowflakeUtil snowflakeUtil;

    /** 取当前登录商家的店铺，没开通则报错 */
    private Long currentShopId() {
        Shop shop = shopMapper.selectByMerchantUserId(SecurityUtil.getUserId());
        if (shop == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请先开通店铺");
        }
        return shop.getId();
    }

    @Override
    public List<DishCategoryVO> list() {
        return dishCategoryMapper.selectListByShopId(currentShopId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(DishCategoryDTO dto) {
        Long shopId = currentShopId();
        if (dishCategoryMapper.countByShopIdAndName(shopId, dto.getCategoryName(), null) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类名称已存在");
        }

        DishCategory category = new DishCategory();
        category.setId(snowflakeUtil.nextId());
        category.setShopId(shopId);
        category.setCategoryName(dto.getCategoryName());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());

        if (dishCategoryMapper.insertCategory(category) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "分类创建失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DishCategoryDTO dto) {
        Long shopId = currentShopId();
        DishCategory exist = dishCategoryMapper.selectById(id);
        if (exist == null || !exist.getShopId().equals(shopId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类不存在");
        }
        if (dishCategoryMapper.countByShopIdAndName(shopId, dto.getCategoryName(), id) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类名称已存在");
        }

        DishCategory category = new DishCategory();
        category.setId(id);
        category.setShopId(shopId);
        category.setCategoryName(dto.getCategoryName());
        category.setSort(dto.getSort() == null ? exist.getSort() : dto.getSort());
        category.setUpdateTime(LocalDateTime.now());

        if (dishCategoryMapper.updateCategory(category) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "分类修改失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long shopId = currentShopId();
        DishCategory exist = dishCategoryMapper.selectById(id);
        if (exist == null || !exist.getShopId().equals(shopId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类不存在");
        }
        if (dishCategoryMapper.countDishByCategoryId(id) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该分类下还有菜品，请先移走或删除菜品");
        }
        dishCategoryMapper.softDelete(id, shopId);
    }
}