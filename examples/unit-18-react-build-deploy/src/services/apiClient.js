import axios from 'axios';

/**
 * 共用的 axios 實例。跟 unit-17 相同的慣例：API 相關的程式碼都放進 services/，
 * 元件與頁面不直接 import axios，而是透過這裡集中管理的 client。
 */
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

/**
 * 會員 API 的呼叫方法集合，對應 unit-06-restful-api 的 /api/members 路由。
 * @property {() => Promise<Array<{id: number, name: string, email: string}>>} list - 取得所有會員
 */
export const memberApi = {
  list: () => apiClient.get('/api/members').then((res) => res.data),
};
