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
        activeInputMode: 'text',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });
    expect(wrapper.text()).toContain('文字');
  });

  it('emits update:inputContent when input changes', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'text',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    await wrapper
      .find('[data-testid="input-textarea"]')
      .setValue('test message');
    expect(wrapper.emitted()['update:inputContent'][0]).toEqual([
      'test message',
    ]);
  });

  it('disables submit button when input is empty', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'text',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    const button = wrapper.find('[data-testid="analyze-btn"]');
    expect(button.attributes('disabled')).toBeDefined();
  });
  it('emits update:activeInputMode when mode button is clicked', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'text',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    const audioModeBtn = wrapper.find('[data-testid="mode-btn-audio"]');
    await audioModeBtn.trigger('click');
    expect(wrapper.emitted()['update:activeInputMode'][0]).toEqual(['audio']);
  });

  it('renders audio state buttons in audio mode', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'audio',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    const audioActionBtn = wrapper.find('[data-testid="action-btn-audio"]');
    expect(audioActionBtn.exists()).toBe(true);
    const recordActionBtn = wrapper.find('[data-testid="action-btn-record"]');
    expect(recordActionBtn.exists()).toBe(true);
  });

  it('renders image button in image mode', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'image',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    const imageActionBtn = wrapper.find('[data-testid="action-btn-image"]');
    expect(imageActionBtn.exists()).toBe(true);
  });

  it('emits analyze when analyze button is clicked', async () => {
    const wrapper = mount(InputPanel, {
      props: {
        inputContent: 'some text', // valid input
        isAnalyzing: false,
        activeInputMode: 'text',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    const analyzeButton = wrapper.find('[data-testid="analyze-btn"]');
    await analyzeButton.trigger('click');
    expect(wrapper.emitted()).toHaveProperty('analyze');
  });

  it('emits imageRemoved when an image preview is removed', async () => {
    class MockFileReader {
      readAsDataURL() {
        this.onload({ target: { result: 'data:image/png;base64,a' } });
      }
    }
    vi.stubGlobal('FileReader', MockFileReader);

    const wrapper = mount(InputPanel, {
      props: {
        inputContent: '',
        isAnalyzing: false,
        activeInputMode: 'image',
      },
      global: {
        plugins: [
          createTestingPinia({
            createSpy: vi.fn,
          }),
        ],
      },
    });

    const file = new File(['image'], 'chat.png', { type: 'image/png' });
    Object.defineProperty(wrapper.find('input[accept="image/*"]').element, 'files', {
      value: [file],
      configurable: true,
    });
    await wrapper.find('input[accept="image/*"]').trigger('change');
    await wrapper.vm.$nextTick();

    await wrapper.find('[data-testid="remove-image-0"]').trigger('click');
    expect(wrapper.emitted()).toHaveProperty('imageRemoved');
    expect(wrapper.emitted().imageRemoved[0]).toEqual([0]);

    vi.unstubAllGlobals();
  });
});
