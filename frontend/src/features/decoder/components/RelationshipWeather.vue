<script setup>
import { computed } from 'vue';
import { Sun, CloudRain, Cloud, CloudFog } from 'lucide-vue-next';

const props = defineProps({
  summary: {
    type: String,
    default: '',
  },
  atmosphere: {
    type: String,
    default: '',
  },
});

const weatherState = computed(() => {
  // 优先使用后端明确返回的气象字段
  if (props.atmosphere) {
    switch (props.atmosphere) {
      case 'sunny':
        return {
          label: '晴朗',
          icon: Sun,
          color: 'text-yellow-500',
          bg: 'bg-yellow-500/10',
          cls: 'weather-icon-sunny',
          desc: '沟通如同暖阳，理解与尊重并存。',
        };
      case 'storm':
        return {
          label: '雷雨',
          icon: CloudRain,
          color: 'text-red-500',
          bg: 'bg-red-500/10',
          cls: 'weather-icon-storm',
          desc: '情绪积压严重，建议降低沟通频率，寻求温和切入点。',
        };
      case 'fog':
        return {
          label: '迷雾',
          icon: CloudFog,
          color: 'text-slate-400',
          bg: 'bg-slate-400/10',
          cls: 'weather-icon-fog',
          desc: '核心诉求被掩盖，尝试表达更具体的感受。',
        };
      case 'cloudy':
      default:
        return {
          label: '多云',
          icon: Cloud,
          color: 'text-blue-400',
          bg: 'bg-blue-400/10',
          cls: 'weather-icon-cloudy',
          desc: '沟通平稳，但缺乏深度的情感链接。',
        };
    }
  }

  // Fallback: 仅在该字段不存在时使用文本匹配 (兼容旧数据)
  const text = props.summary || '';
  if (text.includes('顺畅') || text.includes('融洽') || text.includes('共情')) {
    return {
      label: '晴朗',
      icon: Sun,
      color: 'text-yellow-500',
      bg: 'bg-yellow-500/10',
      cls: 'weather-icon-sunny',
      desc: '沟通如同暖阳，理解与尊重并存。',
    };
  }
  if (text.includes('压力') || text.includes('冲突') || text.includes('紧张')) {
    return {
      label: '雷雨',
      icon: CloudRain,
      color: 'text-red-500',
      bg: 'bg-red-500/10',
      cls: 'weather-icon-storm',
      desc: '情绪积压严重，建议降低沟通频率，寻求温和切入点。',
    };
  }
  if (
    text.includes('不明确') ||
    text.includes('含糊') ||
    text.includes('模糊')
  ) {
    return {
      label: '迷雾',
      icon: CloudFog,
      color: 'text-slate-400',
      bg: 'bg-slate-400/10',
      cls: 'weather-icon-fog',
      desc: '核心诉求被掩盖，尝试表达更具体的感受。',
    };
  }
  return {
    label: '多云',
    icon: Cloud,
    color: 'text-blue-400',
    bg: 'bg-blue-400/10',
    cls: 'weather-icon-cloudy',
    desc: '沟通平稳，但缺乏深度的情感链接。',
  };
});
</script>

<template>
  <div
    class="relationship-weather p-6 rounded-3xl backdrop-blur-xl bg-white/5 dark:bg-slate-900/40 border border-white/10 shadow-2xl overflow-hidden relative group"
  >
    <!-- Decorative Glow -->
    <div
      :class="[
        'absolute -top-24 -right-24 w-48 h-48 blur-[80px] rounded-full opacity-20 transition-colors duration-1000',
        weatherState.bg,
      ]"
    ></div>

    <div class="flex flex-col sm:flex-row items-center gap-6 relative z-10">
      <div
        :class="[
          'p-4 rounded-2xl transition-all duration-700 group-hover:scale-110',
          weatherState.bg,
        ]"
      >
        <component
          :is="weatherState.icon"
          :class="[weatherState.color, weatherState.cls]"
          :size="48"
        />
      </div>

      <div class="flex-1 text-center sm:text-left">
        <div
          class="flex items-center justify-center sm:justify-start gap-2 mb-1"
        >
          <span
            :class="[
              'text-xs font-black uppercase tracking-tighter px-2 py-0.5 rounded-md',
              weatherState.bg,
              weatherState.color,
            ]"
          >
            {{ weatherState.label }}
          </span>
          <h4 class="text-lg font-black text-slate-900 dark:text-white">
            当前关系气象
          </h4>
        </div>
        <p
          class="text-sm text-slate-500 dark:text-slate-400 leading-relaxed font-medium mb-3"
        >
          {{ weatherState.desc }}
        </p>
        <div
          class="p-3 bg-slate-100/50 dark:bg-slate-800/50 rounded-xl border border-slate-200/50 dark:border-slate-700/50 italic text-xs text-slate-600 dark:text-slate-300"
        >
          "{{ summary }}"
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.relationship-weather {
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.05) 0%,
    rgba(255, 255, 255, 0.02) 100%
  );
}
@keyframes float {
  0% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-5px);
  }
  100% {
    transform: translateY(0px);
  }
}
.weather-icon-sunny,
.weather-icon-storm,
.weather-icon-fog,
.weather-icon-cloudy {
  animation: float 4s ease-in-out infinite;
}
</style>
