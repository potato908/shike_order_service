package com.hope.mapper;

import com.hope.domain.ShoppingCart;
import com.hope.vo.CartItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {

    /**
     * 根据用户id查询购物车全部项（联表菜品、店铺）
     */
    List<CartItemVO> selectCartByUserId(@Param("userId") Long userId);

    /**
     * 根据用户id+菜品id查询购物车记录，用于重复加购
     */
    ShoppingCart selectByUserAndDish(@Param("userId") Long userId, @Param("dishId") Long dishId);

    /**
     * 新增购物车，id数据库自增，java不设置id
     */
    int insert(ShoppingCart shoppingCart);

    /**
     * 修改购物车菜品数量，校验userId防止越权
     */
    int updateNum(@Param("id") Long id, @Param("userId") Long userId, @Param("dishNum") Integer dishNum);

    /**
     * 删除单条购物车记录，校验userId
     */
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 批量删除
     */
    int deleteBatch(@Param("idList") List<Long> idList, @Param("userId") Long userId);

    /**
     * 删除某个店铺全部购物车
     */
    int deleteByShopId(@Param("shopId") Long shopId, @Param("userId") Long userId);

    /**
     * 清空用户全部购物车
     */
    int deleteAllByUserId(@Param("userId") Long userId);

    /**
     * 查询购物车总商品数量（角标）
     */
    Integer selectTotalCount(@Param("userId") Long userId);

}
