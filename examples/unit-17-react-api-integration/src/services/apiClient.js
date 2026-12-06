import axios from 'axios';

/**
 * 共用的 axios 實例，集中管理 Base URL 與共用設定。
 * 所有 API 呼叫都透過這個 apiClient，而不是每個元件各自寫一次 axios.get(完整網址)。
 *
 * Vite 只會把「VITE_」開頭的環境變數打包進前端程式碼（這是刻意的安全設計），
 * 請見專案根目錄的 .env.example。
 */
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

/**
 * 會員 API 的呼叫方法集合，對應 unit-06-restful-api 的 /api/members 路由。
 * @property {() => Promise<Array<{id: number, name: string, email: string}>>} list - 取得所有會員
 * @property {(payload: {name: string, email: string}) => Promise<{id: number, name: string, email: string}>} create - 新增一筆會員
 * @property {(id: number) => Promise<void>} remove - 刪除指定 id 的會員
 */
export const memberApi = {
  list: () => apiClient.get('/api/members').then((res) => res.data),
  create: (payload) => apiClient.post('/api/members', payload).then((res) => res.data),
  remove: (id) => apiClient.delete(`/api/members/${id}`),
};
