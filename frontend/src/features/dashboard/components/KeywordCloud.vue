<script setup>
import { computed } from 'vue';

const props = defineProps({
  keywords: {
    type: Array,
    default: () => [],
  },
});

const fallbackKeywords = [
  { word: '洞察力', count: 12 },
  { word: '边界感', count: 10 },
  { word: '共情力', count: 9 },
  { word: '识别力', count: 8 },
  { word: '稳定度', count: 7 },
];

const slots = [
  { x: 16, y: 18 },
  { x: 48, y: 14 },
  { x: 78, y: 20 },
  { x: 30, y: 35 },
  { x: 62, y: 37 },
  { x: 15, y: 56 },
  { x: 44, y: 57 },
  { x: 77, y: 54 },
  { x: 28, y: 77 },
  { x: 60, y: 79 },
  { x: 86, y: 73 },
  { x: 48, y: 88 },
];

const palette = [
  '#f472b6',
  '#60a5fa',
  '#c084fc',
  '#2dd4bf',
  '#f59e0b',
  '#fb7185',
  '#38bdf8',
  '#a78bfa',
];

const cloudItems = computed(() => {
  const source = props.keywords?.length ? props.keywords : fallbackKeywords;
  const maxCount = Math.max(
    ...source.map((item) => Number(item.count) || 0),
    1
  );
  const minCount = Math.min(
    ...source.map((item) => Number(item.count) || 0),
    maxCount
  );
  const range = Math.max(maxCount - minCount, 1);

  return source.slice(0, slots.length).map((item, index) => {
    const count = Number(item.count) || 0;
    const intensity = (count - minCount) / range;
    const fontSize = 15 + intensity * 18;
    const opacity = 0.72 + intensity * 0.28;
    const slot = slots[index] || { x: 50, y: 50 };

    return {
      ...item,
      x: slot.x,
      y: slot.y,
      fontSize,
      opacity,
      rotation: index % 3 === 0 ? -10 : index % 3 === 1 ? 5 : 0,
      color: palette[index % palette.length],
    };
  });
});

const topKeyword = computed(() => cloudItems.value[0]?.word || '洞察力');
</script>

<template>
  <div class="h-full flex flex-col gap-6">
    <div class="flex items-start justify-between gap-4">
      <div>
        <p
          class="text-[10px] font-black uppercase tracking-[0.35em] text-slate-500"
        >
          高频语义信号
        </p>
        <h3
          class="mt-2 text-2xl font-black tracking-tight text-[var(--text-primary)]"
        >
          关键词云
        </h3>
      </div>

      <div
        class="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 backdrop-blur-xl"
      >
        <div class="text-[10px] uppercase tracking-[0.28em] text-slate-500">
          Top Signal
        </div>
        <div class="mt-1 text-sm font-black text-white/90">
          {{ topKeyword }}
        </div>
      </div>
    </div>

    <div
      class="relative min-h-[320px] flex-1 overflow-hidden rounded-[2rem] border border-white/10 bg-[radial-gradient(circle_at_top,_rgba(192,132,252,0.18),_transparent_42%),radial-gradient(circle_at_85%_20%,_rgba(45,212,191,0.16),_transparent_32%),linear-gradient(180deg,rgba(15,23,42,0.46),rgba(15,23,42,0.18))]"
    >
      <div
        class="absolute inset-0 bg-[linear-gradient(rgba(255,255,255,0.03)_1px,transparent_1px),linear-gradient(90deg,rgba(255,255,255,0.03)_1px,transparent_1px)] bg-[size:28px_28px] opacity-40"
      ></div>
      <div
        class="absolute inset-0 bg-[radial-gradient(circle_at_center,_transparent_38%,_rgba(2,6,23,0.42)_100%)]"
      ></div>

      <svg
        viewBox="0 0 100 100"
        class="relative z-10 h-full w-full overflow-visible px-2 py-2"
      >
        <defs>
          <filter
            id="keyword-glow"
            x="-50%"
            y="-50%"
            width="200%"
            height="200%"
          >
            <feGaussianBlur stdDeviation="1.4" result="blur" />
            <feMerge>
              <feMergeNode in="blur" />
              <feMergeNode in="SourceGraphic" />
            </feMerge>
          </filter>
        </defs>

        <g v-for="item in cloudItems" :key="item.word">
          <text
            :x="item.x"
            :y="item.y"
            text-anchor="middle"
            dominant-baseline="middle"
            :transform="`rotate(${item.rotation} ${item.x} ${item.y})`"
            :style="{
              fontSize: `${item.fontSize}px`,
              fill: item.color,
              opacity: item.opacity,
              filter: 'url(#keyword-glow)',
            }"
            class="select-none font-black tracking-tight transition-all duration-300"
          >
            {{ item.word }}
          </text>
        </g>
      </svg>
    </div>
  </div>
</template>
