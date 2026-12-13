package com.hope.service;

import com.hope.vo.DishBrowseVO;
import com.hope.vo.DishCategoryVO;

import java.util.List;

/**
 * 用户端 - 菜品浏览
 */
public interface DishBrowseService {

    /** 店铺内的菜品分类 */
    List<DishCategoryVO> listCategories(Long shopId);

    /**
     * 店铺内的上架菜品
     *
     * @param shopId     店铺ID
     * @param categoryId 分类ID，可空（空=全部分类）
     * @param keyword    菜品名称关键字，可空
     */
    List<DishBrowseVO> listDishes(Long shopId, Long categoryId, String keyword);

    /** 菜品详情（已下架 / 已删除返回错误） */
    DishBrowseVO detail(Long dishId);
}
