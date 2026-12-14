import request from "@/utils/request";

// 对齐后端dto
export type MerchantAddDTO = {
  username: string
  password: string
  nickname: string
  phone: string
  avatar: string
  shopName: string
  shopAvatar: string
  startDeliveryPrice: number
  deliveryFee: number
  shopIntro: string
}

export type PageMerchantDTO = {
  pageNum: number
  pageSize: number
  username: string
  nickname: string
  phone: string
  status: 0 | 1 | null
  shopStatus: 0 | 1 | null
  businessStatus: 0 | 1 | null
  offset?: number  
}

export type MerchantStatusDTO = {
  userId: number
  status: 0 | 1
}

// 新增商家账号
export const addMerchantApi = (data: MerchantAddDTO) =>
   request.post('/admin/merchant/add', data);

// 获取商家列表的信息
export const pageMerchantApi = (params: PageMerchantDTO) => 
  request.get('/admin/merchant/page', params);

// 获取商家详情
export const getMerchantDetailApi = (param: number) => 
  request.get(`/admin/merchant/${param}`);

// 启用 / 禁用商家账号
export const updateMerchantStatusApi = (data: MerchantStatusDTO) => 
  request.put('/admin/merchant/status', data);
