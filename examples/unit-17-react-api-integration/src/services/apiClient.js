import axios from 'axios';

// 集中管理 Base URL 與共用設定，所有 API 呼叫都透過這個 apiClient，
// 而不是每個元件各自寫一次 axios.get(完整網址)。
//
// Vite 只會把「VITE_」開頭的環境變數打包進前端程式碼（這是刻意的安全設計），
// 請見專案根目錄的 .env.example。
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

// 對應 unit-06-restful-api 的 /api/members 路由
export const memberApi = {
  list: () => apiClient.get('/api/members').then((res) => res.data),
  create: (payload) => apiClient.post('/api/members', payload).then((res) => res.data),
  remove: (id) => apiClient.delete(`/api/members/${id}`),
};
