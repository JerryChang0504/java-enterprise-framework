import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],
  // 測試設定：用 jsdom 模擬瀏覽器環境（見 TESTING.md）
  test: {
    environment: 'jsdom',
    setupFiles: './src/setupTests.js',
  },
});
