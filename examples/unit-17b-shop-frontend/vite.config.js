import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // 開發時把 /api 轉給後端，瀏覽器看起來同源，就不會有 CORS 問題
  server: { proxy: { '/api': 'http://localhost:8080' } },
  // 測試設定：用 jsdom 模擬瀏覽器環境（見 TESTING.md）
  test: { environment: 'jsdom', setupFiles: './src/setupTests.js' },
});
