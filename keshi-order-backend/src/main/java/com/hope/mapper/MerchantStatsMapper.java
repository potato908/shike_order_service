package com.hope.mapper;

import com.hope.vo.TopDishVO;
import com.hope.vo.TrendPointVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MerchantStatsMapper {

    int countTodayOrders(@Param("shopId") Long shopId);

    BigDecimal sumTodayTurnover(@Param("shopId") Long shopId);

    int countPending(@Param("shopId") Long shopId);

    int countTotalOrders(@Param("shopId") Long shopId);

    List<TrendPointVO> selectTrend(@Param("shopId") Long shopId,
                                   @Param("startDate") LocalDate startDate);

    List<TopDishVO> selectTopDishes(@Param("shopId") Long shopId,
                                    @Param("limit") int limit);
}