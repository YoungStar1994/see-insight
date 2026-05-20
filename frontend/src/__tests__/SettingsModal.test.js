import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import SettingsModal from '@/components/SettingsModal.vue';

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

describe('SettingsModal.vue', () => {
  const createWrapper = (props = { isOpen: true }) => {
    return mount(SettingsModal, {
      props,
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
            stubActions: false,
          }),
        ],
        stubs: {
          X: { template: '<span />' },
        },
      },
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

  it('emits close event when close button or backdrop is clicked', async () => {
    const wrapper = createWrapper();
    const closeButton = wrapper.findAll('button').at(0);
    await closeButton.trigger('click');
    expect(wrapper.emitted()).toHaveProperty('close');

    const backdrop = wrapper.find('.bg-slate-950\\/60');
    await backdrop.trigger('click');
    expect(wrapper.emitted().close.length).toBe(2);
  });
});
