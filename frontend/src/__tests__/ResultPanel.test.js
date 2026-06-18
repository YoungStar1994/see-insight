import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ResultPanel from '../features/decoder/components/ResultPanel.vue';

describe('ResultPanel.vue', () => {
  const mockResult = {
    emotions: [
      { label: 'Anxiety', value: 70, color: 'red' },
      { label: 'Calm', value: 30, color: 'safe' },
    ],
    flags: [{ type: 'High Risk', description: 'Immediate attention needed.' }],
    strategies: {
      soft: 'Be polite.',
      firm: 'Stand your ground.',
    },
    analysisSummary: 'Overall tense situation.',
  };

  it('renders nothing when result is null', () => {
    const wrapper = mount(ResultPanel, {
      props: { result: null },
    });
    expect(wrapper.text()).toBe('');
  });

  it('renders analysis summary', () => {
    const wrapper = mount(ResultPanel, {
      props: { result: mockResult },
    });
    expect(wrapper.text()).toContain('Overall tense situation.');
  });

  it('renders emotions correctly', () => {
    const wrapper = mount(ResultPanel, {
      props: { result: mockResult },
    });
    expect(wrapper.text()).toContain('情感多维模型');
    expect(wrapper.text()).toContain('Anxiety');
    expect(wrapper.text()).toContain('情感多维模型');
    expect(wrapper.text()).toContain('Anxiety');
    expect(wrapper.text()).toContain('Calm');
  });

  it('renders flags correctly', () => {
    const wrapper = mount(ResultPanel, {
      props: { result: mockResult },
    });
    expect(wrapper.text()).toContain('沟通雷点提示');
    expect(wrapper.text()).toContain('High Risk');
    expect(wrapper.text()).toContain('Immediate attention needed.');
  });

  it('renders strategies correctly', () => {
    const wrapper = mount(ResultPanel, {
      props: { result: mockResult },
    });
    expect(wrapper.text()).toContain('共情连接');
    expect(wrapper.text()).toContain('边界维护');
    expect(wrapper.text()).toContain('Be polite.');
    expect(wrapper.text()).toContain('Stand your ground.');
  });

  it('handles result without emotions gracefully', () => {
    const resultNoEmotions = { ...mockResult };
    delete resultNoEmotions.emotions;
    const wrapper = mount(ResultPanel, {
      props: { result: resultNoEmotions },
    });
    // Expect it not to crash, but header might still be there depending on logic
    expect(wrapper.exists()).toBe(true);
  });

  it('renders decision-first layout when new fields are present', () => {
    const wrapper = mount(ResultPanel, {
      props: {
        result: {
          riskLevel: { level: 'high', label: '高风险', reason: '持续施压' },
          priorityInsight: {
            title: '边界被测试',
            summary: '对方在试探底线',
            whyItMatters: '需要明确回应',
          },
          actionPlan: [
            { step: 1, title: '稳住节奏', description: '不要被催促牵走' },
          ],
          evidenceQuotes: [
            {
              quote: '你怎么又不回我',
              speaker: '对方',
              signal: '控制',
              interpretation: '责备施压',
            },
          ],
          confidence: { score: 0.82, label: '高', limits: ['缺少前文'] },
          nextReplies: [
            {
              style: 'firm',
              label: '坚定回应',
              text: '我会在方便时回复。',
              whenToUse: '持续施压时',
              risk: '可能激化',
            },
          ],
          followUpQuestions: ['之前是否有类似情况？'],
          emotions: [{ label: '焦虑', value: 70, color: 'red' }],
          analysisSummary: '整体紧张',
        },
      },
    });

    expect(wrapper.text()).toContain('高风险');
    expect(wrapper.text()).toContain('判断依据');
    expect(wrapper.text()).toContain('下一句话');
    expect(wrapper.text()).toContain('情感多维模型');
  });

  it('renders legacy content when new fields are absent', () => {
    const wrapper = mount(ResultPanel, {
      props: {
        result: {
          emotions: [{ label: 'Anxiety', value: 70, color: 'red' }],
          flags: [
            { type: 'High Risk', description: 'Immediate attention needed.' },
          ],
          strategies: { soft: 'Be polite.', firm: 'Stand your ground.' },
          analysisSummary: 'Overall tense situation.',
        },
      },
    });

    expect(wrapper.text()).toContain('Overall tense situation.');
    expect(wrapper.text()).toContain('沟通雷点提示');
    expect(wrapper.text()).toContain('共情连接');
  });
});
