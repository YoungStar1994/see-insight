import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import RelationshipWeather from '../features/decoder/components/RelationshipWeather.vue';

describe('RelationshipWeather.vue', () => {
  it('identifies "Sunny" state correctly', () => {
    const summary = '双方沟通非常顺畅，气氛融洽，充满了共情。';
    const wrapper = mount(RelationshipWeather, {
      props: { summary },
    });
    expect(wrapper.text()).toContain('晴朗');
    expect(wrapper.find('.weather-icon-sunny').exists()).toBe(true);
  });

  it('identifies "Thunderstorm" state correctly', () => {
    const summary = '存在明显的语言压力和冲突倾向，气氛紧张。';
    const wrapper = mount(RelationshipWeather, {
      props: { summary },
    });
    expect(wrapper.text()).toContain('雷雨');
    expect(wrapper.find('.weather-icon-storm').exists()).toBe(true);
  });

  it('identifies "Foggy" state correctly', () => {
    const summary = '沟通意图不明确，双方表达都比较含糊。';
    const wrapper = mount(RelationshipWeather, {
      props: { summary },
    });
    expect(wrapper.text()).toContain('迷雾');
    expect(wrapper.find('.weather-icon-fog').exists()).toBe(true);
  });

  it('defaults to "Cloudy" for neutral summary', () => {
    const summary = '这是一段普通的对话记录。';
    const wrapper = mount(RelationshipWeather, {
      props: { summary },
    });
    expect(wrapper.text()).toContain('多云');
  });

  it('renders summary text', () => {
    const summary = '测试摘要内容';
    const wrapper = mount(RelationshipWeather, {
      props: { summary },
    });
    expect(wrapper.text()).toContain(summary);
  });

  it('respects explicitly provided atmosphere prop', () => {
    const wrapperSunny = mount(RelationshipWeather, {
      props: { atmosphere: 'sunny', summary: 'test' },
    });
    expect(wrapperSunny.text()).toContain('晴朗');

    const wrapperStorm = mount(RelationshipWeather, {
      props: { atmosphere: 'storm', summary: 'test' },
    });
    expect(wrapperStorm.text()).toContain('雷雨');

    const wrapperFog = mount(RelationshipWeather, {
      props: { atmosphere: 'fog', summary: 'test' },
    });
    expect(wrapperFog.text()).toContain('迷雾');

    const wrapperCloudy = mount(RelationshipWeather, {
      props: { atmosphere: 'cloudy', summary: 'test' },
    });
    expect(wrapperCloudy.text()).toContain('多云');
  });
});
