import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import DojoSetup from '@/features/dojo/DojoSetup.vue';
import { dojoApi } from '@/services/api';
import { useDojoStore } from '@/stores/dojo';

vi.mock('@/services/api', () => ({
    dojoApi: {
        getConfig: vi.fn()
    }
}));

describe('DojoSetup.vue', () => {
    const mockConfig = {
        characters: {
            'controller': { name: 'Controller', opening: 'Why?', description: 'Desc' },
            'passive': { name: 'Passive', opening: 'Whatever', description: 'Desc' }
        },
        scenarios: {
            'work': { name: 'Work', opening: 'Deadline', description: 'Desc' }
        }
    };

    beforeEach(() => {
        vi.clearAllMocks();
    });

    const createWrapper = (apiMock = () => { }) => {
        apiMock();
        return mount(DojoSetup, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
    };

    it('renders loading state initially', async () => {
        const wrapper = createWrapper(() => {
            dojoApi.getConfig.mockReturnValue(new Promise(() => { }));
        });
        expect(wrapper.text()).toContain('正在加载配置');
    });

    it('renders config data correctly after loading', async () => {
        const wrapper = createWrapper(() => {
            dojoApi.getConfig.mockResolvedValue(mockConfig);
        });

        await wrapper.vm.$nextTick();
        await new Promise(resolve => setTimeout(resolve, 0));

        expect(wrapper.text()).toContain('性格对手');
        expect(wrapper.text()).toContain('Controller');
        expect(wrapper.text()).toContain('Passive');
    });

    it('switches tabs and selects items', async () => {
        const wrapper = createWrapper(() => {
            dojoApi.getConfig.mockResolvedValue(mockConfig);
        });

        await wrapper.vm.$nextTick();
        await new Promise(resolve => setTimeout(resolve, 0));

        const scenarioTab = wrapper.findAll('button').find(b => b.text().includes('剧本挑战'));
        await scenarioTab.trigger('click');
        expect(wrapper.text()).toContain('Work');

        const scenarioItem = wrapper.findAll('button').find(b => b.text().includes('Work'));
        await scenarioItem.trigger('click');
        expect(wrapper.vm.selectedId).toBe('work');
    });

    it('calls store.configureDojo when start button is clicked', async () => {
        const wrapper = createWrapper(() => {
            dojoApi.getConfig.mockResolvedValue(mockConfig);
        });

        await wrapper.vm.$nextTick();
        await new Promise(resolve => setTimeout(resolve, 0));

        const store = useDojoStore();
        const startBtn = wrapper.find('button.shadow-purple-900\\/40');
        await startBtn.trigger('click');

        expect(store.configureDojo).toHaveBeenCalled();
    });

    it('handles error state', async () => {
        const wrapper = createWrapper(() => {
            dojoApi.getConfig.mockRejectedValue(new Error('Load failed'));
        });

        await wrapper.vm.$nextTick();
        await new Promise(resolve => setTimeout(resolve, 0));

        expect(wrapper.text()).toContain('Load failed');
        const retryBtn = wrapper.findComponent({ name: 'BaseButton' });
        await retryBtn.trigger('click');
        expect(dojoApi.getConfig).toHaveBeenCalledTimes(2);
    });
});
