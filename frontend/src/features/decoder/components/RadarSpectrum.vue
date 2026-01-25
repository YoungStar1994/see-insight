<script setup>
import { computed } from 'vue';

const props = defineProps({
  emotions: {
    type: Array,
    required: true,
    default: () => [],
  },
  size: {
    type: Number,
    default: 300,
  },
  color: {
    type: String,
    default: 'purple', // 'purple' | 'blue' | 'green' | 'red'
  },
});

const colorMap = {
  purple: {
    fill: 'rgba(147, 51, 234, 0.2)',
    stroke: 'rgba(147, 51, 234, 0.8)',
    shadow: 'rgba(147, 51, 234, 0.4)',
  },
  blue: {
    fill: 'rgba(59, 130, 246, 0.2)',
    stroke: 'rgba(59, 130, 246, 0.8)',
    shadow: 'rgba(59, 130, 246, 0.4)',
  },
  green: {
    fill: 'rgba(34, 197, 94, 0.2)',
    stroke: 'rgba(34, 197, 94, 0.8)',
    shadow: 'rgba(34, 197, 94, 0.4)',
  },
  red: {
    fill: 'rgba(239, 68, 68, 0.2)',
    stroke: 'rgba(239, 68, 68, 0.8)',
    shadow: 'rgba(239, 68, 68, 0.4)',
  },
};

const currentTheme = computed(() => colorMap[props.color] || colorMap.purple);

const center = computed(() => props.size / 2);
const radius = computed(() => (props.size / 2) * 0.5);

const points = computed(() => {
  if (!props.emotions?.length) return '';
  const angleStep = (Math.PI * 2) / props.emotions.length;
  return props.emotions
    .map((emotion, i) => {
      const value = Math.max(0, Math.min(100, emotion.value)) / 100;
      const x =
        center.value +
        Math.cos(i * angleStep - Math.PI / 2) * radius.value * value;
      const y =
        center.value +
        Math.sin(i * angleStep - Math.PI / 2) * radius.value * value;
      return `${x},${y}`;
    })
    .join(' ');
});

const axisPoints = computed(() => {
  if (!props.emotions?.length) return [];
  const angleStep = (Math.PI * 2) / props.emotions.length;
  return props.emotions.map((emotion, i) => {
    const angle = i * angleStep - Math.PI / 2;
    const x = center.value + Math.cos(angle) * radius.value;
    const y = center.value + Math.sin(angle) * radius.value;
    // 标签偏移加大，并根据角度微调对齐
    const labelOffset = 30;
    const lx = center.value + Math.cos(angle) * (radius.value + labelOffset);
    const ly = center.value + Math.sin(angle) * (radius.value + labelOffset);
    return { x, y, lx, ly, label: emotion.label };
  });
});

const webLevels = [0.2, 0.4, 0.6, 0.8, 1];
const webs = computed(() => {
  if (!props.emotions?.length) return [];
  const angleStep = (Math.PI * 2) / props.emotions.length;
  return webLevels.map((level) => {
    return props.emotions
      .map((_, i) => {
        const x =
          center.value +
          Math.cos(i * angleStep - Math.PI / 2) * radius.value * level;
        const y =
          center.value +
          Math.sin(i * angleStep - Math.PI / 2) * radius.value * level;
        return `${x},${y}`;
      })
      .join(' ');
  });
});
</script>

<template>
  <div
    v-if="emotions && emotions.length"
    class="radar-spectrum flex flex-col items-center w-full overflow-visible"
  >
    <svg
      :width="size"
      :height="size"
      class="drop-shadow-2xl overflow-visible"
      :viewBox="`0 0 ${size} ${size}`"
    >
      <!-- Background Webs -->
      <polygon
        v-for="(web, i) in webs"
        :key="i"
        :points="web"
        fill="none"
        stroke="currentColor"
        class="text-slate-200 dark:text-slate-800"
        stroke-width="1"
      />

      <!-- Axis Lines -->
      <line
        v-for="(axis, i) in axisPoints"
        :key="i"
        :x1="center"
        :y1="center"
        :x2="axis.x"
        :y2="axis.y"
        stroke="currentColor"
        class="text-slate-200 dark:text-slate-800"
        stroke-width="1"
      />

      <!-- Data Polygon -->
      <polygon
        :points="points"
        :fill="currentTheme.fill"
        :stroke="currentTheme.stroke"
        stroke-width="3"
        stroke-linejoin="round"
        class="data-polygon transition-all duration-700 ease-out"
        :style="{ filter: `drop-shadow(0 0 8px ${currentTheme.shadow})` }"
      />

      <!-- Labels -->
      <text
        v-for="(axis, i) in axisPoints"
        :key="i"
        :x="axis.lx"
        :y="axis.ly"
        text-anchor="middle"
        dominant-baseline="middle"
        class="text-[11px] sm:text-[13px] font-black fill-slate-500 dark:fill-slate-400 select-none"
      >
        {{ axis.label }}
      </text>
    </svg>
  </div>
</template>

<style scoped>
/* .data-polygon {
  filter: drop-shadow(0 0 8px rgba(147, 51, 234, 0.4));
} */
</style>
