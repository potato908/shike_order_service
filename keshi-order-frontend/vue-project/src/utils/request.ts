import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";

// 创建 axios 实例
const service = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 统一携带token
    const token = localStorage.getItem('token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data;
    // 后端统一响应体字段是 message，这里兼容 msg
    const msg = res?.message ?? res?.msg;
    // 判断业务状态码
    switch(res.code) {
      case 200:
        return res.data;
      case 401:
        // 未登录 / token过期
        localStorage.removeItem('token')
        ElMessage.error(msg || "登录已失效，请重新登录");
        router.push('/login');
        return Promise.reject(res);
      case 403:
        ElMessage.error(msg || "没有访问权限");
        return Promise.reject(res);
      case 400:
      case 409:
      case 500:
        ElMessage.error(msg || "请求异常");
        return Promise.reject(res);
      default:
        ElMessage.error(msg || "未知异常");
        return Promise.reject(res);
    }
  },
  (error) => {
    // http 状态码，比如 404、503、网络错误
    const status = error.response?.status;
    if (status === 401) {
      localStorage.removeItem('token');
      ElMessage.error("登录已失效，请重新登录");
      router.push('/login');
    } else if (status === 404) {
      ElMessage.error("接口不存在");
    } else if (status >= 500) {
      ElMessage.error("服务器异常");
    } else if (!error.response) {
      ElMessage.error("网络连接失败，请检查网络");
    }
    console.error('请求失败：', error);
    return Promise.reject(error);
  }
)

// 响应拦截器已经把 Result.data 取出来了，这里用泛型把返回值标成 T，
// 否则调用方拿到的是 AxiosResponse 类型，type-check 会全部报错。
export function post<T = any>(url: string, data: Record<string, any> | FormData = {}): Promise<T> {
  return service.post(url, data) as unknown as Promise<T>;
}

export function get<T = any>(url: string, params?: any): Promise<T>{
  return service.get(url, { params }) as unknown as Promise<T>;
}

export function put<T = any>(url: string, data: Record<string, any> = {}): Promise<T> {
  return service.put(url, data) as unknown as Promise<T>;
}

export function del<T = any>(url: string, params?: any): Promise<T> {
  return service.delete(url, { params }) as unknown as Promise<T>;
}

export default { post, get, put, del };
