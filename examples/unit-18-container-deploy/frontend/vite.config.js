import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

/**
 * Vite 設定。
 * - dev：把 /api、/swagger-ui 轉送到本機後端 8080（不需要處理 CORS）
 * - 容器：由 nginx 做同樣的轉送（見 nginx.conf）
 */
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/setupTests.js',
  },
})
