<script setup>
import { ref, computed } from 'vue';
import {
  Sparkles,
  Flame,
  AlertTriangle,
  TrendingUp,
  HeartHandshake,
  Lightbulb,
  Shield,
  Info,
  BrainCircuit,
  MessageCircle,
} from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';
import RadarSpectrum from './RadarSpectrum.vue';
import RelationshipWeather from './RelationshipWeather.vue';
import IcebergModel from './IcebergModel.vue';
import PowerDynamics from './PowerDynamics.vue';

const props = defineProps({
  result: {
    type: Object,
    default: null,
  },
});

const activeChart = ref('emotion'); // 'emotion' | 'personality'

const bigFiveData = computed(() => {
  if (!props.result?.bigFive) return [];
  const map = {
    openness: { label: '开放性', short: 'O' },
    conscientiousness: { label: '尽责性', short: 'C' },
    extraversion: { label: '外向性', short: 'E' },
    agreeableness: { label: '宜人性', short: 'A' },
    neuroticism: { label: '神经质', short: 'N' },
  };

  return Object.entries(props.result.bigFive).map(([key, value]) => ({
    label: map[key]?.label || key,
    value: value,
  }));
});

const getEmotionColorClass = (color) => {
  const colors = {
    red: 'bg-risk-high shadow-[0_0_12px_rgba(239,68,68,0.4)]',
    orange: 'bg-risk-mid shadow-[0_0_12px_rgba(249,115,22,0.4)]',
    safe: 'bg-safe shadow-[0_0_12px_rgba(34,197,94,0.4)]',
    pink: 'bg-emotion shadow-[0_0_12px_rgba(236,72,153,0.4)]',
  };
  return colors[color] || colors.orange;
};
</script>

