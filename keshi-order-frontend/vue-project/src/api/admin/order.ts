import request from "@/utils/request";

/** 管理员端订单列表项 */
export interface AdminOrder {
  id: string;
  orderNo: string;
  shopName: string;
  receiverName: string;
  receiverPhone: string;
  addressDetail: string;
  totalAmount: number;
  deliveryFee: number;
  payAmount: number;
  /** 0 待支付 1 已支付 */
  payStatus: number;
  /** 1 待接单 2 已接单 3 配送中 4 已完成 5 已取消 */
  orderStatus: number;
  createTime: string;
}

/** 订单中的菜品 */
export interface AdminOrderItem {
  dishName: string;
  dishImg?: string | null;
  dishPrice: number;
  dishNum: number;
  subAmount: number;
}

/** 管理员端订单详情 */
export interface AdminOrderDetail extends AdminOrder {
  userId: string;
  shopId: string;
  refuseReason?: string | null;
  payTime?: string | null;
  acceptTime?: string | null;
  finishTime?: string | null;
  items: AdminOrderItem[];
}

export interface AdminOrderQuery {
  pageNum: number;
  pageSize: number;
  orderNo?: string;
  orderStatus?: number | null;
}

/** 全平台订单分页查询 */
export const adminOrderPageApi = (query: AdminOrderQuery) =>
  request.get('/admin/order/list', {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    orderNo: query.orderNo || undefined,
    orderStatus: query.orderStatus ?? undefined,
  }) as unknown as Promise<{ records: AdminOrder[]; total: number; pageNum: number; pageSize: number }>;

/** 订单详情（含菜品明细与各节点时间） */
export const adminOrderDetailApi = (id: string) =>
  request.get(`/admin/order/${id}`) as unknown as Promise<AdminOrderDetail>;