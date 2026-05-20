<script setup>
import { computed } from 'vue';
import {
  Layers,
  Eye,
  Shield,
  Heart,
  Brain,
  Anchor,
  User,
} from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

const props = defineProps({
  data: {
    type: Object,
    required: true,
  },
});

const labels = {
  behavior: {
    label: '行为 (Behavior)',
    icon: Eye,
    color: 'text-sky-500',
    bg: 'bg-sky-500/10',
  },
  coping: {
    label: '应对 (Coping)',
    icon: Shield,
    color: 'text-emerald-500',
    bg: 'bg-emerald-500/10',
  },
  feelings: {
    label: '感受 (Feelings)',
    icon: Heart,
    color: 'text-rose-500',
    bg: 'bg-rose-500/10',
  },
  perceptions: {
    label: '观点 (Perceptions)',
    icon: Brain,
    color: 'text-purple-500',
    bg: 'bg-purple-500/10',
  },
  expectations: {
    label: '期待 (Expectations)',
    icon: Anchor,
    color: 'text-amber-500',
    bg: 'bg-amber-500/10',
  },
  yearnings: {
    label: '渴望 (Yearnings)',
    icon: Layers,
    color: 'text-orange-500',
    bg: 'bg-orange-500/10',
  },
  self: {
    label: '自我 (Self)',
    icon: User,
    color: 'text-indigo-500',
    bg: 'bg-indigo-500/10',
  },
};

const layers = computed(() => {
  const keys = [
    'behavior',
    'coping',
    'feelings',
    'perceptions',
    'expectations',
    'yearnings',
    'self',
  ];
  return keys
    .filter((key) => props.data[key])
    .map((key) => ({
      key,
      ...labels[key],
      value: props.data[key],
    }));
});
</script>

<template>
  <BaseCard
    class="bg-gradient-to-b from-sky-50/50 to-indigo-50/50 dark:from-slate-900/50 dark:to-indigo-950/30 border-sky-200/20"
  >
    <h3
      class="text-xs sm:text-sm font-black uppercase text-sky-600 dark:text-sky-400 tracking-[0.2em] mb-6 flex items-center gap-2"
    >
      <Layers :size="16" /> 萨提亚冰山模型
    </h3>

    <div class="relative space-y-2">
      <!-- Waterline Indicator -->
      <div
        class="absolute top-[4.5rem] left-0 right-0 border-t border-dashed border-sky-300/30 dark:border-sky-500/30 flex items-center justify-end px-2"
      >
        <span
          class="text-[10px] text-sky-400 uppercase tracking-widest bg-white/50 dark:bg-slate-900/50 px-2 rounded"
          >Waterline</span
        >
      </div>

      <div
        v-for="(layer, index) in layers"
        :key="layer.key"
        class="group relative z-10"
      >
        <div
          class="flex items-start gap-3 p-3 rounded-xl transition-all duration-300 hover:bg-white/60 dark:hover:bg-slate-800/60 border border-transparent hover:border-slate-200/50 dark:hover:border-slate-700/50"
        >
          <!-- Icon Column -->
          <div class="shrink-0 mt-1">
            <div :class="['p-1.5 rounded-lg', layer.bg, layer.color]">
              <component :is="layer.icon" :size="14" />
            </div>
          </div>

          <!-- Content Column -->
          <div class="flex-1 min-w-0">
            <div class="flex items-baseline justify-between mb-1">
              <span
                :class="[
                  'text-xs font-bold uppercase tracking-wider',
                  layer.color,
                ]"
              >
                {{ layer.label }}
              </span>
            </div>
            <p
              class="text-sm text-slate-600 dark:text-slate-300 leading-relaxed font-medium"
            >
              {{ layer.value }}
            </p>
          </div>
        </div>

        <!-- Connector Line -->
        <div
          v-if="index < layers.length - 1"
          class="absolute left-[1.125rem] top-10 bottom-0 w-px bg-slate-200 dark:bg-slate-700/50 -z-10 group-hover:bg-sky-200 dark:group-hover:bg-sky-800/50 transition-colors"
        ></div>
      </div>
    </div>
  </BaseCard>
</template>
