import request from "@/utils/request";
import type { StatsOverviewVO, TopDishVO, TrendPointVO } from "@/types/merchant";

export const getOverviewApi = () => request.get("/merchant/stats/overview");

export const getTrendApi = () => request.get("/merchant/stats/trend");

export const getTopDishesApi = (limit = 5) =>
  request.get("/merchant/stats/top-dishes", { limit });

export type { StatsOverviewVO, TopDishVO, TrendPointVO };
