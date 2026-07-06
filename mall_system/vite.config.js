import { fileURLToPath, URL } from 'node:url'
import path from 'path'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/auth': {
        target: 'http://localhost:8080', // 修改为Spring Boot默认端口
        changeOrigin: true
      },
      '/auth/user/info': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/auth/user': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/category': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/product': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/product/pic': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/productpic': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/avatar': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/dashboard': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/user': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/user/, '/user')
      },
      '/favorite': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/favorite/, '/favorite')
      },
      '/carousel': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/recommend': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/cart': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/cart/, '/cart')
      },
      '/api/address': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/address/, '/address')
      },
      '/api/mall/orders': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/mall\/orders/, '/api/orders')
      },
      '/api/orders': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/orders/, '/api/orders')
      },
      '/api/product': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/price-prediction': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/price-prediction/, '/api/price-prediction')
      },
      '/api/pay': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/pay-success': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/pay-fail': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/orders-list': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/article': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/upload': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/notice': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/admin/reviews': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/mall/reviews': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/spark': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
