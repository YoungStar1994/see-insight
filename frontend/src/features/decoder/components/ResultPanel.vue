<script setup>
import { computed } from 'vue';
import { Sparkles, Scale, Flame, AlertTriangle, TrendingUp, HeartHandshake, Lightbulb } from 'lucide-vue-next';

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
  <div v-if="result" class="space-y-4 sm:space-y-6 animate-in fade-in slide-in-from-bottom-4 duration-500">
    <div v-if="result.emotions" class="glass-card p-4 sm:p-6">
      <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-widest mb-3 sm:mb-4 flex items-center gap-2">
        <Flame :size="16" class="text-orange-500" /> 情绪光谱
      </h3>
      <div class="space-y-3">
        <div
          v-for="emotion in result.emotions"
          :key="emotion.label"
          class="flex items-center gap-3 sm:gap-4"
        >
          <span class="w-16 sm:w-24 text-xs sm:text-sm text-slate-500 dark:text-slate-400 truncate">{{ emotion.label }}</span>
          <div class="flex-1 h-2 sm:h-3 bg-slate-200 dark:bg-slate-800 rounded-full overflow-hidden">
            <div
              :class="['h-full rounded-full transition-all duration-1000', getEmotionColorClass(emotion.color)]"
              :style="{ width: `${emotion.value}%` }"
            ></div>
          </div>
          <span class="w-8 sm:w-12 text-right text-xs sm:text-sm font-mono" :class="getEmotionColorClass(emotion.color)">
            {{ emotion.value }}
          </span>
        </div>
      </div>
    </div>

    <div v-if="result.powerBalance" class="glass-card p-4 sm:p-6">
      <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-widest mb-3 sm:mb-4 flex items-center gap-2">
        <Scale :size="16" class="text-blue-500" /> 互动平衡
      </h3>
      <div class="flex items-center justify-between gap-2 sm:gap-6">
        <div class="flex-1 text-center">
          <div class="text-2xl sm:text-3xl font-black text-slate-900 dark:text-slate-200">{{ result.powerBalance.user }}</div>
          <div class="text-[10px] sm:text-xs text-slate-500 mt-1">你的状态</div>
        </div>
        <div :class="['px-3 sm:px-4 py-1.5 sm:py-2 rounded-xl font-black text-sm sm:text-base whitespace-nowrap transition-colors duration-300', powerStatus?.bg, powerStatus?.color]">
          {{ powerStatus?.text }}
        </div>
        <div class="flex-1 text-center">
          <div class="text-2xl sm:text-3xl font-black text-slate-900 dark:text-slate-200">{{ result.powerBalance.opponent }}</div>
          <div class="text-[10px] sm:text-xs text-slate-500 mt-1">对方状态</div>
        </div>
      </div>
      <p v-if="result.powerBalance.reason" class="text-xs sm:text-sm text-slate-500 dark:text-slate-400 text-center mt-3 sm:mt-4 italic">
        "{{ result.powerBalance.reason }}"
      </p>
    </div>

    <div v-if="result.flags && result.flags.length" class="glass-card p-4 sm:p-6">
      <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-widest mb-3 sm:mb-4 flex items-center gap-2">
        <Lightbulb :size="16" class="text-yellow-500" /> 关注焦点
      </h3>
      <div class="flex flex-wrap gap-2">
        <span
          v-for="(flag, idx) in result.flags"
          :key="idx"
          class="px-2 sm:px-3 py-1 sm:py-1.5 bg-risk-high/10 border border-risk-high/20 rounded-lg text-xs font-medium text-risk-high"
        >
          {{ flag.type }}
        </span>
      </div>
      <p v-if="result.flags[0]?.description" class="text-xs sm:text-sm text-slate-500 dark:text-slate-400 mt-2 sm:mt-3">
        {{ result.flags[0].description }}
      </p>
    </div>

    <div v-if="result.strategies" class="glass-card p-4 sm:p-6">
      <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-widest mb-3 sm:mb-4 flex items-center gap-2">
        <TrendingUp :size="16" class="text-green-500" /> 建设性回应
      </h3>
      <div class="grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4">
        <div class="p-3 sm:p-4 bg-white/50 dark:bg-slate-900/50 rounded-xl border border-safe/20 shadow-sm dark:shadow-none transition-colors duration-300">
          <div class="flex items-center gap-2 mb-2">
            <HeartHandshake :size="14" class="text-safe" />
            <span class="text-[10px] sm:text-xs font-bold text-safe uppercase">共情连接</span>
          </div>
          <p class="text-xs sm:text-sm text-slate-700 dark:text-slate-300">{{ result.strategies.soft }}</p>
        </div>
        <div class="p-3 sm:p-4 bg-white/50 dark:bg-slate-900/50 rounded-xl border border-purple-500/20 shadow-sm dark:shadow-none transition-colors duration-300">
          <div class="flex items-center gap-2 mb-2">
            <Shield :size="14" class="text-purple-600 dark:text-purple-400" />
            <span class="text-[10px] sm:text-xs font-bold text-purple-600 dark:text-purple-400 uppercase">边界维护</span>
          </div>
          <p class="text-xs sm:text-sm text-slate-700 dark:text-slate-300">{{ result.strategies.firm }}</p>
        </div>
      </div>
    </div>

    <div v-if="result.analysisSummary" class="glass-card p-4 sm:p-6 bg-gradient-to-br from-purple-500/10 to-indigo-500/10 border-purple-500/20 shadow-xl shadow-purple-900/10 dark:shadow-purple-900/30">
      <h3 class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-widest mb-2 sm:mb-3 flex items-center gap-2">
        <Sparkles :size="16" class="text-purple-600 dark:text-purple-400" /> 关系发展指引
      </h3>
      <p class="text-base sm:text-lg font-medium text-slate-900 dark:text-white leading-relaxed">
        {{ result.analysisSummary }}
      </p>
    </div>
  </div>
</template>

<script>
import { Scale, Flame, AlertTriangle, TrendingUp, HeartHandshake, Shield, Lightbulb } from 'lucide-vue-next';

export default {
  components: { Scale, Flame, AlertTriangle, TrendingUp, HeartHandshake, Shield, Lightbulb }
};
</script>
