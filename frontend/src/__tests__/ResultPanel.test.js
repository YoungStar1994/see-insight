import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ResultPanel from '../features/decoder/components/ResultPanel.vue';

describe('ResultPanel.vue', () => {
    const mockResult = {
        emotions: [
            { label: 'Anxiety', value: 70, color: 'red' },
            { label: 'Calm', value: 30, color: 'safe' }
        ],
        powerBalance: {
            user: 40,
            opponent: 60,
            reason: 'User is hesitant.'
        },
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

    it('renders power balance correctly', () => {
        const wrapper = mount(ResultPanel, {
            props: { result: mockResult }
        });
        expect(wrapper.text()).toContain('互动平衡');
        expect(wrapper.text()).toContain('40'); // user score
        expect(wrapper.text()).toContain('60'); // opponent score
        expect(wrapper.text()).toContain('配合'); // 40 < 60 -> 配合
        expect(wrapper.text()).toContain('User is hesitant.');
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

    it('calculates power status correctly (User > Opponent)', () => {
        const result = {
            ...mockResult,
            powerBalance: { user: 80, opponent: 20 }
        };
        const wrapper = mount(ResultPanel, {
            props: { result }
        });
        expect(wrapper.text()).toContain('主导');
    });

    it('calculates power status correctly (User == Opponent)', () => {
        const result = {
            ...mockResult,
            powerBalance: { user: 50, opponent: 50 }
        };
        const wrapper = mount(ResultPanel, {
            props: { result }
        });
        expect(wrapper.text()).toContain('均衡');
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
