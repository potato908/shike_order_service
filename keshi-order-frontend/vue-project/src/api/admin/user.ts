import request from "@/utils/request";

export type UserPageDTO = {
    pageNum: number
    pageSize: number
    username: string
    nickname: string
    phone: string
    status: 0 | 1 | null
}

export type UserStatusDTO = {
  userId: number
  status: 0 | 1
}

// 获取普通用户列表
export const adminUserPageApi = (data: UserPageDTO) => 
  request.get('/admin/user/page', data);

// 获取用户的详细信息
export const adminGetUserDetailApi = (userId: number) => 
  request.get(`/admin/user/${ userId }`);

// 更新普通用户的状态
export const adminUpdateUserStatusApi = (data: UserStatusDTO) => 
  request.put('/admin/user/status', data);

