import api from './axiosInstance';
import { authMockService } from './mock/auth.mock';

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true';

// Real implementation
const authRealService = {
  async getCaptcha() {
    return api.get('/auth/captcha');
  },

  async sendCode(phone, captchaCode, captchaKey) {
    if (!phone) throw new Error('请输入手机号');
    if (!captchaCode || !captchaKey) throw new Error('请输入图形验证码');
    return api.post('/auth/send-code', { phone, captchaCode, captchaKey });
  },

  async login(phone, code) {
    if (!phone || !code) throw new Error('请输入手机号和验证码');
    return api.post('/auth/login', { phone, code });
  },

  async wechatLogin() {
    return api.get('/auth/wechat/login');
  },

  async guestLogin() {
    return api.post('/auth/guest-login');
  },
};

// Toggle
export const authService = USE_MOCK ? authMockService : authRealService;
