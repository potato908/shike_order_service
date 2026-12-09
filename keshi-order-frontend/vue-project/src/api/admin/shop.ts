import request from "@/utils/request";

export type ShopPageDTO = {
    pageNum: number
    pageSize: number
    shopName: string
    shopStatus: 0 | 1 | null
    businessStatus: 0 | 1 | null
    offset?: number
}

export type ShopStatusDTO = {
  shopId: number
  shopStatus: 0 | 1
}

// 获取店铺列表
export const shopPageApi = (data: ShopPageDTO) => 
  request.get('/admin/shop/page', data);

// 获取店铺的详细信息
export const getShopDetailApi = (shopId: number) => 
  request.get(`/admin/shop/${ shopId }`);

// 更新店铺状态
export const updateShopStatusApi = (data: ShopStatusDTO) => 
  request.put('/admin/shop/status', data);

// 店铺删除
export const deleteShopApi = (shopId: number) => 
  request.del(`/admin/shop/${ shopId }`);
