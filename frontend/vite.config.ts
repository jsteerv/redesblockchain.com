import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// La SPA se publica bajo /admin y se sirve desde Spring Boot (mismo origen, sin CORS).
export default defineConfig({
  plugins: [react()],
  base: '/admin/',
  build: {
    outDir: 'dist',
    sourcemap: false,
  },
  server: {
    port: 5173,
    proxy: {
      '/api': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
})
