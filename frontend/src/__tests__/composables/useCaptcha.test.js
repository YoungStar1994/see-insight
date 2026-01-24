// @vitest-environment node
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { useCaptcha } from '@/composables/useCaptcha';
import { authService } from '@/services/auth';

// Mock authService
vi.mock('@/services/auth', () => ({
    authService: {
        getCaptcha: vi.fn()
    }
}));

describe('useCaptcha (验证码逻辑)', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it('应能成功获取验证码', async () => {
        const mockData = {
            image: 'base64image',
            key: 'captchaKey123'
        };
        authService.getCaptcha.mockResolvedValue({ data: mockData });

        const { captchaImage, captchaKey, refreshCaptcha, loading } = useCaptcha();

        expect(loading.value).toBe(false);

        const promise = refreshCaptcha();
        expect(loading.value).toBe(true);

        await promise;

        expect(loading.value).toBe(false);
        expect(captchaImage.value).toBe(mockData.image);
        expect(captchaKey.value).toBe(mockData.key);
    });

    it('应能处理获取失败的情况', async () => {
        const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => { });
        authService.getCaptcha.mockRejectedValue(new Error('Network error'));

        const { captchaImage, captchaKey, refreshCaptcha, loading } = useCaptcha();

        await refreshCaptcha();

        expect(loading.value).toBe(false);
        expect(captchaImage.value).toBe('');
        expect(captchaKey.value).toBe('');
        expect(consoleSpy).toHaveBeenCalled();

        consoleSpy.mockRestore();
    });
});
