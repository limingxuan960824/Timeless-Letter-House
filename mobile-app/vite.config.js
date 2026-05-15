import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from '@vant/auto-import-resolver'

const apiTarget = process.env.TIMELETTER_API_TARGET || 'http://localhost:8082'

export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [VantResolver({ importStyle: true })],
    }),
  ],
  server: { port: 5173, proxy: { '/api': { target: apiTarget, changeOrigin: true } } },
})
