import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // 測試設定：用 jsdom 模擬瀏覽器環境（見 TESTING.md）
  test: {
    environment: 'jsdom',
    setupFiles: './src/setupTests.js',
  },
  // 如果部署時不是放在網域根目錄，base 需要調整成對應的子路徑，
  // 否則打包後的資源路徑會對不上，載入 dist/ 後會變成空白頁。
  base: '/',
});
