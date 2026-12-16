import request from "@/utils/request";
import type { DishCategoryDTO, DishCategoryVO } from "@/types/merchant";

export const listCategoryApi = () => request.get("/merchant/dish/category/list");

export const createCategoryApi = (data: DishCategoryDTO) =>
  request.post("/merchant/dish/category", data);

export const updateCategoryApi = (id: string, data: DishCategoryDTO) =>
  request.put(`/merchant/dish/category/${id}`, data);

export const deleteCategoryApi = (id: string) =>
  request.del(`/merchant/dish/category/${id}`);

export type { DishCategoryVO };
