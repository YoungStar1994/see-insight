import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  base: '/',
  cacheDir: './node_modules/.vite-test',
  plugins: [
    vue(),
    tailwindcss(),
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  server: {
    proxy: {
      '/insight': {
        target: 'http://43.143.243.160:8080',
        changeOrigin: true,
      },
      '/api': {
        target: 'http://43.143.243.160:8080',
        changeOrigin: true,
      }
    }
  },
  test: {
    environment: 'happy-dom',
    include: ['src/**/*.test.{js,ts}'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      reportsDirectory: './coverage',
      exclude: [
        'src/__tests__/**',
        'src/main.js',
        '**/*.test.js',
        '**/*.config.js',
        '.agent/**',
        'dist/**',
        'node_modules/**'
      ]
    },
    poolOptions: {
      threads: {
        singleThread: true
      }
    }
  }
})