<template>
  <div
    v-if="result"
    class="space-y-6 sm:space-y-8 animate-in fade-in slide-in-from-bottom-8 duration-1000"
  >
    <!-- Component 1: Relationship Weather (Immersive Summary) -->
    <RelationshipWeather
      :summary="result.analysisSummary"
      :atmosphere="result.atmosphere"
    />

    <!-- Component 2: Flags & Focus (Clean) - 沟通雷点提示靠前 -->
    <BaseCard
      v-if="
        (result.flags && result.flags.length) ||
        (result.gottmanCheck && result.gottmanCheck.length)
      "
      class="bg-white/5 dark:bg-slate-900/40 border-white/10"
    >
      <h3
        class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-4 flex items-center gap-2"
      >
        <Lightbulb :size="16" class="text-yellow-500" /> 沟通雷点提示
      </h3>

      <!-- Existing Flags -->
      <div
        v-if="result.flags && result.flags.length"
        class="flex flex-wrap gap-2 mb-4"
      >
        <span
          v-for="(flag, idx) in result.flags"
          :key="'flag-' + idx"
          class="px-3 py-1.5 bg-risk-high/10 border border-risk-high/20 rounded-full text-xs font-black text-risk-high uppercase tracking-wider"
        >
          {{ flag.type }}
        </span>
      </div>

      <!-- Gottman Flags -->
      <div
        v-if="result.gottmanCheck && result.gottmanCheck.length"
        class="flex flex-wrap gap-2 mb-4"
      >
        <span
          v-for="(flag, idx) in result.gottmanCheck"
          :key="'gottman-' + idx"
          class="flex items-center gap-1 px-3 py-1.5 bg-red-500/10 border border-red-500/20 rounded-full text-xs font-black text-red-500 uppercase tracking-wider"
        >
          <Flame :size="12" /> {{ flag.label }} ({{ flag.severity }})
        </span>
      </div>

      <p
        v-if="result.flags?.[0]?.description"
        class="text-sm text-slate-500 dark:text-slate-300 leading-relaxed"
      >
        {{ result.flags[0].description }}
      </p>
    </BaseCard>

    <!-- Component 3: Strategies (High Quality Cards) - 沟通建议靠前 -->
    <div
      v-if="result.strategies"
      class="grid grid-cols-1 md:grid-cols-2 gap-4 sm:gap-6"
    >
      <div
        class="group p-6 bg-gradient-to-br from-safe/5 to-safe/10 dark:from-safe/10 dark:to-safe/20 rounded-[2rem] border border-safe/20 shadow-sm hover:shadow-safe/10 transition-all duration-500 hover:-translate-y-1"
      >
        <div class="flex items-center gap-3 mb-4">
          <div class="p-2 bg-safe/20 rounded-xl text-safe">
            <HeartHandshake :size="20" />
          </div>
          <span class="text-sm font-black text-safe uppercase tracking-widest"
            >共情连接</span
          >
        </div>
        <div class="space-y-4">
          <p
            class="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed font-medium"
          >
            {{
              typeof result.strategies.soft === 'string'
                ? result.strategies.soft
                : result.strategies.soft.analysis
            }}
          </p>
          <div
            v-if="result.strategies.soft.suggestion"
            class="mt-4 p-4 bg-white/50 dark:bg-slate-800/40 rounded-2xl border border-safe/10 shadow-inner"
          >
            <div
              class="text-[10px] font-black text-safe/60 uppercase tracking-widest mb-2 flex items-center gap-1.5"
            >
              <Sparkles :size="10" /> 回复示例
            </div>
            <p
              class="text-xs sm:text-sm text-slate-600 dark:text-slate-300 italic leading-relaxed"
            >
              "{{ result.strategies.soft.suggestion }}"
            </p>
          </div>
        </div>
      </div>

      <div
        class="group p-6 bg-gradient-to-br from-purple-500/5 to-purple-500/10 dark:from-purple-500/10 dark:to-purple-500/20 rounded-[2rem] border border-purple-500/20 shadow-sm hover:shadow-purple-500/10 transition-all duration-500 hover:-translate-y-1"
      >
        <div class="flex items-center gap-3 mb-4">
          <div class="p-2 bg-purple-500/20 rounded-xl text-purple-500">
            <Shield :size="20" />
          </div>
          <span
            class="text-sm font-black text-purple-600 dark:text-purple-400 uppercase tracking-widest"
            >边界维护</span
          >
        </div>
        <div class="space-y-4">
          <p
            class="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed font-medium"
          >
            {{
              typeof result.strategies.firm === 'string'
                ? result.strategies.firm
                : result.strategies.firm.analysis
            }}
          </p>
          <div
            v-if="result.strategies.firm.suggestion"
            class="mt-4 p-4 bg-white/50 dark:bg-slate-800/40 rounded-2xl border border-purple-500/10 shadow-inner"
          >
            <div
              class="text-[10px] font-black text-purple-500/60 uppercase tracking-widest mb-2 flex items-center gap-1.5"
            >
              <Sparkles :size="10" /> 回复示例
            </div>
            <p
              class="text-xs sm:text-sm text-slate-600 dark:text-slate-300 italic leading-relaxed"
            >
              "{{ result.strategies.firm.suggestion }}"
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- Component 4: Professional Models - 专业模型结果放在底部 -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <!-- Component 4.1: Radar Spectrum (Swappable) -->
      <BaseCard
        class="md:col-span-2 flex flex-col items-center justify-center p-8 bg-white/5 dark:bg-slate-900/40 border-white/10 backdrop-blur-md relative overflow-hidden"
      >
        <!-- Tabs -->
        <div
          class="absolute top-6 flex gap-2 p-1 bg-slate-100 dark:bg-slate-800 rounded-lg"
        >
          <button
            @click="activeChart = 'emotion'"
            class="px-3 py-1.5 rounded-md text-xs font-bold transition-all"
            :class="
              activeChart === 'emotion'
                ? 'bg-white dark:bg-slate-700 text-purple-600 shadow-sm'
                : 'text-slate-400 hover:text-slate-600'
            "
          >
            情感维度
          </button>
          <button
            v-if="result.bigFive"
            @click="activeChart = 'personality'"
            class="px-3 py-1.5 rounded-md text-xs font-bold transition-all"
            :class="
              activeChart === 'personality'
                ? 'bg-white dark:bg-slate-700 text-blue-500 shadow-sm'
                : 'text-slate-400 hover:text-slate-600'
            "
          >
            大五人格
          </button>
        </div>

        <div
          class="mt-8 transition-all duration-500 w-full flex justify-center"
        >
          <div
            v-if="activeChart === 'emotion'"
            class="flex flex-col items-center animate-in fade-in slide-in-from-right-4"
          >
            <h3
              class="w-full text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-8 flex items-center justify-center gap-2"
            >
              <Sparkles :size="16" class="text-purple-500" /> 情感多维模型
            </h3>
            <RadarSpectrum :emotions="result.emotions" :size="260" />
          </div>

          <div
            v-else-if="activeChart === 'personality' && result.bigFive"
            class="flex flex-col items-center animate-in fade-in slide-in-from-right-4"
          >
            <h3
              class="w-full text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-8 flex items-center justify-center gap-2"
            >
              <BrainCircuit :size="16" class="text-blue-500" /> BIG FIVE
              人格画像
            </h3>
            <RadarSpectrum
              :emotions="bigFiveData"
              :size="260"
              color="blue"
            />
          </div>
        </div>
      </BaseCard>

      <!-- Component 4.2: Subtext Decoder (Four-Sides Model) -->
      <BaseCard
        v-if="result.subtext"
        class="md:col-span-2 bg-white/5 dark:bg-slate-900/40 border-white/10"
      >
        <h3
          class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-6 flex items-center gap-2"
        >
          <MessageCircle :size="16" class="text-emerald-500" /> 潜台词解码
          (四耳模型)
        </h3>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <!-- 1. Fact -->
          <div
            class="p-4 rounded-xl bg-slate-50/50 dark:bg-slate-800/30 border border-slate-200/50 dark:border-slate-700/50"
          >
            <div
              class="text-[10px] uppercase tracking-wider text-slate-400 font-bold mb-1"
            >
              事实层面 (Fact)
            </div>
            <div
              class="text-sm font-medium text-slate-700 dark:text-slate-200"
            >
              {{ result.subtext.fact || '无事实信息' }}
            </div>
          </div>

          <!-- 2. Self Disclosure -->
          <div
            class="p-4 rounded-xl bg-blue-50/50 dark:bg-blue-900/10 border border-blue-200/50 dark:border-blue-700/50"
          >
            <div
              class="text-[10px] uppercase tracking-wider text-blue-400 font-bold mb-1"
            >
              自我表达 (Self)
            </div>
            <div
              class="text-sm font-medium text-slate-700 dark:text-slate-200"
            >
              {{ result.subtext.selfDisclosure || '无自我表达' }}
            </div>
          </div>

          <!-- 3. Relationship -->
          <div
            class="p-4 rounded-xl bg-purple-50/50 dark:bg-purple-900/10 border border-purple-200/50 dark:border-purple-700/50"
          >
            <div
              class="text-[10px] uppercase tracking-wider text-purple-400 font-bold mb-1"
            >
              关系层面 (Relation)
            </div>
            <div
              class="text-sm font-medium text-slate-700 dark:text-slate-200"
            >
              {{ result.subtext.relationship || '无关系信息' }}
            </div>
          </div>

          <!-- 4. Appeal -->
          <div
            class="p-4 rounded-xl bg-orange-50/50 dark:bg-orange-900/10 border border-orange-200/50 dark:border-orange-700/50"
          >
            <div
              class="text-[10px] uppercase tracking-wider text-orange-400 font-bold mb-1"
            >
              诉求层面 (Appeal)
            </div>
            <div
              class="text-sm font-medium text-slate-700 dark:text-slate-200"
            >
              {{ result.subtext.appeal || '无明确诉求' }}
            </div>
          </div>
        </div>
      </BaseCard>

      <!-- Component 4.3: Power Balance -->
      <PowerDynamics
        v-if="result.powerBalance"
        :data="result.powerBalance"
        class="md:col-span-2"
      />

      <!-- Component 4.4: Satir Iceberg -->
      <IcebergModel
        v-if="result.icebergAnalysis"
        :data="{
          coping: result.icebergAnalysis.copingStance,
          expectations: result.icebergAnalysis.expectations,
          yearnings: result.icebergAnalysis.yearnings,
          self: result.icebergAnalysis.self
        }"
        class="md:col-span-2"
      />

      <!-- Component 4.5: Psychological Deep Dive (New) -->
      <BaseCard
        v-if="result.egoAnalysis"
        class="md:col-span-2 bg-white/5 dark:bg-slate-900/40 border-white/10"
      >
        <h3
          class="text-xs sm:text-sm font-black uppercase text-slate-500 tracking-[0.2em] mb-4 flex items-center gap-2"
        >
          <Info :size="16" class="text-blue-500" /> 心理交互分析 (TA模型)
        </h3>
        <div class="flex items-center gap-4 mb-3">
          <div
            class="px-3 py-1 bg-blue-500/10 text-blue-500 rounded-lg text-sm font-bold border border-blue-500/20"
          >
            {{ result.egoAnalysis.state }}
          </div>
          <div
            class="h-2 flex-1 bg-slate-100 dark:bg-slate-800 rounded-full overflow-hidden"
          >
            <div
              class="h-full bg-blue-500 transition-all duration-1000"
              :style="{ width: `${result.egoAnalysis.score}%` }"
            ></div>
          </div>
          <span class="text-xs font-mono text-slate-400"
            >{{ result.egoAnalysis.score }}%</span
          >
        </div>
        <p class="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
          {{ result.egoAnalysis.description }}
        </p>
      </BaseCard>

      <!-- Component 4.6: Relationship Context (New) -->
      <BaseCard
        v-if="result.relationshipAnalysis"
        class="md:col-span-2 bg-purple-500/5 border-purple-500/10"
      >
        <h3
          class="text-xs sm:text-sm font-black uppercase text-purple-500 tracking-[0.2em] mb-2 flex items-center gap-2"
        >
          <HeartHandshake :size="16" /> 关系动力视角
        </h3>
        <p
          class="text-sm text-purple-900 dark:text-purple-100/90 leading-relaxed font-medium"
        >
          {{ result.relationshipAnalysis }}
        </p>
      </BaseCard>
    </div>
  </div>
</template>
