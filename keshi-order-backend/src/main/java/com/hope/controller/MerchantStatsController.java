package com.hope.controller;

import com.hope.common.result.Result;
import com.hope.service.MerchantStatsService;
import com.hope.vo.StatsOverviewVO;
import com.hope.vo.TopDishVO;
import com.hope.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant/stats")
public class MerchantStatsController {

    private final MerchantStatsService statsService;

    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview() {
        return Result.success(statsService.overview());
    }

    /** 固定返回最近 7 天，前端直接拿去画折线 */
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend() {
        return Result.success(statsService.trend());
    }

    @GetMapping("/top-dishes")
    public Result<List<TopDishVO>> topDishes(@RequestParam(required = false) Integer limit) {
        return Result.success(statsService.topDishes(limit));
    }
}