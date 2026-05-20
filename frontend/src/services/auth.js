import api from './axiosInstance';
import { authMockService } from './mock/auth.mock';

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true';
const formRequestConfig = {
  headers: {
    'Content-Type': 'application/x-www-form-urlencoded',
  },
};

const unwrapResult = (response, fallbackMessage) => {
  const res = response.data;
  if (res.code && res.code !== '200') {
    throw new Error(res.message || fallbackMessage);
  }
  return { data: res.data };
};

// Real implementation
const authRealService = {
  async getCaptcha(phone, deviceId) {
    // 后端接口: /api/users/captcha/generate
    // 参数: deviceId, phone
    // 返回: { data: { key, image (base64), success, message }, code, message }
    const response = await api.post(
      `/api/users/captcha/generate?phone=${phone}&deviceId=${deviceId}`
    );
    return { data: response.data.data };
  },

  async sendCode(phone, deviceId, captchaKey, captcha) {
    // 后端接口: /api/users/sms/send
    // 参数: phone, deviceId, captchaKey, captcha
    const params = new URLSearchParams();
    params.append('phone', phone);
    params.append('deviceId', deviceId);
    params.append('captchaKey', captchaKey);
    params.append('captcha', captcha);
    return unwrapResult(
      await api.post('/api/users/sms/send', params, formRequestConfig),
      '短信验证码发送失败'
    );
  },

  async login(phone, password) {
    const params = new URLSearchParams();
    params.append('phone', phone);
    params.append('password', password);
    return unwrapResult(
      await api.post('/api/users/login', params, formRequestConfig),
      '登录失败'
    );
  },

  async register(phone, code, password, name) {
    const params = new URLSearchParams();
    params.append('phone', phone);
    params.append('code', code);
    params.append('password', password);
    params.append('name', name);
    return unwrapResult(
      await api.post('/api/users/register', params, formRequestConfig),
      '注册失败'
    );
  },

  async refreshToken(refreshToken) {
    const params = new URLSearchParams();
    params.append('refreshToken', refreshToken);
    return unwrapResult(
      await api.post('/api/users/refresh', params, formRequestConfig),
      '登录已失效，请重新登录'
    );
  },

  async logout() {
    return unwrapResult(await api.post('/api/users/logout'), '退出登录失败');
  },

  async getCurrentUser() {
    return unwrapResult(await api.get('/api/users/me'), '获取用户信息失败');
  },

  async wechatLogin(code) {
    return unwrapResult(
      await api.post(`/api/users/wechat/login?code=${code}`),
      '微信登录失败'
    );
  },

  async guestLogin() {
    return unwrapResult(
      await api.post('/api/users/guest/login'),
      '游客登录失败'
    );
  },

  async loginByCode(phone, code) {
    const params = new URLSearchParams();
    params.append('phone', phone);
    params.append('code', code);
    return unwrapResult(
      await api.post('/api/users/login/by-code', params, formRequestConfig),
      '短信登录失败'
    );
  },
};

// Toggle
export const authService = USE_MOCK ? authMockService : authRealService;
