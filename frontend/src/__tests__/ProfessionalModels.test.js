import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ProfessionalModels from '../features/decoder/components/ProfessionalModels.vue';

describe('ProfessionalModels.vue', () => {
  it('renders existing model sections', () => {
    const wrapper = mount(ProfessionalModels, {
      props: {
        result: {
          emotions: [{ label: '焦虑', value: 70, color: 'red' }],
          subtext: {
            fact: '事实',
            selfDisclosure: '自我',
            relationship: '关系',
            appeal: '诉求',
          },
          powerBalance: { trend: 'User低位', description: '对方更强势' },
          icebergAnalysis: {
            copingStance: '指责',
            expectations: '被重视',
            yearnings: '安全感',
          },
          egoAnalysis: { state: 'CP', description: '控制型父母状态' },
        },
      },
    });

    expect(wrapper.text()).toContain('情感多维模型');
    expect(wrapper.text()).toContain('潜台词解码');
    expect(wrapper.text()).toContain('心理交互分析');
  });
});
