package com.hope.service.impl;

import com.hope.common.exception.BusinessException;
import com.hope.common.result.ResultCode;
import com.hope.common.util.SecurityUtil;
import com.hope.domain.Shop;
import com.hope.mapper.MerchantStatsMapper;
import com.hope.mapper.ShopMapper;
import com.hope.service.MerchantStatsService;
import com.hope.vo.StatsOverviewVO;
import com.hope.vo.TopDishVO;
import com.hope.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MerchantStatsServiceImpl implements MerchantStatsService {

    /** 趋势固定看最近 7 天 */
    private static final int TREND_DAYS = 7;

    private final MerchantStatsMapper statsMapper;
    private final ShopMapper shopMapper;

    private Long currentShopId() {
        Shop shop = shopMapper.selectByMerchantUserId(SecurityUtil.getUserId());
        if (shop == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请先开通店铺");
        }
        return shop.getId();
    }

    @Override
    public StatsOverviewVO overview() {
        Long shopId = currentShopId();
        StatsOverviewVO vo = new StatsOverviewVO();
        vo.setTodayOrderCount(statsMapper.countTodayOrders(shopId));
        vo.setTodayTurnover(statsMapper.sumTodayTurnover(shopId));
        vo.setPendingCount(statsMapper.countPending(shopId));
        vo.setTotalOrderCount(statsMapper.countTotalOrders(shopId));
        return vo;
    }

    @Override
    public List<TrendPointVO> trend() {
        Long shopId = currentShopId();
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(TREND_DAYS - 1L);

        Map<LocalDate, TrendPointVO> existing = statsMapper.selectTrend(shopId, start).stream()
                .collect(Collectors.toMap(TrendPointVO::getDate, Function.identity(), (a, b) -> a));

        List<TrendPointVO> result = new ArrayList<>(TREND_DAYS);
        for (int i = TREND_DAYS - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            TrendPointVO point = existing.get(d);
            if (point == null) {
                point = new TrendPointVO();
                point.setDate(d);
                point.setOrderCount(0);
                point.setTurnover(BigDecimal.ZERO);
            }
            result.add(point);
        }
        return result;
    }

    @Override
    public List<TopDishVO> topDishes(Integer limit) {
        Long shopId = currentShopId();
        int n = (limit == null || limit < 1) ? 5 : Math.min(limit, 20);
        return statsMapper.selectTopDishes(shopId, n);
    }
}