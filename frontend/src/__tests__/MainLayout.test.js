import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import MainLayout from '@/layouts/MainLayout.vue';
import { useUserStore } from '@/stores/user';

vi.mock('vue-router', () => ({
  useRouter: () => ({ push: vi.fn() }),
  useRoute: () => ({ path: '/decoder' }),
}));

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

describe('MainLayout.vue 100%', () => {
  it('covers everything', async () => {
    const wrapper = mount(MainLayout, {
      global: {
        plugins: [createTestingPinia({ createSpy: vi.fn, stubActions: false })],
        stubs: {
          Eye: { template: '<span />' },
          Shield: { template: '<span />' },
          LayoutDashboard: { template: '<span />' },
          BrainCircuit: { template: '<span />' },
          Settings: { template: '<span />' },
          User: { template: '<span />' },
          X: { template: '<span />' },
          SettingsModal: { template: '<div />' },
        },
      },
    });

    const userStore = useUserStore();
    userStore.setUser({ id: 1, nickname: 'Tester' }, 'token');
    await wrapper.vm.$nextTick();
    expect(wrapper.text()).toContain('Tester');

    // Navigation clicks
    const navBtns = wrapper.findAll('button');
    const dojoBtn = navBtns.find((b) => b.text().includes('社交演练场'));
    await dojoBtn.trigger('click');

    // Settings
    const settingsBtn = navBtns.find((b) => b.text().includes('设置'));
    await settingsBtn.trigger('click');
    expect(wrapper.vm.isSettingsOpen).toBe(true);
  });
});
