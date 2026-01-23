import axios from 'axios';

const API_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:9080/insight';
const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true';

const apiClient = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const authService = {
  // 获取图形验证码
  async getCaptcha() {
    if (USE_MOCK) {
      console.log('Fetching captcha (MOCK)...');
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            data: {
              key: 'mock-captcha-key-' + Date.now(),
              // 这是一个简单的 Base64 图片示例
              image: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iNDAiPjxyZWN0IHdpZHRoPSIxMDAlIiBoZWlnaHQ9IjEwMCUiIGZpbGw9IiNmM2YzZjMiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzMzMyI+MTIzNDwvdGV4dD48L3N2Zz4='
            }
          })
        }, 500)
      });
    }
    return apiClient.get('/auth/captcha');
  },

  // 发送手机验证码
  async sendCode(phone, captchaCode, captchaKey) {
    if (!phone) {
      throw new Error('请输入手机号');
    }
    if (!captchaCode || !captchaKey) {
      throw new Error('请输入图形验证码');
    }

    if (USE_MOCK) {
      // 模拟验证图形验证码
      if (captchaCode !== '1234') {
        throw new Error('图形验证码错误');
      }
      console.log(`Sending code to ${phone} with captcha ${captchaCode} (MOCK)`);
      return new Promise((resolve) => setTimeout(resolve, 1000));
    }

    return apiClient.post('/auth/send-code', { phone, captchaCode, captchaKey });
  },

  // 手机号验证码登录/注册
  async login(phone, code) {
    if (!phone || !code) {
      throw new Error('请输入手机号和验证码');
    }

    if (USE_MOCK) {
      console.log(`Logging in with ${phone} and ${code} (MOCK)`);
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            data: {
              token: 'mock-token-' + Date.now(),
              user: {
                id: 1,
                name: `User ${phone.slice(-4)}`,
                avatar: 'https://i.pravatar.cc/150?img=3'
              }
            }
          })
        }, 1000)
      });
    }

    return apiClient.post('/auth/login', { phone, code });
  },

  // 微信登录
  async wechatLogin() {
    if (USE_MOCK) {
      console.log('Initiating WeChat login (MOCK)...');
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            data: {
              token: 'mock-wechat-token-' + Date.now(),
              user: {
                id: 2,
                name: 'WeChat User',
                avatar: 'https://i.pravatar.cc/150?img=5'
              }
            }
          })
        }, 1500)
      });
    }
    // 实际微信登录通常需要重定向或特定流程
    return apiClient.get('/auth/wechat/login');
  },

  // 游客登录
  async guestLogin() {
    if (USE_MOCK) {
      console.log('Logging in as guest (MOCK)...');
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            data: {
              token: 'mock-guest-token-' + Date.now(),
              user: {
                id: 0,
                name: 'Guest User',
                avatar: 'https://i.pravatar.cc/150?img=8'
              }
            }
          })
        }, 800)
      });
    }
    return apiClient.post('/auth/guest-login');
  },
};
