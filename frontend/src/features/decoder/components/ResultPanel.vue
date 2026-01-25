<script setup>
import { computed } from 'vue';
import { Sparkles, Scale, Flame, AlertTriangle, TrendingUp, HeartHandshake, Lightbulb, Shield, Info } from 'lucide-vue-next';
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

const powerStatus = computed(() => {
  if (!props.result?.powerBalance) return null;
  const { user, opponent } = props.result.powerBalance;
  if (user > opponent) return { text: '主导', color: 'text-safe', bg: 'bg-safe/20' };
  if (user < opponent) return { text: '配合', color: 'text-risk-high', bg: 'bg-risk-high/20' };
  return { text: '均衡', color: 'text-risk-mid', bg: 'bg-risk-mid/20' };
});
</script>

<template>
  <div v-if="result" class="space-y-6 sm:space-y-8 animate-in fade-in slide-in-from-bottom-8 duration-1000">
    <!-- Component 1: Relationship Weather (Immersive Summary) -->
    <RelationshipWeather :summary="result.analysisSummary" />

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <!-- Component 2: Radar Spectrum (New Visualization) -->
      <BaseCard class="flex flex-col items-center justify-center p-8 bg-white/5 dark:bg-slate-900/40 border-white/10 backdrop-blur-md">
        <h3 class="w-full text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-8 flex items-center gap-2">
          <Sparkles :size="16" class="text-purple-500" /> 情感多维模型
        </h3>
        <RadarSpectrum :emotions="result.emotions" :size="260" />
      </BaseCard>

      <!-- Component 3: Interaction Balance (Refined) -->
      <BaseCard v-if="result.powerBalance" class="bg-white/5 dark:bg-slate-900/40 border-white/10 backdrop-blur-md flex flex-col">
        <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-8 flex items-center gap-2">
          <Scale :size="16" class="text-blue-500" /> 权力互动平衡
        </h3>
        <div class="flex-1 flex flex-col justify-center">
          <div class="flex items-center justify-between gap-6 px-4">
            <div class="flex-1 text-center group">
              <div class="text-3xl sm:text-4xl font-black text-slate-900 dark:text-white transition-transform group-hover:scale-110 duration-500">{{ result.powerBalance.user }}</div>
              <div class="text-[10px] sm:text-xs font-bold text-slate-500 mt-2 uppercase tracking-widest">你</div>
            </div>
            
            <div class="relative">
              <div :class="['px-5 sm:px-6 py-2.5 sm:py-3 rounded-2xl font-black text-sm sm:text-lg whitespace-nowrap transition-all duration-500 shadow-lg', powerStatus?.bg, powerStatus?.color]">
                {{ powerStatus?.text }}
              </div>
              <div class="absolute -bottom-2 left-1/2 -translate-x-1/2 w-1 h-1 bg-current opacity-20 blur-sm"></div>
            </div>

            <div class="flex-1 text-center group">
              <div class="text-3xl sm:text-4xl font-black text-slate-900 dark:text-white transition-transform group-hover:scale-110 duration-500">{{ result.powerBalance.opponent }}</div>
              <div class="text-[10px] sm:text-xs font-bold text-slate-500 mt-2 uppercase tracking-widest">对方</div>
            </div>
          </div>
          
          <div class="mt-8 p-4 bg-slate-100/5 dark:bg-slate-800/20 rounded-2xl border border-white/5 flex gap-3 items-start">
            <Info :size="14" class="text-slate-400 mt-0.5 shrink-0" />
            <p class="text-xs sm:text-sm text-slate-500 dark:text-slate-400 italic">
              "{{ result.powerBalance.reason }}"
            </p>
          </div>
        </div>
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
        <p class="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed font-medium">{{ result.strategies.soft }}</p>
      </div>

      <div class="group p-6 bg-gradient-to-br from-purple-500/5 to-purple-500/10 dark:from-purple-500/10 dark:to-purple-500/20 rounded-[2rem] border border-purple-500/20 shadow-sm hover:shadow-purple-500/10 transition-all duration-500 hover:-translate-y-1">
        <div class="flex items-center gap-3 mb-4">
          <div class="p-2 bg-purple-500/20 rounded-xl text-purple-500">
            <Shield :size="20" />
          </div>
          <span class="text-sm font-black text-purple-600 dark:text-purple-400 uppercase tracking-widest">边界维护</span>
        </div>
        <p class="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed font-medium">{{ result.strategies.firm }}</p>
      </div>
    </div>
  </div>
</template>


