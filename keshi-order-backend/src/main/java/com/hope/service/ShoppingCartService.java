package com.hope.service;

import com.hope.dto.CartAddDTO;
import com.hope.dto.CartUpdateDTO;
import com.hope.vo.CartVO;

public interface ShoppingCartService {

    /**
     * 添加购物车
     */
    void add(Long userId, CartAddDTO dto);

    /**
     * 查询购物车列表，自动计算菜品金额+配送费
     */
    CartVO listCart(Long userId);

    /**
     * 修改购物车数量
     */
    void updateNum(Long userId, CartUpdateDTO dto);

    /**
     * 删除单条购物车
     */
    void removeItem(Long userId, Long cartId);

    /**
     * 批量删除
     */
    void removeBatch(Long userId, java.util.List<Long> ids);

    /**
     * 删除指定店铺购物车
     */
    void removeShopCart(Long userId, Long shopId);

    /**
     * 清空全部购物车
     */
    void clearAll(Long userId);

    /**
     * 获取购物车商品总数量
     */
    Integer getTotalCount(Long userId);
}
