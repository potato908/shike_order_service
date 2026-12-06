package com.hope.service;

import com.hope.vo.StatsOverviewVO;
import com.hope.vo.TopDishVO;
import com.hope.vo.TrendPointVO;

import java.util.List;

public interface MerchantStatsService {

    StatsOverviewVO overview();

    /** 最近 7 天（含今天） */
    List<TrendPointVO> trend();

    List<TopDishVO> topDishes(Integer limit);
}