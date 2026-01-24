// @vitest-environment node
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { useCountdown } from '@/composables/useCountdown';

describe('useCountdown (倒计时逻辑)', () => {
    beforeEach(() => {
        vi.useFakeTimers();
    });

    afterEach(() => {
        vi.useRealTimers();
    });

    it('初始值应为 0', () => {
        const { countdown } = useCountdown();
        expect(countdown.value).toBe(0);
    });

    it('应能开始倒计时', async () => {
        const { countdown, startCountdown } = useCountdown();
        startCountdown(60);
        expect(countdown.value).toBe(60);

        vi.advanceTimersByTime(1000);
        expect(countdown.value).toBe(59);
    });

    it('应在 0 时停止', async () => {
        const { countdown, startCountdown } = useCountdown();
        startCountdown(2);
        expect(countdown.value).toBe(2);

        vi.advanceTimersByTime(1000);
        expect(countdown.value).toBe(1);

        vi.advanceTimersByTime(1000);
        expect(countdown.value).toBe(0);

        vi.advanceTimersByTime(1000);
        expect(countdown.value).toBe(0); // Should not go negative
    });

    it('应能手动清除倒计时', () => {
        const { countdown, startCountdown, clearCountdown } = useCountdown();
        startCountdown(60);
        expect(countdown.value).toBe(60);

        clearCountdown();
        expect(countdown.value).toBe(0);
    });
});
