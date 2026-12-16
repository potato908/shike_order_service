import { defineStore } from "pinia";
import { getInfoApi } from "@/api/auth";

// 定义角色类型
type Role = "USER" | 'MERCHANT' | 'ADMIN';

// 用户信息结构
export interface UserInfo {
  id: number;
  username: string;
  nickname: string;
  phone: string;
  avatar?: string;
  roleCodeList: Role[];
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: '' as string,
    userInfo: {} as UserInfo,
  }),
  actions: {
    setUserInfo(payload: { token: string, userInfo: UserInfo }) {
      this.token = payload.token;
      this.userInfo = payload.userInfo;
      localStorage.setItem('token', payload.token);
    },
    // 解决刷新页面后用户数据丢失问题
    async fetchUserInfo() {
      const res = await getInfoApi();
      this.userInfo = res;
    },
    // 登出
    logout() {
      this.token = '';
      this.userInfo = {
        id: 0,
        username: '',
        nickname: '',
        phone: '',
        avatar: '',
        roleCodeList: []
      };
      localStorage.removeItem('token')
    }
  }
})