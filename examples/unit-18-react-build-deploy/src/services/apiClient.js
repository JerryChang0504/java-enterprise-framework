import axios from 'axios';

// 跟 unit-17 相同的慣例：API 相關的程式碼都放進 services/，
// 元件與頁面不直接 import axios，而是透過這裡集中管理的 client。
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

export const memberApi = {
  list: () => apiClient.get('/api/members').then((res) => res.data),
};
