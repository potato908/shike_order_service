import request from "@/utils/request";

/** 购物车中的单个菜品 */
export interface CartItemVO {
  cartId: string;
  dishId: string;
  dishName: string;
  dishImg?: string | null;
  price: number;
  dishNum: number;
  subAmount: number;
  valid?: boolean;
  invalidReason?: string | null;
  shopId: string;
}

/** 购物车按店铺分组 */
export interface CartShopVO {
  shopId: string;
  shopName: string;
  shopAvatar?: string | null;
  goodsAmount: number;
  deliveryFee: number;
  payAmount: number;
  startDeliveryPrice?: number | null;
  itemList: CartItemVO[];
}

/** 购物车汇总 */
export interface CartVO {
  shopList: CartShopVO[];
  totalGoodsAmount: number;
  totalDeliveryFee: number;
  totalPayAmount: number;
  shopCount?: number;
}

/** 查询购物车列表（按店铺分组） */
export const getCartApi = () =>
  request.get('/cart/list') as unknown as Promise<CartVO>;

/** 添加购物车（同一菜品会累加数量） */
export const addToCartApi = (dishId: string, dishNum: number) =>
  request.post('/cart/add', { dishId, dishNum });

/** 修改购物车菜品数量（1~99） */
export const updateCartNumApi = (id: string, dishNum: number) =>
  request.put('/cart/num', { id, dishNum });

/** 删除单条购物车项 */
export const deleteCartItemApi = (id: string) =>
  request.del(`/cart/item/${id}`);

/** 批量删除购物车项 */
export const batchDeleteCartApi = (ids: string[]) =>
  request.del('/cart/batch', { ids: ids.join(',') });

/** 删除某个店铺全部购物车项 */
export const deleteShopCartApi = (shopId: string) =>
  request.del(`/cart/shop/${shopId}`);

/** 清空当前用户全部购物车 */
export const clearCartApi = () =>
  request.del('/cart/all');

/** 获取购物车商品总数量（角标） */
export const getCartCountApi = () =>
  request.get('/cart/count') as unknown as Promise<number>;
