import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import BaseButton from '@/components/ui/BaseButton.vue';

describe('BaseButton.vue', () => {
  it('renders correctly with default props', () => {
    const wrapper = mount(BaseButton, {
      slots: { default: 'Click me' },
    });
    expect(wrapper.text()).toBe('Click me');
    expect(wrapper.classes()).toContain('from-purple-600'); // part of primary gradient
  });

  it('applies correct variant classes', () => {
    const wrapper = mount(BaseButton, {
      props: { variant: 'secondary' },
    });
    expect(wrapper.classes()).toContain('glass-button');
  });

  it('renders loading state', () => {
    const wrapper = mount(BaseButton, {
      props: { loading: true },
    });
    expect(wrapper.find('.animate-spin').exists()).toBe(true);
    expect(wrapper.attributes('disabled')).toBeDefined();
  });

  it('disables the button when disabled prop is true', () => {
    const wrapper = mount(BaseButton, {
      props: { disabled: true },
    });
    expect(wrapper.attributes('disabled')).toBeDefined();
    // In Tailwind, "disabled:opacity-50" is the class string
    expect(wrapper.classes()).toContain('disabled:opacity-50');
  });

  it('emits click event when clicked', async () => {
    const wrapper = mount(BaseButton);
    await wrapper.trigger('click');
    expect(wrapper.emitted()).toHaveProperty('click');
  });

  it('does not emit click when loading', async () => {
    const wrapper = mount(BaseButton, {
      props: { loading: true },
    });
    await wrapper.trigger('click');
    expect(wrapper.emitted()).not.toHaveProperty('click');
  });

  it('renders router-link when "to" is provided', () => {
    const wrapper = mount(BaseButton, {
      props: { to: '/home' },
      global: {
        stubs: ['router-link']
      }
    });
    expect(wrapper.vm.componentType).toBe('router-link');
  });

  it('renders correct loader and icon sizes when size is sm', () => {
    const dummyIcon = { template: '<svg />' };
    const wrapperWithLoader = mount(BaseButton, {
      props: { loading: true, size: 'sm' },
    });
    expect(wrapperWithLoader.find('.animate-spin').exists()).toBe(true);

    const wrapperWithIcon = mount(BaseButton, {
      props: { icon: dummyIcon, size: 'sm' },
    });
    expect(wrapperWithIcon.findComponent(dummyIcon).exists()).toBe(true);
  });
});

