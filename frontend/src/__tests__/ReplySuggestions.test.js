import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import ReplySuggestions from '../features/decoder/components/ReplySuggestions.vue';

Object.defineProperty(navigator, 'clipboard', {
  value: { writeText: vi.fn().mockResolvedValue(undefined) },
  configurable: true,
});

describe('ReplySuggestions.vue', () => {
  it('renders replies and copies text', async () => {
    const wrapper = mount(ReplySuggestions, {
      props: {
        replies: [
          {
            style: 'firm',
            label: '坚定回应',
            text: '我会在方便时回复，但不接受被指责。',
            whenToUse: '对方持续施压时',
            risk: '可能短暂激化',
          },
        ],
      },
    });

    expect(wrapper.text()).toContain('坚定回应');
    expect(wrapper.text()).toContain('我会在方便时回复');

    await wrapper.find('[data-testid="copy-reply-0"]').trigger('click');
    expect(navigator.clipboard.writeText).toHaveBeenCalledWith(
      '我会在方便时回复，但不接受被指责。'
    );
  });
});
