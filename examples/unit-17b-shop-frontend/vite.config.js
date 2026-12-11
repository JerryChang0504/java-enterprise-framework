import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

/**
 * Vite 設定。依 --mode 載入 .env.mock / .env.api：
 *   npm run dev      → mock 模式（內建假後端）
 *   npm run dev:api  → api 模式（/api 代理到 VITE_API_TARGET，預設 http://localhost:8080）
 */
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  return {
    plugins: [react()],
    server: { proxy: { '/api': env.VITE_API_TARGET || 'http://localhost:8080' } },
    // 測試設定：用 jsdom 模擬瀏覽器環境（見 TESTING.md）
    test: { environment: 'jsdom', setupFiles: './src/setupTests.js' },
  };
});
