import { describe, it, expect, vi, beforeEach } from 'vitest';
import { useCaptcha } from '@/composables/useCaptcha';
import { authService } from '@/services/auth';

vi.mock('@/services/auth', () => ({
    authService: {
        getCaptcha: vi.fn()
    }
}));

describe('useCaptcha.js', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it('refreshes captcha and updates state', async () => {
        const mockData = { data: { image: 'new-img', key: 'new-key' } };
        authService.getCaptcha.mockResolvedValue(mockData);

        const { captchaImage, captchaKey, refreshCaptcha, loading, captchaCode } = useCaptcha();

        captchaCode.value = 'old input';
        const refreshPromise = refreshCaptcha();
        expect(loading.value).toBe(true);

        await refreshPromise;
        expect(loading.value).toBe(false);
        expect(captchaImage.value).toBe('new-img');
        expect(captchaKey.value).toBe('new-key');
        expect(captchaCode.value).toBe('');
    });

    it('handles refresh failure gracefully', async () => {
        const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => { });
        authService.getCaptcha.mockRejectedValue(new Error('Network error'));

        const { refreshCaptcha, loading } = useCaptcha();
        await refreshCaptcha();

        expect(loading.value).toBe(false);
        expect(consoleSpy).toHaveBeenCalled();
        consoleSpy.mockRestore();
    });
});
