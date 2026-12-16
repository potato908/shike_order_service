import request from "@/utils/request";
import type { OrderDetailVO, OrderListVO, PageResult } from "@/types/merchant";

export interface OrderQuery {
  pageNum: number
  pageSize: number
  orderStatus?: number | null
  orderNo?: string
}

export const pageOrderApi = (params: OrderQuery) =>
  request.get("/merchant/order/list", params);

export const getOrderDetailApi = (id: string) => request.get(`/merchant/order/${id}`);

export const acceptOrderApi = (id: string) => request.put(`/merchant/order/${id}/accept`, {});

export const refuseOrderApi = (id: string, refuseReason: string) =>
  request.put(`/merchant/order/${id}/reject`, { refuseReason });

export const deliverOrderApi = (id: string) => request.put(`/merchant/order/${id}/deliver`, {});

export const finishOrderApi = (id: string) => request.put(`/merchant/order/${id}/finish`, {});

export type { OrderDetailVO, OrderListVO, PageResult };
