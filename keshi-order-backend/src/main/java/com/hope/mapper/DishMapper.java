package com.hope.mapper;

import com.hope.domain.Dish;
import com.hope.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DishMapper {

    List<DishVO> selectPage(@Param("shopId") Long shopId,
                            @Param("categoryId") Long categoryId,
                            @Param("keyword") String keyword,
                            @Param("isSale") Integer isSale,
                            @Param("offset") int offset,
                            @Param("pageSize") int pageSize);

    int countPage(@Param("shopId") Long shopId,
                   @Param("categoryId") Long categoryId,
                   @Param("keyword") String keyword,
                   @Param("isSale") Integer isSale);
    DishVO selectVOById(@Param("id") Long id);

    Dish selectById(@Param("id") Long id);

    int insertDish(Dish dish);

    int updateDish(Dish dish);

    int updateStatus(@Param("id") Long id,
                     @Param("shopId") Long shopId,
                     @Param("isSale") Integer isSale);

    int updateStock(@Param("id") Long id,
                    @Param("shopId") Long shopId,
                    @Param("stock") Integer stock);

    int softDelete(@Param("id") Long id, @Param("shopId") Long shopId);
}