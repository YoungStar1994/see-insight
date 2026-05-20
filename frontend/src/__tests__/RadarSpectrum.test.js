import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import RadarSpectrum from '../features/decoder/components/RadarSpectrum.vue';

describe('RadarSpectrum.vue', () => {
  const mockEmotions = [
    { label: '焦虑', value: 80 },
    { label: '平静', value: 20 },
    { label: '愤怒', value: 40 },
    { label: '喜悦', value: 60 },
    { label: '压抑', value: 50 },
  ];

  it('renders radar SVG elements', () => {
    const wrapper = mount(RadarSpectrum, {
      props: { emotions: mockEmotions },
    });
    expect(wrapper.find('svg').exists()).toBe(true);
    expect(wrapper.findAll('polygon').length).toBeGreaterThan(0);
  });

  it('calculates polygon points based on emotion values', () => {
    const wrapper = mount(RadarSpectrum, {
      props: { emotions: mockEmotions },
    });
    const dataPolygon = wrapper.find('.data-polygon');
    expect(dataPolygon.attributes('points')).toBeDefined();
    // 简单的校验，确保 points 字符串包含了一些数值
    expect(dataPolygon.attributes('points').split(' ').length).toBe(
      mockEmotions.length
    );
  });

  it('renders dimension labels', () => {
    const wrapper = mount(RadarSpectrum, {
      props: { emotions: mockEmotions },
    });
    mockEmotions.forEach((emotion) => {
      expect(wrapper.text()).toContain(emotion.label);
    });
  });

  it('renders nothing when emotions are empty', () => {
    const wrapper = mount(RadarSpectrum, {
      props: { emotions: [] },
    });
    expect(wrapper.find('svg').exists()).toBe(false);
  });

  it('supports different theme colors', () => {
    const wrapperBlue = mount(RadarSpectrum, {
      props: { emotions: mockEmotions, color: 'blue' },
    });
    expect(wrapperBlue.vm.currentTheme.stroke).toBe('rgba(59, 130, 246, 0.8)');

    const wrapperInvalid = mount(RadarSpectrum, {
      props: { emotions: mockEmotions, color: 'unknown' },
    });
    expect(wrapperInvalid.vm.currentTheme.stroke).toBe('rgba(147, 51, 234, 0.8)');
  });

  it('handles missing emotions parameter gracefully', () => {
    const wrapper = mount(RadarSpectrum, {
      props: { emotions: undefined },
    });
    expect(wrapper.find('svg').exists()).toBe(false);
    expect(wrapper.vm.points).toBe('');
    expect(wrapper.vm.axisPoints).toEqual([]);
    expect(wrapper.vm.webs).toEqual([]);
  });
});
