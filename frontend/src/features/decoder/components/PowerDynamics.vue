<script setup>
import { computed } from 'vue';
import { Scale } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

const props = defineProps({
  data: {
    type: [Object, String],
    required: true,
  },
});

const normalizedData = computed(() => {
  if (typeof props.data === 'string') {
    return {
      description: props.data,
      score: 50, // Default to balanced if no score
      label: '分析',
    };
  }
  return {
    description: props.data.analysis || props.data.description,
    score: props.data.user ?? 50,
    label: props.data.label || '权力动态',
  };
});

const position = computed(() => {
  const score = Math.max(5, Math.min(95, normalizedData.value.score));
  return `${score}%`;
});

const statusColor = computed(() => {
  const score = normalizedData.value.score;
  if (score > 60) return 'text-purple-500';
  if (score < 40) return 'text-orange-500';
  return 'text-emerald-500';
});

const displayLabel = computed(() => {
  const score = normalizedData.value.score;
  if (score > 60) return '掌握主动';
  if (score < 40) return '处于被动';
  return '势均力敌';
});
</script>

<template>
  <BaseCard class="bg-white/5 dark:bg-slate-900/40 border-white/10">
    <div class="flex items-center justify-between mb-6">
      <h3
        class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] flex items-center gap-2"
      >
        <Scale :size="16" class="text-indigo-500" /> 权力天平
      </h3>
      <div
        v-if="typeof data !== 'string'"
        :class="['text-xs font-bold px-2 py-1 rounded bg-white/5', statusColor]"
      >
        {{ displayLabel }}
      </div>
    </div>

    <div class="space-y-4">
      <!-- Visual Scale -->
      <div
        v-if="typeof data !== 'string'"
        class="relative h-12 select-none bg-slate-100 dark:bg-slate-800/50 rounded-xl overflow-hidden shadow-inner"
      >
        <!-- Center Line -->
        <div
          class="absolute inset-y-0 left-1/2 w-0.5 bg-slate-300 dark:bg-slate-600/50 z-0"
        ></div>

        <!-- Gradient Background -->
        <div
          class="absolute inset-0 bg-gradient-to-r from-orange-500/5 via-transparent to-purple-500/5 pointer-events-none"
        ></div>

        <!-- Labels -->
        <div class="absolute inset-y-0 left-3 flex items-center">
          <span
            class="text-[10px] font-black text-slate-400 uppercase tracking-widest"
            >Other</span
          >
        </div>
        <div class="absolute inset-y-0 right-3 flex items-center">
          <span
            class="text-[10px] font-black text-slate-400 uppercase tracking-widest"
            >You</span
          >
        </div>

        <!-- Marker -->
        <div
          class="absolute top-1/2 w-1.5 h-8 -mt-4 bg-indigo-500 rounded-full shadow-[0_0_12px_rgba(99,102,241,0.6)] transition-all duration-1000 ease-out z-10"
          :style="{ left: position }"
        ></div>
      </div>

      <p class="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
        {{ normalizedData.description }}
      </p>
    </div>
  </BaseCard>
</template>
