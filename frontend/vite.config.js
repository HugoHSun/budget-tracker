/// <reference types="node" />
import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ mode }) => {
  // load .env files + process.env; third arg '' lets us read any key
  const env = loadEnv(mode, process.cwd(), '')
  const target = env.VITE_PROXY_TARGET || 'http://localhost:8080'

  return {
    plugins: [react()],
    server: {
      proxy: {
        '/api': {
          target,
          changeOrigin: true,
        },
      },
      watch: {
        usePolling: true,      // <--- enable polling
        interval: 100           // optional: check every 100ms (default is 100)
      },
    },
  }
})
