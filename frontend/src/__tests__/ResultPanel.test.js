import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ResultPanel from '../features/decoder/components/ResultPanel.vue';

describe('ResultPanel.vue', () => {
    const mockResult = {
        emotions: [
            { label: 'Anxiety', value: 70, color: 'red' },
            { label: 'Calm', value: 30, color: 'safe' }
        ],
        flags: [
            { type: 'High Risk', description: 'Immediate attention needed.' }
        ],
        strategies: {
            soft: 'Be polite.',
            firm: 'Stand your ground.'
        },
        analysisSummary: 'Overall tense situation.'
    };

    it('renders nothing when result is null', () => {
        const wrapper = mount(ResultPanel, {
            props: { result: null }
        });
        expect(wrapper.text()).toBe('');
    });

    it('renders analysis summary', () => {
        const wrapper = mount(ResultPanel, {
            props: { result: mockResult }
        });
        expect(wrapper.text()).toContain('Overall tense situation.');
        expect(wrapper.text()).toContain('关系发展指引');
    });

    it('renders emotions correctly', () => {
        const wrapper = mount(ResultPanel, {
            props: { result: mockResult }
        });
        expect(wrapper.text()).toContain('情绪光谱');
        expect(wrapper.text()).toContain('Anxiety');
        expect(wrapper.text()).toContain('70');
        expect(wrapper.text()).toContain('Calm');
        expect(wrapper.text()).toContain('30');
    });


    it('renders flags correctly', () => {
        const wrapper = mount(ResultPanel, {
            props: { result: mockResult }
        });
        expect(wrapper.text()).toContain('关注焦点');
        expect(wrapper.text()).toContain('High Risk');
        expect(wrapper.text()).toContain('Immediate attention needed.');
    });

    it('renders strategies correctly', () => {
        const wrapper = mount(ResultPanel, {
            props: { result: mockResult }
        });
        expect(wrapper.text()).toContain('建设性回应');
        expect(wrapper.text()).toContain('Be polite.');
        expect(wrapper.text()).toContain('Stand your ground.');
    });


    it('handles result without emotions gracefully', () => {
        const resultNoEmotions = { ...mockResult };
        delete resultNoEmotions.emotions;
        const wrapper = mount(ResultPanel, {
            props: { result: resultNoEmotions }
        });
        expect(wrapper.text()).not.toContain('情绪光谱');
    });
});
