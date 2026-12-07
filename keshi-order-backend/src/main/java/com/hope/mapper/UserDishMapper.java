package com.hope.mapper;

import com.hope.domain.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户端下单需要读取菜品的最新价格/库存，DishMapper 已有 selectById，
 * 这里只补充批量查询与带条件的库存扣减。
 */
@Mapper
public interface UserDishMapper {

    List<Dish> selectByIds(@Param("ids") List<Long> ids);

    /** 扣减库存：库存不足时影响行数为 0 */
    int deductStock(@Param("dishId") Long dishId, @Param("num") Integer num);

    /** 取消订单时回补库存 */
    int restoreStock(@Param("dishId") Long dishId, @Param("num") Integer num);
}
