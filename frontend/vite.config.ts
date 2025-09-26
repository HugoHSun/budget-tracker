import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

export default defineConfig(({ mode }) => {
  // load .env files + process.env; third arg '' lets us read any key
  const env = loadEnv(mode, process.cwd(), 'VITE_')

  const PORT = Number(env.VITE_DEV_PORT ?? 5173);

  return {
    plugins: [react()],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, './src'),
      },
    },
    server: {
      port: PORT,
      watch: {
        usePolling: true,      // <--- enable polling
        interval: 100           // optional: check every 100ms (default is 100)
      },
    },
  }
})
