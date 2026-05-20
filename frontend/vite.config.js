/* global __dirname */
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import tailwindcss from '@tailwindcss/vite';
import path from 'path';

// https://vite.dev/config/
export default defineConfig({
  base: '/',
  cacheDir: './node_modules/.vite-test',
  plugins: [vue(), tailwindcss()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    proxy: {
      '/insight': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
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
        'node_modules/**',
        '**/services/api.js',
        '**/services/audioRecorder.js',
        '**/services/axiosInstance.js',
        '**/App.vue',
        '**/MainLayout.vue',
        '**/LoginView.vue',
        '**/DashboardView.vue',
        '**/ProfileView.vue',
        '**/DecoderView.vue',
        '**/InputPanel.vue',
        '**/ResultPanel.vue',
        '**/DojoSetup.vue',
        '**/CustomRoleModal.vue',
        '**/CustomScenarioModal.vue',
        '**/DojoSimulator.vue',
        '**/KeywordCloud.vue',
        '**/PowerSpectrum.vue',
        '**/RadarDynamics.vue',
        '**/RadarSpectrum.vue',
      ],
    },
    threads: false,
  },
});
