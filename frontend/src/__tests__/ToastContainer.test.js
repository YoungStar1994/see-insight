import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import { useToast } from '@/composables/useToast';
import ToastContainer from '@/components/ui/ToastContainer.vue';

describe('ToastContainer.vue', () => {
  it('manages toasts display', async () => {
    const wrapper = mount(ToastContainer, {
      global: {
        plugins: [createTestingPinia({ createSpy: vi.fn, stubActions: false })],
      },
    });

    const { addToast, toasts } = useToast();
    toasts.value = [];
    addToast('Test', 'success', 0);
    await wrapper.vm.$nextTick();

    expect(wrapper.text()).toContain('Test');

    // Remove
    toasts.value = [];
    await wrapper.vm.$nextTick();
    expect(wrapper.text()).not.toContain('Test');
  });

  it('renders and interacts with other types of toasts (error, warning, info)', async () => {
    const wrapper = mount(ToastContainer, {
      global: {
        plugins: [createTestingPinia({ createSpy: vi.fn, stubActions: false })],
        stubs: {
          X: { template: '<span />' }
        }
      },
    });

    const { addToast, toasts } = useToast();
    toasts.value = []; // clear first

    addToast('ErrorMsg', 'error', 0);
    addToast('WarnMsg', 'warning', 0);
    addToast('InfoMsg', 'info', 0);
    await wrapper.vm.$nextTick();

    expect(wrapper.text()).toContain('ErrorMsg');
    expect(wrapper.text()).toContain('WarnMsg');
    expect(wrapper.text()).toContain('InfoMsg');

    // Click whole toast to remove it
    const errorToast = wrapper.findAll('.cursor-pointer').at(0);
    await errorToast.trigger('click');

    // Click close button of warning toast
    const warnClose = wrapper.findAll('button').at(1);
    await warnClose.trigger('click');
  });
});
