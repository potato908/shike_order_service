import request from "@/utils/request";
import type { DishDTO, DishVO, PageResult } from "@/types/merchant";

export interface DishQuery {
  pageNum: number
  pageSize: number
  categoryId?: string | number | null
  keyword?: string
  isSale?: number | null
}

export const pageDishApi = (params: DishQuery) =>
  request.get("/merchant/dish/list", params);

export const getDishApi = (id: string) => request.get(`/merchant/dish/${id}`);

export const createDishApi = (data: DishDTO) => request.post("/merchant/dish", data);

export const updateDishApi = (id: string, data: DishDTO) =>
  request.put(`/merchant/dish/${id}`, data);

// 上下架：0 下架，1 上架
export const changeDishStatusApi = (id: string, isSale: number) =>
  request.put(`/merchant/dish/${id}/status?isSale=${isSale}`, {});

export const changeDishStockApi = (id: string, stock: number) =>
  request.put(`/merchant/dish/${id}/stock`, { stock });

export const deleteDishApi = (id: string) => request.del(`/merchant/dish/${id}`);

export type { DishVO, PageResult };
