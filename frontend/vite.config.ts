import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const amapKey = (env.VITE_AMAP_JS_KEY || '').trim()
  const amapSecurityCode = (env.VITE_AMAP_SECURITY_CODE || '').trim()

  if (amapKey && !amapSecurityCode) {
    console.warn('[bookloop] VITE_AMAP_JS_KEY 已配置，但 VITE_AMAP_SECURITY_CODE 为空；高德 JS API 可能无法正常工作。')
  }

  return {
    plugins: [
      vue(),
      {
        // 只有配置了高德 Key 时才向 HTML 注入地图脚本，避免在公开仓库中写入密钥，
        // 也避免未配置地图时页面请求一个无效脚本。
        name: 'bookloop-conditional-amap',
        transformIndexHtml() {
          if (!amapKey) return []
          return [
            {
              tag: 'script',
              children: `window._AMapSecurityConfig = ${JSON.stringify({ securityJsCode: amapSecurityCode })};`,
              injectTo: 'head',
            },
            {
              tag: 'script',
              attrs: {
                src: `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(amapKey)}`,
              },
              injectTo: 'head',
            },
          ]
        },
      },
    ],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
      },
    },
    server: {
      port: 5000,
      proxy: {
        // 开发环境：前端 /api 请求会代理到本地 Spring Boot 服务
        '/api': {
          target: 'http://localhost:8080',
          changeOrigin: true,
          rewrite: (path) => path,
        },
        '/admin': {
          target: 'http://localhost:8080',
          changeOrigin: true,
          rewrite: (path) => path,
        },
      },
    },
  }
})
