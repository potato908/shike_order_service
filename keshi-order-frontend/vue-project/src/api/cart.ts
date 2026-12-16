import request from "@/utils/request";

/** 购物车中的单个菜品 */
export interface CartItem {
  cartId: string;
  dishId: string;
  dishName: string;
  dishImg?: string | null;
  price: number;
  dishNum: number;
  subAmount: number;
  /** 菜品是否仍可售（下架/库存不足时为 false） */
  valid: boolean;
  invalidReason?: string | null;
  shopId: string;
}

/** 购物车按店铺分组后的一家店 */
export interface CartShop {
  shopId: string;
  shopName: string;
  shopAvatar?: string | null;
  goodsAmount: number;
  deliveryFee: number;
  payAmount: number;
  startDeliveryPrice: number;
  itemList: CartItem[];
}

/** 购物车整体（含全车合计） */
export interface CartVO {
  shopList: CartShop[];
  totalGoodsAmount: number;
  totalDeliveryFee: number;
  totalPayAmount: number;
  shopCount: number;
}

/** 购物车列表（按店铺分组） */
export const listCartApi = () =>
  request.get('/cart/list') as unknown as Promise<CartVO>;

/** 加入购物车 */
export const addCartApi = (data: { dishId: string; dishNum: number }) =>
  request.post('/cart/add', data);

/** 修改某条购物车记录的数量 */
export const updateCartNumApi = (data: { id: string; dishNum: number }) =>
  request.put('/cart/num', data);

/** 删除单条购物车记录 */
export const deleteCartItemApi = (id: string) =>
  request.del(`/cart/item/${id}`);

/** 删除某家店铺的全部购物车记录 */
export const deleteCartShopApi = (shopId: string) =>
  request.del(`/cart/shop/${shopId}`);

/** 清空当前用户购物车 */
export const clearCartApi = () => request.del('/cart/all');

/** 购物车商品总件数（导航角标） */
export const cartCountApi = () =>
  request.get('/cart/count') as unknown as Promise<number>;