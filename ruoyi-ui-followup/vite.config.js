import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  return {
    plugins: [
      vue(),
      // Element Plus 按需引入（样式已在 main.js 全量引入 CSS，此处只按需引入组件 JS）
      AutoImport({ resolvers: [ElementPlusResolver({ importStyle: false })], dts: false }),
      Components({ resolvers: [ElementPlusResolver({ importStyle: false })], dts: false })
    ],
    build: { chunkSizeWarningLimit: 600 },
    server: {
      port: 5173,
      proxy: { '/dev-api': { target: env.VITE_API_TARGET || 'http://localhost:8080', changeOrigin: true, rewrite: (p) => p.replace(/^\/dev-api/, '') } }
    }
  }
})
