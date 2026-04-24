import { ref } from 'vue';
import { authService } from '../services/auth';

export function useCaptcha() {
  const captchaCode = ref('');
  const captchaImage = ref('');
  const captchaKey = ref('');
  const loading = ref(false);

  /**
   * 刷新验证码
   * @param {string} phone 手机号
   * @param {string} deviceId 设备唯一标识
   */
  const refreshCaptcha = async (phone, deviceId) => {
    if (!phone || !deviceId) {
      console.warn('refreshCaptcha requires phone and deviceId');
      return;
    }
    loading.value = true;
    try {
      const res = await authService.getCaptcha(phone, deviceId);
      captchaImage.value = res.data.image;
      captchaKey.value = res.data.key;
      captchaCode.value = ''; // clear input on refresh
    } catch (error) {
      console.error('Failed to fetch captcha', error);
    } finally {
      loading.value = false;
    }
  };

  return {
    captchaCode,
    captchaImage,
    captchaKey,
    refreshCaptcha,
    loading,
  };
}
