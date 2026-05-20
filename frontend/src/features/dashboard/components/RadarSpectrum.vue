<script setup>
import { computed } from 'vue';

const props = defineProps({
  emotions: {
    type: Array,
    default: () => [],
  },
  size: {
    type: Number,
    default: 320,
  },
  color: {
    type: String,
    default: 'blue',
  },
});

const colorMap = {
  purple: {
    fill: 'rgba(192, 132, 252, 0.18)',
    stroke: 'rgba(216, 180, 254, 0.95)',
    shadow: 'rgba(192, 132, 252, 0.45)',
  },
  blue: {
    fill: 'rgba(96, 165, 250, 0.18)',
    stroke: 'rgba(125, 211, 252, 0.95)',
    shadow: 'rgba(96, 165, 250, 0.45)',
  },
  green: {
    fill: 'rgba(45, 212, 191, 0.18)',
    stroke: 'rgba(94, 234, 212, 0.95)',
    shadow: 'rgba(45, 212, 191, 0.45)',
  },
};

const currentTheme = computed(() => colorMap[props.color] || colorMap.blue);
const center = computed(() => props.size / 2);
const radius = computed(() => (props.size / 2) * 0.52);
const levels = [0.2, 0.4, 0.6, 0.8, 1];

const normalizedItems = computed(() => props.emotions || []);

const valuePoints = computed(() => {
  if (!normalizedItems.value.length) return [];
  const angleStep = (Math.PI * 2) / normalizedItems.value.length;

  return normalizedItems.value.map((item, index) => {
    const value = Math.max(0, Math.min(100, Number(item.value) || 0)) / 100;
    const angle = index * angleStep - Math.PI / 2;
    const x = center.value + Math.cos(angle) * radius.value * value;
    const y = center.value + Math.sin(angle) * radius.value * value;
    return { x, y };
  });
});

const polygonPoints = computed(() => {
  return valuePoints.value.map((point) => `${point.x},${point.y}`).join(' ');
});

const axes = computed(() => {
  if (!normalizedItems.value.length) return [];
  const angleStep = (Math.PI * 2) / normalizedItems.value.length;

  return normalizedItems.value.map((item, index) => {
    const angle = index * angleStep - Math.PI / 2;
    const x = center.value + Math.cos(angle) * radius.value;
    const y = center.value + Math.sin(angle) * radius.value;
    const lx = center.value + Math.cos(angle) * (radius.value + 36);
    const ly = center.value + Math.sin(angle) * (radius.value + 36);

    return { x, y, lx, ly, label: item.label, value: item.value };
  });
});

const webs = computed(() => {
  if (!normalizedItems.value.length) return [];
  const angleStep = (Math.PI * 2) / normalizedItems.value.length;

  return levels.map((level) =>
    normalizedItems.value
      .map((_, index) => {
        const angle = index * angleStep - Math.PI / 2;
        const x = center.value + Math.cos(angle) * radius.value * level;
        const y = center.value + Math.sin(angle) * radius.value * level;
        return `${x},${y}`;
      })
      .join(' ')
  );
});
</script>

<template>
  <div
    v-if="normalizedItems.length"
    class="flex w-full flex-col items-center gap-5 overflow-visible"
  >
    <svg
      :width="size"
      :height="size"
      :viewBox="`0 0 ${size} ${size}`"
      class="overflow-visible drop-shadow-2xl"
    >
      <polygon
        v-for="(web, index) in webs"
        :key="`web-${index}`"
        :points="web"
        fill="none"
        stroke="rgba(255,255,255,0.08)"
        stroke-width="1"
      />

      <line
        v-for="(axis, index) in axes"
        :key="`axis-${index}`"
        :x1="center"
        :y1="center"
        :x2="axis.x"
        :y2="axis.y"
        stroke="rgba(255,255,255,0.12)"
        stroke-width="1"
      />

      <polygon
        :points="polygonPoints"
        :fill="currentTheme.fill"
        :stroke="currentTheme.stroke"
        stroke-width="3"
        stroke-linejoin="round"
        class="transition-all duration-700 ease-out"
        :style="{ filter: `drop-shadow(0 0 12px ${currentTheme.shadow})` }"
      />

      <circle
        v-for="(point, index) in valuePoints"
        :key="`dot-${index}`"
        :cx="point.x"
        :cy="point.y"
        r="4"
        :fill="currentTheme.stroke"
      />

      <text
        v-for="(axis, index) in axes"
        :key="`label-${index}`"
        :x="axis.lx"
        :y="axis.ly"
        text-anchor="middle"
        dominant-baseline="middle"
        class="fill-slate-300 text-[12px] font-black select-none"
      >
        {{ axis.label }}
      </text>
    </svg>

    <div class="grid w-full grid-cols-2 gap-3 sm:grid-cols-3">
      <div
        v-for="item in normalizedItems"
        :key="item.label"
        class="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 backdrop-blur-xl"
      >
        <div class="text-[10px] uppercase tracking-[0.28em] text-slate-500">
          {{ item.label }}
        </div>
        <div class="mt-1 text-lg font-black text-[var(--text-primary)]">
          {{ item.value }}
        </div>
      </div>
    </div>
  </div>
</template>
