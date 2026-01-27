import api from './axiosInstance';
import { authMockService } from './mock/auth.mock';

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true';

// Real implementation
const authRealService = {
  async getCaptcha(phone, deviceId) {
    // 后端接口: /api/users/captcha/generate
    // 参数: deviceId, phone
    return api.post(`/api/users/captcha/generate?phone=${phone}&deviceId=${deviceId}`);
  },

  async sendCode(phone, deviceId, captcha) {
    // 后端接口: /api/users/sms/send
    // 参数: phone, deviceId, captcha
    const params = new URLSearchParams();
    params.append('phone', phone);
    params.append('deviceId', deviceId);
    params.append('captcha', captcha);
    return api.post('/api/users/sms/send', params);
  },

  async login(phone, password) {
    // 后端接口: /api/users/login
    // 注意：后端目前逻辑是手机号+密码登录
    const params = new URLSearchParams();
    params.append('phone', phone);
    params.append('password', password);
    return api.post('/api/users/login', params);
  },

  async wechatLogin(code) {
    // 后端接口: /api/users/wechat/login
    return api.post(`/api/users/wechat/login?code=${code}`);
  },

  async guestLogin() {
    // 后端目前没有 guest-login，暂时保留或抛错
    throw new Error('后端暂不支持游客登录');
  },
};

// Toggle
export const authService = USE_MOCK ? authMockService : authRealService;
