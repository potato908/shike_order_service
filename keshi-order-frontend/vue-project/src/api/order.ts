import request from "@/utils/request";

/** 订单中的菜品明细 */
export interface OrderItem {
  orderId?: string | null;
  dishId: string;
  dishName: string;
  dishImg?: string | null;
  dishPrice: number;
  dishNum: number;
  subAmount: number;
}

/** 评价 */
export interface OrderEvaluate {
  id: string;
  orderId: string;
  shopId: string;
  starLevel: number;
  evaluateContent: string;
  createTime: string;
}

/** 订单（列表 / 详情 / 预览共用） */
export interface OrderVO {
  id: string | null;
  orderNo: string | null;
  shopId: string;
  shopName: string;
  shopAvatar?: string | null;
  addressId: string | null;
  receiverName: string | null;
  receiverPhone: string | null;
  addressDetail: string | null;
  totalAmount: number;
  deliveryFee: number;
  payAmount: number;
  payStatus: number | null;
  orderStatus: number | null;
  orderStatusText: string | null;
  refuseReason?: string | null;
  remark?: string | null;
  createTime: string | null;
  payTime: string | null;
  acceptTime: string | null;
  finishTime: string | null;
  items: OrderItem[];
  totalNum: number;
  evaluated: boolean | null;
  evaluate?: OrderEvaluate | null;
}

export interface OrderSubmitPayload {
  shopId: string;
  addressId: string;
  remark?: string;
  items: { dishId: string; dishNum: number }[];
}

/** 订单预览（只算价） */
export const previewOrderApi = (data: OrderSubmitPayload) =>
  request.post('/order/preview', data) as unknown as Promise<OrderVO>;

/** 提交订单 */
export const submitOrderApi = (data: OrderSubmitPayload) =>
  request.post('/order/submit', data) as unknown as Promise<OrderVO>;

/** 支付订单 */
export const payOrderApi = (id: string) =>
  request.post(`/order/${id}/pay`, {}) as unknown as Promise<OrderVO>;

/** 我的订单列表，status 为空表示全部 */
export const listMyOrdersApi = (status?: number) =>
  request.get('/order/list', status ? { status } : undefined) as unknown as Promise<OrderVO[]>;

/** 订单详情 */
export const getOrderDetailApi = (id: string) =>
  request.get(`/order/${id}`) as unknown as Promise<OrderVO>;

/** 取消订单（仅待商家接单） */
export const cancelOrderApi = (id: string) =>
  request.post(`/order/${id}/cancel`, {}) as unknown as Promise<OrderVO>;

/** 评价订单 */
export const evaluateOrderApi = (id: string, data: { starLevel: number; evaluateContent: string }) =>
  request.post(`/order/${id}/evaluate`, data) as unknown as Promise<OrderEvaluate>;

/** 查询订单评价 */
export const getOrderEvaluateApi = (id: string) =>
  request.get(`/order/${id}/evaluate`) as unknown as Promise<OrderEvaluate | null>;

/** 订单状态字典：与后端 order_status 一一对应 */
export const ORDER_STATUS = [
  { value: 1, label: '待商家接单' },
  { value: 2, label: '商家已接单' },
  { value: 3, label: '配送中' },
  { value: 4, label: '已完成' },
  { value: 5, label: '已取消' },
] as const;

export const statusLabel = (status: number | null) =>
  ORDER_STATUS.find(s => s.value === status)?.label ?? '未知状态';

// 前端工具里常用的补丁：request 只实现了 post/get，这里补齐 put/del
export const putJson = (url: string, data: Record<string, any>) =>
  request.put(url, data);
export const del = (url: string) => request.del(url);
