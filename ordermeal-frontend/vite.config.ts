import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// Vite設定: 開發時將/api與/actuator代理至後端spring boot(8080)
export default defineConfig({
  plugins:[react()],
  server: {
    port:5173,
    proxy: {
      '/api':{
        target:'http://localhost:8080',
        changeOrigin:true,
      },
      '/actuator':{
        target:'http://localhost:8080',
        changeOrigin:true
      }
    }
  }
})
