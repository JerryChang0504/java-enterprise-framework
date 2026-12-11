import { execSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

/** 讀 package.json 的版本號。 */
const pkg = JSON.parse(readFileSync(new URL('./package.json', import.meta.url), 'utf-8'));

/**
 * 取得目前 git 的短 commit 編號；沒有 git（例如下載 zip）時回傳 'unknown'。
 * @returns {string} 短 commit 編號
 */
function gitCommit() {
  try {
    return execSync('git rev-parse --short HEAD', { stdio: ['ignore', 'pipe', 'ignore'] }).toString().trim();
  } catch {
    return 'unknown';
  }
}

/**
 * Vite 設定。依 --mode 載入 .env.mock / .env.api：
 *   npm run dev      → mock 模式（內建假後端）
 *   npm run dev:api  → api 模式（/api 代理到 VITE_API_TARGET，預設 http://localhost:8080）
 * 並在建置時把版本號、git commit、建置時間注入前端（頁尾顯示）。
 */
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  return {
    plugins: [react()],
    define: {
      __APP_VERSION__: JSON.stringify(pkg.version),
      __GIT_COMMIT__: JSON.stringify(gitCommit()),
      __BUILD_TIME__: JSON.stringify(new Date().toISOString()),
    },
    server: { proxy: { '/api': env.VITE_API_TARGET || 'http://localhost:8080' } },
    // 測試設定：用 jsdom 模擬瀏覽器環境（見 TESTING.md）
    test: { environment: 'jsdom', setupFiles: './src/setupTests.js' },
  };
});
