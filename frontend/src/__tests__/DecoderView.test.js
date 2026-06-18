import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import DecoderView from '../features/decoder/DecoderView.vue';
import { useDecoderStore } from '../stores/decoder';
import { analyzeApi } from '../services/api';
import InputPanel from '../features/decoder/components/InputPanel.vue';
import HistoryPanel from '../features/decoder/components/HistoryPanel.vue';

// Mock localStorage
const localStorageMock = (() => {
  let store = {};
  return {
    getItem: vi.fn((key) => store[key] || null),
    setItem: vi.fn((key, value) => {
      store[key] = value.toString();
    }),
    removeItem: vi.fn((key) => {
      delete store[key];
    }),
    clear: vi.fn(() => {
      store = {};
    }),
  };
})();
Object.defineProperty(window, 'localStorage', { value: localStorageMock });

// Mock the API service
vi.mock('../services/api', () => ({
  analyzeApi: {
    analyze: vi.fn(),
  },
}));

describe('DecoderView.vue', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders correctly', () => {
    const wrapper = mount(DecoderView, {
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
      },
    });

    expect(wrapper.text()).toContain('关系透镜');
    expect(wrapper.findComponent(InputPanel).exists()).toBe(true);
  });

  it('handles analysis success', async () => {
    const wrapper = mount(DecoderView, {
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
      },
    });

    const store = useDecoderStore();
    expect(store.isAnalyzing).toBe(false);

    const mockResult = { powerBalance: { user: 10, opponent: 90 } };
    analyzeApi.analyze.mockResolvedValue({ result: mockResult });

    await wrapper
      .findComponent(InputPanel)
      .vm.$emit('update:inputContent', 'test input');
    await wrapper.findComponent(InputPanel).vm.$emit('analyze');

    expect(store.setAnalyzing).toHaveBeenCalledWith(true);
    await new Promise(process.nextTick);

    expect(analyzeApi.analyze).toHaveBeenCalledWith(
      'test input',
      '一般人际关系'
    );
    expect(store.addToHistory).toHaveBeenCalled();
    expect(store.setAnalyzing).toHaveBeenCalledWith(false);
  });

  it('handles analysis error', async () => {
    const wrapper = mount(DecoderView, {
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
      },
    });
    const store = useDecoderStore();

    analyzeApi.analyze.mockRejectedValue(new Error('API Failure'));

    await wrapper
      .findComponent(InputPanel)
      .vm.$emit('update:inputContent', 'test failure');
    await wrapper.findComponent(InputPanel).vm.$emit('analyze');

    expect(store.setAnalyzing).toHaveBeenCalledWith(true);
    await new Promise(process.nextTick);

    expect(store.setError).toHaveBeenCalledWith('API Failure');
    expect(store.setAnalyzing).toHaveBeenCalledWith(false);
  });

  it('clears history', async () => {
    const wrapper = mount(DecoderView, {
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
      },
    });
    const store = useDecoderStore();

    const historyPanelComp = wrapper.findComponent(HistoryPanel);
    await historyPanelComp.vm.$emit('clear');

    expect(store.clearHistory).toHaveBeenCalled();
  });

  it('loads from history', async () => {
    const wrapper = mount(DecoderView, {
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
      },
    });
    const store = useDecoderStore();

    const historyItem = {
      id: 1,
      content: 'historical content',
      result: { powerBalance: { user: 50, opponent: 50 } },
      timestamp: new Date().toLocaleString(),
    };

    const historyPanelComp = wrapper.findComponent(HistoryPanel);
    await historyPanelComp.vm.$emit('select', historyItem);

    expect(wrapper.findComponent(InputPanel).props('inputContent')).toBe(
      'historical content'
    );
    expect(store.addToHistory).toHaveBeenCalled();
  });

  it('keeps input after analysis failure so user can retry', async () => {
    const wrapper = mount(DecoderView, {
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
      },
    });
    const store = useDecoderStore();

    analyzeApi.analyze.mockRejectedValueOnce(new Error('Temporary failure'));
    await wrapper
      .findComponent(InputPanel)
      .vm.$emit('update:inputContent', 'retry text');
    await wrapper.findComponent(InputPanel).vm.$emit('analyze');
    await new Promise(process.nextTick);

    expect(store.setError).toHaveBeenCalledWith('Temporary failure');
    expect(wrapper.findComponent(InputPanel).props('inputContent')).toBe(
      'retry text'
    );

    analyzeApi.analyze.mockResolvedValueOnce({
      result: { analysisSummary: 'ok' },
    });
    await wrapper.findComponent(InputPanel).vm.$emit('analyze');
    await new Promise(process.nextTick);

    expect(analyzeApi.analyze).toHaveBeenLastCalledWith(
      'retry text',
      '一般人际关系'
    );
  });
});
