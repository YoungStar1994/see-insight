import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import DojoSimulator from '@/features/dojo/DojoSimulator.vue';
import { dojoApi, historyApi } from '@/services/api';
import { useDojoStore } from '@/stores/dojo';
import BaseInput from '@/components/ui/BaseInput.vue';

vi.mock('@/services/api', () => ({
  dojoApi: {
    getConfig: vi.fn().mockResolvedValue({
      characters: {
        controller: { name: 'Test', opening: 'Hi', description: 'Test' },
      },
      scenarios: {},
      customRoles: [],
      customScenarios: [],
    }),
    sendMessage: vi.fn(),
    createCustomRole: vi.fn(),
    getCustomRoles: vi.fn().mockResolvedValue([]),
    createCustomScenario: vi.fn(),
    getCustomScenarios: vi.fn().mockResolvedValue([]),
  },
  historyApi: {
    getDojoHistoryList: vi.fn().mockResolvedValue({ list: [] }),
    saveDojoHistory: vi.fn(),
  },
}));

window.HTMLElement.prototype.scrollTo = vi.fn();

describe('DojoSimulator.vue', () => {
  let store;

  beforeEach(() => {
    vi.clearAllMocks();
    historyApi.saveDojoHistory.mockResolvedValue({ id: 1 });
  });

  const createWrapper = (state = {}) => {
    const pinia = createTestingPinia({
      createSpy: vi.fn,
      stubActions: false,
      initialState: {
        dojo: {
          isConfigured: true,
          currentConfig: { name: 'Test', opening: 'Initial' },
          messages: [{ role: 'assistant', content: 'Initial' }],
          ...state,
        },
      },
    });
    store = useDojoStore();
    return mount(DojoSimulator, {
      global: {
        plugins: [pinia],
      },
    });
  };

  it('renders and sends message', async () => {
    const wrapper = createWrapper();
    dojoApi.sendMessage.mockResolvedValue({
      reply: 'R',
      feedback: { score: 50 },
    });

    const input = wrapper.findComponent(BaseInput);
    await input.vm.$emit('update:modelValue', 'msg');
    await wrapper.find('form').trigger('submit');

    expect(store.addMessage).toHaveBeenCalled();
    await new Promise((r) => setTimeout(r, 0));
    expect(store.setTyping).toHaveBeenCalledWith(false);
  });

  it('handles different stress levels', () => {
    const wrapper = createWrapper({
      messages: [{ role: 'assistant', content: 'A', feedback: { score: 10 } }],
    });
    expect(wrapper.vm.getStressLevel).toBe('high');

    const lowWrapper = createWrapper({
      messages: [{ role: 'assistant', content: 'A', feedback: { score: 90 } }],
    });
    expect(lowWrapper.vm.getStressLevel).toBe('low');
  });

  it('shows error on failure', async () => {
    const wrapper = createWrapper();
    dojoApi.sendMessage.mockRejectedValue(new Error('fail'));
    await wrapper.findComponent(BaseInput).vm.$emit('update:modelValue', 'msg');
    await wrapper.find('form').trigger('submit');
    await new Promise((r) => setTimeout(r, 0));
    expect(wrapper.text()).toContain('fail');
  });

  it('exits and resets', async () => {
    const wrapper = createWrapper();
    window.confirm = vi.fn(() => true);
    await wrapper.find('button[title="重置"]').trigger('click');
    expect(store.resetDojo).toHaveBeenCalled();
    await wrapper.find('button[title="退出演练"]').trigger('click');
    expect(store.exitDojo).toHaveBeenCalled();
  });
});
