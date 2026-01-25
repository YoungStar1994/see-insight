import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import App from '@/App.vue';
import { useRoute } from 'vue-router';

vi.mock('vue-router', () => ({
    useRoute: vi.fn(),
    RouterView: { template: '<div class="rv-stub"></div>' }
}));

describe('App.vue', () => {
    it('renders correctly', () => {
        useRoute.mockReturnValue({ meta: { hideLayout: false } });
        const wrapper = mount(App, {
            global: {
                stubs: { MainLayout: { template: '<div class="ml-stub"><slot /></div>' }, ToastContainer: true }
            }
        });
        expect(wrapper.find('.ml-stub').exists()).toBe(true);
    });

    it('hides layout', () => {
        useRoute.mockReturnValue({ meta: { hideLayout: true } });
        const wrapper = mount(App, {
            global: {
                stubs: { MainLayout: { template: '<div class="ml-stub"><slot /></div>' }, ToastContainer: true }
            }
        });
        expect(wrapper.find('.ml-stub').exists()).toBe(false);
    });
});
