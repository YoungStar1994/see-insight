import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.see.insight',
  appName: 'See Insight',
  webDir: 'dist',
  server: {
    // 允许明文HTTP流量
    cleartext: true,
    // 使用 HTTP scheme 避免 Mixed Content 问题
    // 这样 WebView 加载为 http://localhost，可以请求 HTTP 后端
    androidScheme: 'http',
    // 允许向后端服务器导航/请求
    allowNavigation: ['http://43.143.243.160:8080/*']
  },
  android: {
    // 允许混合内容 (作为备选)
    allowMixedContent: true
  }
};

export default config;
