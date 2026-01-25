import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import SettingsModal from '@/components/SettingsModal.vue';
import { useAppStore } from '@/stores/app';
import { vi } from 'vitest';

describe('SettingsModal.vue', () => {
    const createWrapper = (props = { isOpen: true }) => {
        return mount(SettingsModal, {
            props,
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
    };

    it('renders when isOpen is true', () => {
        const wrapper = createWrapper();
        expect(wrapper.find('h2').text()).toBe('设置');
    });

    it('does not render when isOpen is false', () => {
        const wrapper = createWrapper({ isOpen: false });
        expect(wrapper.find('h2').exists()).toBe(false);
    });

    it('updates theme when a theme button is clicked', async () => {
        const wrapper = createWrapper();
        const appStore = useAppStore();
        const darkBtn = wrapper.findAll('button').find(b => b.text().includes('深色模式'));
        await darkBtn.trigger('click');
        expect(appStore.theme).toBe('dark');
    });

    it('emits close event when close button or backdrop is clicked', async () => {
        const wrapper = createWrapper();
        await wrapper.find('button .lucide-x').element.parentElement.click();
        expect(wrapper.emitted()).toHaveProperty('close');
    });
});
