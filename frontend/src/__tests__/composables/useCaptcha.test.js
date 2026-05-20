import { describe, it, expect, vi, beforeEach } from 'vitest';
import { useCaptcha } from '@/composables/useCaptcha';
import { authService } from '@/services/auth';

vi.mock('@/services/auth', () => ({
  authService: {
    getCaptcha: vi.fn(),
  },
}));

describe('useCaptcha.js', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('refreshes captcha and updates state', async () => {
    const mockData = { data: { image: 'new-img', key: 'new-key' } };
    authService.getCaptcha.mockResolvedValue(mockData);

    const { captchaImage, captchaKey, refreshCaptcha, loading, captchaCode } =
      useCaptcha();

    captchaCode.value = 'old input';
    const refreshPromise = refreshCaptcha('13812345678', 'test-device-1');
    expect(loading.value).toBe(true);

    await refreshPromise;
    expect(loading.value).toBe(false);
    expect(captchaImage.value).toBe('new-img');
    expect(captchaKey.value).toBe('new-key');
    expect(captchaCode.value).toBe('');
  });

  it('handles refresh failure gracefully', async () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    authService.getCaptcha.mockRejectedValue(new Error('Network error'));

    const { refreshCaptcha, loading } = useCaptcha();
    await refreshCaptcha('13812345678', 'test-device-1');

    expect(loading.value).toBe(false);
    expect(consoleSpy).toHaveBeenCalled();
    consoleSpy.mockRestore();
  });

  it('warns and returns when phone or deviceId is missing', async () => {
    const consoleSpy = vi.spyOn(console, 'warn').mockImplementation(() => {});
    const { refreshCaptcha, loading } = useCaptcha();

    await refreshCaptcha('', 'test-device-1');
    expect(consoleSpy).toHaveBeenCalledWith('refreshCaptcha requires phone and deviceId');
    expect(loading.value).toBe(false);

    consoleSpy.mockClear();
    await refreshCaptcha('13812345678', '');
    expect(consoleSpy).toHaveBeenCalledWith('refreshCaptcha requires phone and deviceId');
    expect(loading.value).toBe(false);

    consoleSpy.mockRestore();
  });
});

