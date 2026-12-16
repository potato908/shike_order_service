import request from "@/utils/request";

/** 个人资料 */
export interface UserProfile {
  id: string;
  username: string;
  nickname: string;
  avatar?: string | null;
  phone?: string | null;
}

/** 收货地址 */
export interface UserAddress {
  id: string;
  receiverName: string;
  receiverPhone: string;
  addressDetail: string;
  isDefault: number;
  createTime?: string;
}

export interface AddressPayload {
  receiverName: string;
  receiverPhone: string;
  addressDetail: string;
  isDefault?: number;
}

/** 我的资料 */
export const getProfileApi = () =>
  request.get('/user/profile') as unknown as Promise<UserProfile>;

/** 修改昵称 */
export const updateNicknameApi = (nickname: string) =>
  request.put('/user/profile/nickname', { nickname }) as unknown as Promise<UserProfile>;

/** 修改头像 */
export const updateAvatarApi = (avatar: string) =>
  request.put('/user/profile/avatar', { avatar }) as unknown as Promise<UserProfile>;

/** 上传自定义头像 */
export const uploadAvatarApi = (file: File) => {
  const formData = new FormData();
  formData.append('file', file);
  return request.post('/user/profile/avatar/upload', formData) as unknown as Promise<UserProfile>;
};

/** 收货地址列表（默认地址在最前） */
export const listAddressApi = () =>
  request.get('/user/address/list') as unknown as Promise<UserAddress[]>;

/** 新增收货地址 */
export const addAddressApi = (data: AddressPayload) =>
  request.post('/user/address', data) as unknown as Promise<UserAddress>;

/** 修改收货地址 */
export const updateAddressApi = (id: string, data: AddressPayload) =>
  request.put(`/user/address/${id}`, data) as unknown as Promise<UserAddress>;

/** 删除收货地址 */
export const deleteAddressApi = (id: string) =>
  request.del(`/user/address/${id}`);

/** 设为默认地址 */
export const setDefaultAddressApi = (id: string) =>
  request.put(`/user/address/${id}/default`, {});
