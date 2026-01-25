import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import DojoSetup from '@/features/dojo/DojoSetup.vue';
import { dojoApi } from '@/services/api';

vi.mock('@/services/api', () => ({
    dojoApi: { getConfig: vi.fn() }
}));

describe('DojoSetup.vue Branches', () => {
    it('covers auto-select and traits', async () => {
        const mockConfig = {
            characters: { 'c1': { name: 'C1', traits: ['T1'] } },
            scenarios: {}
        };
        dojoApi.getConfig.mockResolvedValue(mockConfig);

        const wrapper = mount(DojoSetup, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false,
                    initialState: { dojo: { currentConfig: { characterId: 'non-existent' } } }
                })]
            }
        });

        await wrapper.vm.$nextTick();
        await new Promise(r => setTimeout(r, 0));

        expect(wrapper.vm.selectedId).toBe('c1');
        expect(wrapper.text()).toContain('# T1');
    });

    it('handles error retry', async () => {
        dojoApi.getConfig.mockRejectedValueOnce(new Error('fail')).mockResolvedValueOnce({ characters: {}, scenarios: {} });
        const wrapper = mount(DojoSetup, {
            global: { plugins: [createTestingPinia({ createSpy: vi.fn })] }
        });
        await wrapper.vm.$nextTick();
        await new Promise(r => setTimeout(r, 0));

        expect(wrapper.text()).toContain('fail');
        await wrapper.findComponent({ name: 'BaseButton' }).trigger('click');
        expect(dojoApi.getConfig).toHaveBeenCalled();
    });
});
