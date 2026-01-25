<script setup>
import { computed } from 'vue';
import { Sparkles, Flame, AlertTriangle, TrendingUp, HeartHandshake, Lightbulb, Shield, Info } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';
import RadarSpectrum from './RadarSpectrum.vue';
import RelationshipWeather from './RelationshipWeather.vue';

const props = defineProps({
  result: {
    type: Object,
    default: null
  }
});

const getEmotionColorClass = (color) => {
  const colors = {
    red: 'bg-risk-high shadow-[0_0_12px_rgba(239,68,68,0.4)]',
    orange: 'bg-risk-mid shadow-[0_0_12px_rgba(249,115,22,0.4)]',
    safe: 'bg-safe shadow-[0_0_12px_rgba(34,197,94,0.4)]',
    pink: 'bg-emotion shadow-[0_0_12px_rgba(236,72,153,0.4)]'
  };
  return colors[color] || colors.orange;
};

</script>

<template>
  <div v-if="result" class="space-y-6 sm:space-y-8 animate-in fade-in slide-in-from-bottom-8 duration-1000">
    <!-- Component 1: Relationship Weather (Immersive Summary) -->
    <RelationshipWeather :summary="result.analysisSummary" />

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <!-- Component 2: Radar Spectrum (New Visualization) -->
      <BaseCard class="md:col-span-2 flex flex-col items-center justify-center p-8 bg-white/5 dark:bg-slate-900/40 border-white/10 backdrop-blur-md">
        <h3 class="w-full text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-8 flex items-center gap-2">
          <Sparkles :size="16" class="text-purple-500" /> 情感多维模型
        </h3>
        <RadarSpectrum :emotions="result.emotions" :size="260" />
      </BaseCard>
    </div>

    <!-- Component 4: Flags & Focus (Clean) -->
    <BaseCard v-if="result.flags && result.flags.length" class="bg-white/5 dark:bg-slate-900/40 border-white/10">
      <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-4 flex items-center gap-2">
        <Lightbulb :size="16" class="text-yellow-500" /> 沟通雷点提示
      </h3>
      <div class="flex flex-wrap gap-2 mb-4">
        <span
          v-for="(flag, idx) in result.flags"
          :key="idx"
          class="px-3 py-1.5 bg-risk-high/10 border border-risk-high/20 rounded-full text-xs font-black text-risk-high uppercase tracking-wider"
        >
          {{ flag.type }}
        </span>
      </div>
      <p v-if="result.flags[0]?.description" class="text-sm text-slate-500 dark:text-slate-300 leading-relaxed">
        {{ result.flags[0].description }}
      </p>
    </BaseCard>

    <!-- Component 5: Strategies (High Quality Cards) -->
    <div v-if="result.strategies" class="grid grid-cols-1 md:grid-cols-2 gap-4 sm:gap-6">
      <div class="group p-6 bg-gradient-to-br from-safe/5 to-safe/10 dark:from-safe/10 dark:to-safe/20 rounded-[2rem] border border-safe/20 shadow-sm hover:shadow-safe/10 transition-all duration-500 hover:-translate-y-1">
        <div class="flex items-center gap-3 mb-4">
          <div class="p-2 bg-safe/20 rounded-xl text-safe">
            <HeartHandshake :size="20" />
          </div>
          <span class="text-sm font-black text-safe uppercase tracking-widest">共情连接</span>
        </div>
        <div class="space-y-4">
          <p class="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed font-medium">
            {{ typeof result.strategies.soft === 'string' ? result.strategies.soft : result.strategies.soft.analysis }}
          </p>
          <div v-if="result.strategies.soft.suggestion" class="mt-4 p-4 bg-white/50 dark:bg-slate-800/40 rounded-2xl border border-safe/10 shadow-inner">
            <div class="text-[10px] font-black text-safe/60 uppercase tracking-widest mb-2 flex items-center gap-1.5">
              <Sparkles :size="10" /> 回复示例
            </div>
            <p class="text-xs sm:text-sm text-slate-600 dark:text-slate-300 italic leading-relaxed">
              "{{ result.strategies.soft.suggestion }}"
            </p>
          </div>
        </div>
      </div>

      <div class="group p-6 bg-gradient-to-br from-purple-500/5 to-purple-500/10 dark:from-purple-500/10 dark:to-purple-500/20 rounded-[2rem] border border-purple-500/20 shadow-sm hover:shadow-purple-500/10 transition-all duration-500 hover:-translate-y-1">
        <div class="flex items-center gap-3 mb-4">
          <div class="p-2 bg-purple-500/20 rounded-xl text-purple-500">
            <Shield :size="20" />
          </div>
          <span class="text-sm font-black text-purple-600 dark:text-purple-400 uppercase tracking-widest">边界维护</span>
        </div>
        <div class="space-y-4">
          <p class="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed font-medium">
            {{ typeof result.strategies.firm === 'string' ? result.strategies.firm : result.strategies.firm.analysis }}
          </p>
          <div v-if="result.strategies.firm.suggestion" class="mt-4 p-4 bg-white/50 dark:bg-slate-800/40 rounded-2xl border border-purple-500/10 shadow-inner">
            <div class="text-[10px] font-black text-purple-500/60 uppercase tracking-widest mb-2 flex items-center gap-1.5">
              <Sparkles :size="10" /> 回复示例
            </div>
            <p class="text-xs sm:text-sm text-slate-600 dark:text-slate-300 italic leading-relaxed">
              "{{ result.strategies.firm.suggestion }}"
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>


