import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import BaseCard from '@/components/ui/BaseCard.vue';

describe('BaseCard.vue', () => {
    it('renders default slot content', () => {
        const wrapper = mount(BaseCard, {
            slots: { default: '<div class="test-content">Card Content</div>' }
        });
        expect(wrapper.find('.test-content').exists()).toBe(true);
        expect(wrapper.text()).toContain('Card Content');
    });

    it('applies glass effect classes', () => {
        const wrapper = mount(BaseCard);
        expect(wrapper.classes()).toContain('glass-card');
    });
});
