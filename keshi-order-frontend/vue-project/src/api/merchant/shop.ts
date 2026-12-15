import request from "@/utils/request";
import type { ShopDTO, ShopVO } from "@/types/merchant";

// 查询当前商家的店铺（没有店铺时 data 为 null）
export const getMyShopApi = () => request.get("/merchant/shop");

// 开通店铺
export const createShopApi = (data: ShopDTO) => request.post("/merchant/shop", data);

// 修改店铺信息
export const updateShopApi = (data: ShopDTO) => request.put("/merchant/shop", data);

// 切换营业状态：0 打烊，1 营业
export const updateBusinessStatusApi = (businessStatus: number) =>
  request.put("/merchant/shop/business-status", { businessStatus });

export type { ShopVO };
