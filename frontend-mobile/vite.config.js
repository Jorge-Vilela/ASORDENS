import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'MOBILE_API_PROXY_TARGET')

  return {
    server: {
      proxy: {
        '/api': {
          target: env.MOBILE_API_PROXY_TARGET || 'http://127.0.0.1:8081',
          changeOrigin: true
        }
      }
    }
  }
})
