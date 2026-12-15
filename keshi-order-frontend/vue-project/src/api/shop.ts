import request from "@/utils/request";

/** 分页结果（对应后端 PageResult） */
export interface PageResult<T> {
  records: T[];
  total: number;
  pageNum: number;
  pageSize: number;
}

/** 用户端店铺浏览 VO */
export interface ShopVO {
  id: string;
  shopName: string;
  shopAvatar?: string | null;
  startDeliveryPrice: number;
  deliveryFee: number;
  shopIntro?: string | null;
  /** 营业状态：0打烊 1营业中 */
  businessStatus: number;
  businessStatusText?: string | null;
  createTime?: string | null;
}

/** 店铺内菜品分类 */
export interface DishCategoryVO {
  id: string;
  categoryName: string;
  sort?: number;
  dishCount?: number;
  createTime?: string | null;
}

/** 用户端菜品浏览 VO（只返回已上架菜品） */
export interface DishVO {
  id: string;
  shopId: string;
  categoryId?: string | null;
  categoryName?: string | null;
  dishName: string;
  dishImg?: string | null;
  price: number;
  stock: number;
  dishDesc?: string | null;
  isSale?: number;
}

export interface ShopListParams {
  pageNum?: number;
  pageSize?: number;
  keyword?: string;
  businessStatus?: number;
}

/** 店铺列表：仅平台正常店铺，支持分页/关键字/营业状态筛选 */
export const listShopApi = (params: ShopListParams = {}) =>
  request.get('/shop/list', params) as unknown as Promise<PageResult<ShopVO>>;

/** 店铺详情 */
export const getShopDetailApi = (id: string) =>
  request.get(`/shop/${id}`) as unknown as Promise<ShopVO>;

/** 店铺内菜品分类 */
export const listDishCategoryApi = (shopId: string) =>
  request.get('/dish/category/list', { shopId }) as unknown as Promise<DishCategoryVO[]>;

/** 店铺内菜品列表（categoryId 为空表示全部分类） */
export const listDishApi = (params: { shopId: string; categoryId?: string; keyword?: string }) =>
  request.get('/dish/list', params) as unknown as Promise<DishVO[]>;

/** 菜品详情 */
export const getDishDetailApi = (id: string) =>
  request.get(`/dish/${id}`) as unknown as Promise<DishVO>;
