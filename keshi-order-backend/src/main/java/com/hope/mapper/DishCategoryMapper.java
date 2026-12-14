package com.hope.mapper;

import com.hope.domain.DishCategory;
import com.hope.vo.DishCategoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DishCategoryMapper {

    List<DishCategoryVO> selectListByShopId(@Param("shopId") Long shopId);

    /** 用户端分类列表：dishCount 只统计已上架的菜品 */
    List<DishCategoryVO> selectOnSaleListByShopId(@Param("shopId") Long shopId);

    DishCategory selectById(@Param("id") Long id);

    int countByShopIdAndName(@Param("shopId") Long shopId,
                             @Param("categoryName") String categoryName,
                             @Param("excludeId") Long excludeId);

    int insertCategory(DishCategory category);

    int updateCategory(DishCategory category);

    int softDelete(@Param("id") Long id, @Param("shopId") Long shopId);

    /** 分类下还有多少未删除的菜品（删除前校验） */
    int countDishByCategoryId(@Param("categoryId") Long categoryId);
}