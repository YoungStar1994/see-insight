import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createTestingPinia } from '@pinia/testing';
import DashboardView from '@/features/dashboard/DashboardView.vue';

describe('DashboardView.vue Master', () => {
  it('renders all template blocks', () => {
    const wrapper = mount(DashboardView, {
      global: {
        plugins: [createTestingPinia({ createSpy: vi.fn })],
      },
    });

    // Stats
    expect(wrapper.findAll('.glass-card').length).toBeGreaterThan(3);

    // Chart lines and definitions
    expect(wrapper.find('path').exists()).toBe(true);
    expect(wrapper.find('#blue-grad').exists()).toBe(true);
    expect(wrapper.find('#purple-grad').exists()).toBe(true);

    // Insights
    expect(wrapper.text()).toContain('识别模式分布');
    expect(wrapper.text()).toContain('煤气灯识别');
    expect(wrapper.text()).toContain('情感勒索');
    expect(wrapper.text()).toContain('共情响应');
    expect(wrapper.text()).toContain('边界设立');
    expect(wrapper.text()).toContain('语义关键词云');
    expect(wrapper.text()).toContain('社交能力雷达');

    // AI Review
    expect(wrapper.text()).toContain('AI 总结');
  });
});
