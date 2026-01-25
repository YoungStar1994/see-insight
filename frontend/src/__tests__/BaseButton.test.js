import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import BaseButton from '@/components/ui/BaseButton.vue';

describe('BaseButton.vue', () => {
    it('renders correctly with default props', () => {
        const wrapper = mount(BaseButton, {
            slots: { default: 'Click me' }
        });
        expect(wrapper.text()).toBe('Click me');
        expect(wrapper.classes()).toContain('from-purple-600'); // part of primary gradient
    });

    it('applies correct variant classes', () => {
        const wrapper = mount(BaseButton, {
            props: { variant: 'secondary' }
        });
        expect(wrapper.classes()).toContain('bg-white/10');
    });

    it('renders loading state', () => {
        const wrapper = mount(BaseButton, {
            props: { loading: true }
        });
        expect(wrapper.find('.animate-spin').exists()).toBe(true);
        expect(wrapper.attributes('disabled')).toBeDefined();
    });

    it('disables the button when disabled prop is true', () => {
        const wrapper = mount(BaseButton, {
            props: { disabled: true }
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
            props: { loading: true }
        });
        await wrapper.trigger('click');
        expect(wrapper.emitted()).not.toHaveProperty('click');
    });
});
