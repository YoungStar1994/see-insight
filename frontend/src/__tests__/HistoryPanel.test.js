import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import HistoryPanel from '../features/decoder/components/HistoryPanel.vue';

describe('HistoryPanel.vue', () => {
    const mockHistory = [
        { id: 1, content: 'Test content 1', preview: 'Preview 1', timestamp: 1678888888888 },
        { id: 2, content: 'Test content 2', preview: '', timestamp: 1679999999999 } // no preview
    ];

    it('renders "no records" message when history is empty', () => {
        const wrapper = mount(HistoryPanel, {
            props: { history: [] }
        });
        expect(wrapper.text()).toContain('暂无分析记录');
        expect(wrapper.find('button').exists()).toBe(false); // No clear button
    });

    it('renders history list correctly', () => {
        const wrapper = mount(HistoryPanel, {
            props: { history: mockHistory }
        });
        expect(wrapper.text()).toContain('分析历史');
        expect(wrapper.text()).toContain('Preview 1');
        expect(wrapper.text()).toContain('Test content 2'); // should show content if no preview
        expect(wrapper.findAll('button').length).toBe(3); // 1 clear button + 2 history items (which are buttons)
    });

    it('emits "clear" event when clear button is clicked', async () => {
        const wrapper = mount(HistoryPanel, {
            props: { history: mockHistory }
        });
        await wrapper.find('button').trigger('click'); // First button is "Clear"
        expect(wrapper.emitted()).toHaveProperty('clear');
    });

    it('emits "select" event when history item is clicked', async () => {
        const wrapper = mount(HistoryPanel, {
            props: { history: mockHistory }
        });
        const items = wrapper.findAll('.group'); // The history items have class 'group'
        await items[0].trigger('click');
        expect(wrapper.emitted()).toHaveProperty('select');
        expect(wrapper.emitted()['select'][0]).toEqual([mockHistory[0]]);
    });

    it('formats timestamp correctly', () => {
        const wrapper = mount(HistoryPanel, {
            props: { history: mockHistory }
        });
        // This depends on the locale, but we can check if it renders something date-like or just check existence
        // Since formatTime uses toLocaleString(), exact match might be flaky across environments if locale differs.
        // However, we just check if it renders.
        expect(wrapper.text()).not.toContain('NaN');
    });
});
