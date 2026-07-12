import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 前端独立工程,dev 端口 5173,后端在 8000(CORS 已放开,无需代理)
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    allowedHosts: true,
  },
})
