import axios from 'axios';
import { mockAdapter } from './mockAdapter.js';

/** localStorage 中存放 token 的 key。 */
export const TOKEN_KEY = 'shop.token';

/** 是否使用內建假後端（預設 true，.env 設 VITE_USE_MOCK=false 切到真後端）。 */
const useMock = import.meta.env.VITE_USE_MOCK !== 'false';

/**
 * 全站共用的 axios 實例。
 * - 請求攔截器：有 token 就自動加上 Authorization: Bearer
 * - 回應攔截器：401 代表 token 失效 → 清掉 token 並通知 AuthContext 登出
 */
export const http = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
  ...(useMock ? { adapter: mockAdapter } : {}),
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

http.interceptors.response.use(
  (res) => res,
  (error) => {
    // 登入失敗本身也是 401，不應觸發「登出」流程
    const isLogin = error.config?.url?.includes('/auth/login');
    if (error.response?.status === 401 && !isLogin) {
      localStorage.removeItem(TOKEN_KEY);
      window.dispatchEvent(new Event('auth:expired'));
    }
    return Promise.reject(error);
  }
);

/**
 * 取出後端錯誤格式 { code, message } 中的訊息，沒有就回傳預設文字。
 * @param {unknown} error axios 錯誤
 * @returns {string} 給使用者看的訊息
 */
export function errorMessage(error) {
  return error?.response?.data?.message || error?.message || '發生未知錯誤';
}
