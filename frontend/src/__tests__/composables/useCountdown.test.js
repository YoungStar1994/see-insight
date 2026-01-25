import { describe, it, expect, vi, beforeEach } from 'vitest';
import { useCountdown } from '@/composables/useCountdown';
import { mount } from '@vue/test-utils';
import { defineComponent } from 'vue';

describe('useCountdown.js', () => {
    beforeEach(() => {
        vi.useFakeTimers();
    });

    const TestComponent = defineComponent({
        setup() {
            return useCountdown();
        },
        template: '<div>{{ countdown }}</div>'
    });

    it('starts and stops countdown correctly', async () => {
        const wrapper = mount(TestComponent);
        const { startCountdown } = wrapper.vm;

        startCountdown(10);
        await wrapper.vm.$nextTick();
        expect(wrapper.vm.countdown).toBe(10);

        vi.advanceTimersByTime(5000);
        await wrapper.vm.$nextTick();
        expect(wrapper.vm.countdown).toBe(5);

        vi.advanceTimersByTime(5000);
        await wrapper.vm.$nextTick();
        expect(wrapper.vm.countdown).toBe(0);
    });

    it('cleans up timer on unmount', () => {
        const clearIntervalSpy = vi.spyOn(window, 'clearInterval');
        const wrapper = mount(TestComponent);
        wrapper.vm.startCountdown(10);
        wrapper.unmount();
        expect(clearIntervalSpy).toHaveBeenCalled();
    });
});
