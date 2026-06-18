import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import EvidencePanel from '../features/decoder/components/EvidencePanel.vue';

describe('EvidencePanel.vue', () => {
  it('renders evidence, confidence, and follow-up questions', () => {
    const wrapper = mount(EvidencePanel, {
      props: {
        evidenceQuotes: [
          {
            quote: '你怎么又不回我',
            speaker: '对方',
            signal: '控制',
            interpretation: '用责备制造压力',
          },
        ],
        confidence: {
          score: 0.82,
          label: '高',
          limits: ['缺少前文'],
        },
        followUpQuestions: ['之前是否有类似情况？'],
      },
    });

    expect(wrapper.text()).toContain('你怎么又不回我');
    expect(wrapper.text()).toContain('控制');
    expect(wrapper.text()).toContain('高');
    expect(wrapper.text()).toContain('之前是否有类似情况？');
  });
});
