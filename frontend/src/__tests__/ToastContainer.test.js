import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import { useToast } from '@/composables/useToast';
import ToastContainer from '@/components/ui/ToastContainer.vue';

describe('ToastContainer.vue', () => {
    it('manages toasts display', async () => {
        const wrapper = mount(ToastContainer, {
            global: {
                plugins: [createTestingPinia({ createSpy: vi.fn, stubActions: false })]
            }
        });

        const { addToast, toasts } = useToast();
        addToast('Test', 'success', 0);
        await wrapper.vm.$nextTick();

        expect(wrapper.text()).toContain('Test');

        // Remove
        toasts.value = [];
        await wrapper.vm.$nextTick();
        expect(wrapper.text()).not.toContain('Test');
    });
});
