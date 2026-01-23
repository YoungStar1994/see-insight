import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import InputPanel from '../features/decoder/components/InputPanel.vue';

describe('InputPanel.vue', () => {
  it('renders correctly', () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'text'
      },
      global: {
        plugins: [createTestingPinia({
          createSpy: vi.fn,
        })]
      }
    });
    expect(wrapper.text()).toContain('文字');
  });

  it('emits update:inputContent when input changes', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'text'
      },
      global: {
        plugins: [createTestingPinia({
          createSpy: vi.fn,
        })]
      }
    });

    await wrapper.find('textarea').setValue('test message');
    expect(wrapper.emitted()['update:inputContent'][0]).toEqual(['test message']);
  });

  it('disables submit button when input is empty', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'text'
      },
      global: {
        plugins: [createTestingPinia({
          createSpy: vi.fn,
        })]
      }
    });

    const buttons = wrapper.findAll('button');
    const button = buttons[buttons.length - 1]; // The 'Analyze' button constitutes the last button
    expect(button.attributes('disabled')).toBeDefined();
  });
});
