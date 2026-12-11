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
 * 把各種失敗轉成「給使用者看的一句話」：
 * - 連不到伺服器（沒有 response）→ 提示檢查後端/網路
 * - 5xx → 通用訊息 + 追蹤碼（讓使用者回報，開發者用追蹤碼到後端 log 查）
 * - 其他 → 後端錯誤格式 { code, message } 裡的 message
 * @param {unknown} error axios 錯誤
 * @returns {string} 給使用者看的訊息
 */
export function errorMessage(error) {
  const res = error?.response;
  if (!res) return '無法連線到伺服器，請確認網路或後端是否已啟動後再試一次';
  const data = res.data || {};
  if (res.status >= 500) {
    const traceId = data.traceId || res.headers?.['x-trace-id'];
    return `系統發生錯誤，請稍後再試${traceId ? `（追蹤碼 ${traceId}）` : ''}`;
  }
  if (res.status === 403) return data.message || '你沒有權限執行這個操作';
  return data.message || error.message || '發生未知錯誤';
}
