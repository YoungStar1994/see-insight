import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import DecoderView from '../features/decoder/DecoderView.vue';
import { useDecoderStore } from '../stores/decoder';
import { analyzeApi } from '../services/api';
import InputPanel from '../features/decoder/components/InputPanel.vue';
import HistoryPanel from '../features/decoder/components/HistoryPanel.vue';

// Mock the API service
vi.mock('../services/api', () => ({
    analyzeApi: {
        analyze: vi.fn()
    }
}));

describe('DecoderView.vue', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it('renders correctly', () => {
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });

        expect(wrapper.text()).toContain('关系透镜');
        expect(wrapper.findComponent(InputPanel).exists()).toBe(true);
    });

    it('handles analysis success', async () => {
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });

        const store = useDecoderStore();
        expect(store.isAnalyzing).toBe(false);

        const mockResult = { powerBalance: { user: 10, opponent: 90 } };
        analyzeApi.analyze.mockResolvedValue({ result: mockResult });

        await wrapper.findComponent(InputPanel).vm.$emit('update:inputContent', 'test input');
        await wrapper.findComponent(InputPanel).vm.$emit('analyze');

        expect(store.setAnalyzing).toHaveBeenCalledWith(true);
        await new Promise(process.nextTick);

        expect(analyzeApi.analyze).toHaveBeenCalledWith('test input', '一般人际关系');
        expect(store.addToHistory).toHaveBeenCalled();
        expect(store.setAnalyzing).toHaveBeenCalledWith(false);
    });

    it('handles analysis error', async () => {
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
        const store = useDecoderStore();

        analyzeApi.analyze.mockRejectedValue(new Error('API Failure'));

        await wrapper.findComponent(InputPanel).vm.$emit('update:inputContent', 'test failure');
        await wrapper.findComponent(InputPanel).vm.$emit('analyze');

        expect(store.setAnalyzing).toHaveBeenCalledWith(true);
        await new Promise(process.nextTick);

        expect(store.setError).toHaveBeenCalledWith('API Failure');
        expect(store.setAnalyzing).toHaveBeenCalledWith(false);
    });

    it('clears history', async () => {
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
        const store = useDecoderStore();

        const historyPanelComp = wrapper.findComponent(HistoryPanel);
        await historyPanelComp.vm.$emit('clear');

        expect(store.clearHistory).toHaveBeenCalled();
    });

    it('starts audio simulation', async () => {
        vi.useFakeTimers();
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
        const store = useDecoderStore();

        await wrapper.findComponent(InputPanel).vm.$emit('startAudio');

        vi.advanceTimersByTime(3000);
        await wrapper.vm.$nextTick();

        expect(wrapper.findComponent(InputPanel).props('inputContent')).toContain('（带着哭腔）你怎么总是这么晚才回消息？');
        expect(store.setAnalyzing).toHaveBeenCalledWith(true);
        vi.useRealTimers();
    });

    it('starts image simulation', async () => {
        vi.useFakeTimers();
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
        const store = useDecoderStore();

        await wrapper.findComponent(InputPanel).vm.$emit('startImage');

        vi.advanceTimersByTime(2500);
        await wrapper.vm.$nextTick();

        expect(wrapper.findComponent(InputPanel).props('inputContent')).toContain('A: 明晚一起吃个饭？');
        expect(store.setAnalyzing).toHaveBeenCalledWith(true);
        vi.useRealTimers();
    });

    it('loads from history', async () => {
        const wrapper = mount(DecoderView, {
            global: {
                plugins: [createTestingPinia({
                    createSpy: vi.fn,
                    stubActions: false
                })]
            }
        });
        const store = useDecoderStore();

        const historyItem = {
            id: 1,
            content: 'historical content',
            result: { powerBalance: { user: 50, opponent: 50 } },
            timestamp: new Date().toLocaleString()
        };

        const historyPanelComp = wrapper.findComponent(HistoryPanel);
        await historyPanelComp.vm.$emit('select', historyItem);

        expect(wrapper.findComponent(InputPanel).props('inputContent')).toBe('historical content');
        expect(store.addToHistory).toHaveBeenCalled();
    });
});
