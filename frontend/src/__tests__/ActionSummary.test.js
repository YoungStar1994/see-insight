import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ActionSummary from '../features/decoder/components/ActionSummary.vue';

describe('ActionSummary.vue', () => {
  it('renders risk, priority insight, and action steps', () => {
    const wrapper = mount(ActionSummary, {
      props: {
        riskLevel: { level: 'high', label: '高风险', reason: '持续施压' },
        priorityInsight: {
          title: '边界被测试',
          summary: '对方在试探你的底线',
          whyItMatters: '需要明确回应节奏',
        },
        actionPlan: [
          { step: 1, title: '先稳住节奏', description: '不要被催促牵走' },
        ],
      },
    });

    expect(wrapper.text()).toContain('高风险');
    expect(wrapper.text()).toContain('边界被测试');
    expect(wrapper.text()).toContain('先稳住节奏');
  });
});
