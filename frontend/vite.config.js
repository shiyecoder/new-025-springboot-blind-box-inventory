import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// 通道 3：后端 8082，前端 5172（见 pipeline/RUN_PROMPT.md 第 0 节通道表）
// 8082 被其它进程占用时，可用 API_TARGET 临时指向本通道备用端口（如 8092），
// 默认值仍是 8082，不改变正常启动行为。
const API_TARGET = process.env.API_TARGET || 'http://127.0.0.1:8082'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': path.resolve(__dirname, 'src') }
  },
  server: {
    host: '0.0.0.0',
    port: 5172,
    strictPort: true,
    proxy: {
      '/api': { target: API_TARGET, changeOrigin: true },
      '/uploads': { target: API_TARGET, changeOrigin: true }
    }
  },
  build: {
    outDir: 'dist',
    chunkSizeWarningLimit: 1800
  }
})
