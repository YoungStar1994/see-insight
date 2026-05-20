import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import BaseInput from '@/components/ui/BaseInput.vue';
import { Search } from 'lucide-vue-next';

describe('BaseInput.vue', () => {
  it('renders correctly with label and placeholder', () => {
    const wrapper = mount(BaseInput, {
      props: {
        label: 'Username',
        placeholder: 'Enter username',
      },
    });
    expect(wrapper.text()).toContain('Username');
    expect(wrapper.find('input').attributes('placeholder')).toBe(
      'Enter username'
    );
  });

  it('updates v-model value correctly', async () => {
    const wrapper = mount(BaseInput, {
      props: {
        modelValue: '',
        'onUpdate:modelValue': (e) => wrapper.setProps({ modelValue: e }),
      },
    });
    const input = wrapper.find('input');
    await input.setValue('hello');
    expect(wrapper.emitted()['update:modelValue'][0]).toEqual(['hello']);
  });

  it('shows error message and applies error classes', () => {
    const wrapper = mount(BaseInput, {
      props: {
        error: 'Required field',
      },
    });
    expect(wrapper.text()).toContain('Required field');
    expect(wrapper.find('input').classes()).toContain('border-red-500');
  });

  it('renders start icon when provided', () => {
    const wrapper = mount(BaseInput, {
      props: {
        icon: Search,
      },
    });
    // The component uses .absolute.left-0.pl-3
    expect(wrapper.find('.absolute.left-0').exists()).toBe(true);
  });

  it('handles different input types', () => {
    const wrapper = mount(BaseInput, {
      props: {
        type: 'password',
      },
    });
    expect(wrapper.find('input').attributes('type')).toBe('password');
  });

  it('does not render label, icon or error when not provided', () => {
    const wrapper = mount(BaseInput);
    expect(wrapper.find('label').exists()).toBe(false);
    expect(wrapper.find('.absolute.left-0').exists()).toBe(false);
    expect(wrapper.find('.text-red-500').exists()).toBe(false);
    expect(wrapper.find('input').attributes('id')).toBeDefined();
  });

  it('applies disabled state classes', () => {
    const wrapper = mount(BaseInput, {
      props: { disabled: true },
    });
    expect(wrapper.find('input').attributes('disabled')).toBeDefined();
    expect(wrapper.find('input').classes()).toContain('opacity-50');
  });
});
