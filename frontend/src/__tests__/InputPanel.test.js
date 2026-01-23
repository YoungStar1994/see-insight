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
  it('emits update:activeInputMode when mode button is clicked', async () => {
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
    // First 3 buttons are mode switchers: Text, Audio, Image
    await buttons[1].trigger('click'); // Click Audio mode
    expect(wrapper.emitted()['update:activeInputMode'][0]).toEqual(['audio']);
  });

  it('renders audio button in audio mode and emits startAudio', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'audio'
      },
      global: {
        plugins: [createTestingPinia({
          createSpy: vi.fn,
        })]
      }
    });

    // The startAudio button is only present when mode is audio.
    // Buttons: 3 mode switchers + 1 audio action + 1 analyze
    const buttons = wrapper.findAll('button');
    expect(buttons.length).toBe(5);

    // The audio action button is the 4th button (index 3)
    await buttons[3].trigger('click');
    expect(wrapper.emitted()).toHaveProperty('startAudio');
  });

  it('renders image button in image mode and emits startImage', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'image'
      },
      global: {
        plugins: [createTestingPinia({
          createSpy: vi.fn,
        })]
      }
    });

    const buttons = wrapper.findAll('button');
    expect(buttons.length).toBe(5); // 3 modes + 1 image action + 1 analyze

    await buttons[3].trigger('click');
    expect(wrapper.emitted()).toHaveProperty('startImage');
  });

  it('emits analyze when analyze button is clicked', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: 'some text', // valid input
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
    const analyzeButton = buttons[buttons.length - 1]; // Last button
    await analyzeButton.trigger('click');
    expect(wrapper.emitted()).toHaveProperty('analyze');
  });
});
