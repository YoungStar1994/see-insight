<script setup>
import { computed } from 'vue';

const props = defineProps({
  emotions: {
    type: Array,
    required: true,
    default: () => []
  },
  size: {
    type: Number,
    default: 300
  }
});

const center = computed(() => props.size / 2);
const radius = computed(() => (props.size / 2) * 0.8);

const points = computed(() => {
  if (!props.emotions || props.emotions.length === 0) return '';
  
  const angleStep = (Math.PI * 2) / props.emotions.length;
  
  return props.emotions.map((emotion, i) => {
    const value = Math.max(0, Math.min(100, emotion.value)) / 100;
    const x = center.value + Math.cos(i * angleStep - Math.PI / 2) * radius.value * value;
    const y = center.value + Math.sin(i * angleStep - Math.PI / 2) * radius.value * value;
    return `${x},${y}`;
  }).join(' ');
});

const axisPoints = computed(() => {
  if (!props.emotions || props.emotions.length === 0) return [];
  const angleStep = (Math.PI * 2) / props.emotions.length;
  
  return props.emotions.map((emotion, i) => {
    const x = center.value + Math.cos(i * angleStep - Math.PI / 2) * radius.value;
    const y = center.value + Math.sin(i * angleStep - Math.PI / 2) * radius.value;
    const lx = center.value + Math.cos(i * angleStep - Math.PI / 2) * (radius.value + 20);
    const ly = center.value + Math.sin(i * angleStep - Math.PI / 2) * (radius.value + 20);
    return { x, y, lx, ly, label: emotion.label };
  });
});

const webLevels = [0.2, 0.4, 0.6, 0.8, 1];
const webs = computed(() => {
  if (!props.emotions || props.emotions.length === 0) return [];
  const angleStep = (Math.PI * 2) / props.emotions.length;
  
  return webLevels.map(level => {
    return props.emotions.map((_, i) => {
      const x = center.value + Math.cos(i * angleStep - Math.PI / 2) * radius.value * level;
      const y = center.value + Math.sin(i * angleStep - Math.PI / 2) * radius.value * level;
      return `${x},${y}`;
    }).join(' ');
  });
});
</script>

<template>
  <div v-if="emotions && emotions.length" class="radar-spectrum flex flex-col items-center">
    <svg :width="size" :height="size" class="drop-shadow-2xl">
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
        fill="rgba(147, 51, 234, 0.2)"
        stroke="rgba(147, 51, 234, 0.8)"
        stroke-width="3"
        class="data-polygon transition-all duration-700 ease-out"
      />

      <!-- Labels -->
      <text
        v-for="(axis, i) in axisPoints"
        :key="i"
        :x="axis.lx"
        :y="axis.ly"
        text-anchor="middle"
        dominant-baseline="middle"
        class="text-[10px] sm:text-xs font-bold fill-slate-500 dark:fill-slate-400"
      >
        {{ axis.label }}
      </text>
    </svg>
  </div>
</template>

<style scoped>
.data-polygon {
  filter: drop-shadow(0 0 8px rgba(147, 51, 234, 0.4));
}
</style>
