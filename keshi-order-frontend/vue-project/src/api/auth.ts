import request from "@/utils/request";

// 注册
export const registerApi = (data: Record<string, string>) => request.post('/auth/register', data);

// 登录
export const loginApi = (data: Record<string, string>) => request.post('/auth/login', data);

// 获取用户信息
export const getInfoApi = () => request.get('/auth/getInfo');

// 修改用户密码
export const updatePwdApi = (data: Record<string, string>) => request.post('/auth/updatePwd', data);

// 登出
export const logoutApi = () => request.post('/auth/logout', {});