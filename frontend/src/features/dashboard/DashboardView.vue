<script setup>
import { ref, computed, onMounted } from 'vue';
import {
  LayoutDashboard,
  MessageSquare,
  TrendingUp,
  Activity,
  Shield,
  Heart,
  Brain,
  ChevronUp,
  Star,
  Cloud,
  Orbit,
} from 'lucide-vue-next';
import { dashboardApi } from '@/services/api';
import { useUserStore } from '@/stores/user';
import KeywordCloud from './components/KeywordCloud.vue';
import RadarSpectrum from './components/RadarSpectrum.vue';

const userStore = useUserStore();

const loading = ref(false);
const statsData = ref(null);
const trendsData = ref([]);
const keywordsData = ref([]);
const patternsData = ref([]);
const radarData = ref([]);

const fallbackPatterns = [
  { name: '煤气灯识别', percentage: 40 },
  { name: '情感勒索', percentage: 25 },
  { name: '共情响应', percentage: 20 },
  { name: '边界设立', percentage: 15 },
];

const fallbackRadar = [
  { label: '风险识别', value: 72 },
  { label: '边界感', value: 68 },
  { label: '共情力', value: 74 },
  { label: '洞察力', value: 80 },
  { label: '稳定度', value: 66 },
];

const patternColors = {
  煤气灯识别: 'bg-risk-high',
  情感勒索: 'bg-risk-mid',
  共情响应: 'bg-safe',
  边界设立: 'bg-blue-500',
};

async function loadDashboardData() {
  if (!userStore.isAuthenticated) return;
  loading.value = true;

  try {
    const [statsRes, trendsRes, keywordsRes, patternsRes, radarRes] =
      await Promise.all([
        dashboardApi.getStats(),
        dashboardApi.getTrends(30),
        dashboardApi.getKeywords(),
        dashboardApi.getPatterns(),
        dashboardApi.getRadar(),
      ]);

    statsData.value = statsRes;
    trendsData.value = trendsRes.trends || [];
    keywordsData.value = keywordsRes.keywords || [];
    patternsData.value = patternsRes.patterns || [];
    radarData.value = radarRes.radar || [];
  } catch (err) {
    console.warn('[Dashboard] 数据加载失败，展示默认值:', err.message);
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadDashboardData();
});

const stats = computed(() => [
  {
    label: '对话解码总数',
    value: statsData.value ? String(statsData.value.analysisCount) : '--',
    icon: MessageSquare,
    color: 'text-purple-400',
    trend: statsData.value ? `+${statsData.value.analysisCount}` : '--',
  },
  {
    label: '演练场实战',
    value: statsData.value ? String(statsData.value.dojoCount) : '--',
    icon: Activity,
    color: 'text-blue-400',
    trend: statsData.value ? `+${statsData.value.dojoCount}` : '--',
  },
  {
    label: '识别红旗次数',
    value: statsData.value ? String(statsData.value.flagCount) : '--',
    icon: Shield,
    color: 'text-risk-high',
    trend: statsData.value ? `+${statsData.value.flagCount}` : '--',
  },
  {
    label: '社交智慧评分',
    value: statsData.value ? String(statsData.value.wisdomScore) : '--',
    icon: Star,
    color: 'text-amber-400',
    trend: statsData.value ? `+${statsData.value.wisdomScore}` : '--',
  },
]);

const trendPath = computed(() => {
  if (!trendsData.value || trendsData.value.length === 0) {
    return 'M0 250 Q 100 230 200 180 T 400 120 T 600 80 T 800 50';
  }
  const data = trendsData.value;
  const maxCount = Math.max(...data.map((d) => Number(d.count)), 1);
  const points = data.map((d, i) => {
    const x = (i / Math.max(data.length - 1, 1)) * 800;
    const y = 280 - (Number(d.count) / maxCount) * 250;
    return `${x},${y}`;
  });
  if (points.length === 1) return `M0 280 L800 ${points[0].split(',')[1]}`;
  return `M${points.join(' L')}`;
});

const insights = computed(() => {
  const source = patternsData.value.length
    ? patternsData.value
    : fallbackPatterns;
  return source.map((item) => ({
    label: item.name,
    percentage: item.percentage,
    color: patternColors[item.name] || 'bg-purple-500',
  }));
});

const radarMetrics = computed(() => {
  return radarData.value.length ? radarData.value : fallbackRadar;
});

const dashboardSummary = computed(() => {
  const topPattern =
    [...insights.value].sort((a, b) => b.percentage - a.percentage)[0]?.label ||
    '模式洞察';
  const topKeyword = keywordsData.value[0]?.word || '识别力';
  return `你最近最常捕捉到「${topPattern}」信号，且「${topKeyword}」正在成为你的优势维度。`;
});
</script>

<template>
  <div
    class="max-w-7xl mx-auto w-full flex flex-col gap-8 pb-20 animate-in fade-in slide-in-from-bottom-8 duration-1000"
  >
    <header>
      <h2
        class="text-4xl font-black flex items-center gap-4 text-[var(--text-primary)]"
      >
        趋势看板 <LayoutDashboard class="text-purple-500 w-8 h-8" />
      </h2>
      <p class="text-slate-500 text-lg">
        追踪你的社交智慧成长曲线与心理平衡趋势
      </p>
    </header>

    <!-- Stats Grid -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div
        v-for="stat in stats"
        :key="stat.label"
        class="glass-card p-6 flex flex-col gap-4 group hover-scale relative overflow-hidden"
      >
        <div class="flex items-center justify-between">
          <div class="p-3 bg-white/5 rounded-xl">
            <component :is="stat.icon" :size="20" :class="stat.color" />
          </div>
          <span
            class="text-[10px] font-bold text-safe flex items-center gap-1 bg-safe/10 px-2 py-1 rounded-full"
          >
            <ChevronUp :size="10" /> {{ stat.trend }}
          </span>
        </div>
        <div>
          <div
            class="text-3xl font-black mb-1 tracking-tighter text-[var(--text-primary)]"
          >
            {{ stat.value }}
          </div>
          <span
            class="text-xs font-bold text-slate-500 uppercase tracking-widest"
            >{{ stat.label }}</span
          >
        </div>
        <!-- Decorative background icon -->
        <component
          :is="stat.icon"
          class="absolute -bottom-4 -right-4 text-white/5 opacity-0 group-hover:opacity-100 transition-opacity"
          :size="80"
        />
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-stretch">
      <div class="lg:col-span-8 flex flex-col">
        <div class="glass-card p-8 flex-1 flex flex-col gap-8">
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-3">
              <TrendingUp class="text-blue-500" />
              <h3 class="text-xl font-black text-[var(--text-primary)]">
                社交成长曲线 (30 Day)
              </h3>
            </div>
            <div class="flex gap-2">
              <div
                class="flex items-center gap-1.5 text-[10px] font-bold text-slate-500 uppercase"
              >
                <span class="w-2 h-2 rounded-full bg-blue-500"></span> 洞察力
              </div>
              <div
                class="flex items-center gap-1.5 text-[10px] font-bold text-slate-500 uppercase"
              >
                <span class="w-2 h-2 rounded-full bg-purple-500"></span>
                心理防线
              </div>
            </div>
          </div>

          <div class="flex-1 min-h-[300px] relative mt-4">
            <svg
              viewBox="0 0 800 300"
              class="w-full h-full drop-shadow-[0_0_20px_rgba(59,130,246,0.2)]"
            >
              <line
                v-for="i in 4"
                :key="i"
                x1="0"
                :y1="100 * (i - 1)"
                x2="800"
                :y2="100 * (i - 1)"
                stroke="rgba(255,255,255,0.05)"
                stroke-width="1"
              />

              <path
                :d="trendPath"
                fill="none"
                stroke="url(#blue-grad)"
                stroke-width="4"
                stroke-linecap="round"
                class="animate-[dash_3s_ease-out_forwards]"
              />

              <path
                d="M0 280 Q 150 260 300 190 T 500 140 T 800 90"
                fill="none"
                stroke="url(#purple-grad)"
                stroke-width="4"
                stroke-linecap="round"
                class="animate-[dash_4s_ease-out_forwards]"
              />

              <defs>
                <linearGradient id="blue-grad" x1="0" y1="0" x2="1" y2="0">
                  <stop offset="0%" stop-color="#3b82f6" />
                  <stop offset="100%" stop-color="#2dd4bf" />
                </linearGradient>
                <linearGradient id="purple-grad" x1="0" y1="0" x2="1" y2="0">
                  <stop offset="0%" stop-color="#8b5cf6" />
                  <stop offset="100%" stop-color="#ec4899" />
                </linearGradient>
              </defs>
            </svg>

            <div
              class="flex justify-between px-2 mt-4 text-[10px] font-bold text-slate-700 dark:text-slate-400 uppercase tracking-widest font-mono"
            >
              <span>Week 1</span>
              <span>Week 2</span>
              <span>Week 3</span>
              <span>Week 4</span>
            </div>
          </div>
        </div>
      </div>

      <div class="lg:col-span-4 flex flex-col">
        <div class="glass-card p-8 flex-1 flex flex-col gap-8">
          <div class="flex items-center gap-3">
            <Brain class="text-pink-500" />
            <h3 class="text-xl font-black text-[var(--text-primary)]">
              识别模式分布
            </h3>
          </div>

          <div class="space-y-6 flex-1 flex flex-col justify-center">
            <div v-for="insight in insights" :key="insight.label">
              <div class="flex justify-between text-xs font-bold mb-2">
                <span class="text-slate-500 dark:text-slate-400">{{
                  insight.label
                }}</span>
                <span class="text-[var(--text-primary)]"
                  >{{ insight.percentage }}%</span
                >
              </div>
              <div
                class="h-1.5 w-full bg-slate-900 rounded-full overflow-hidden"
              >
                <div
                  class="h-full rounded-full transition-all duration-1000"
                  :class="insight.color"
                  :style="{ width: `${insight.percentage}%` }"
                ></div>
              </div>
            </div>
          </div>

          <div
            class="p-4 bg-purple-900/10 border border-purple-500/10 rounded-2xl flex items-center gap-4"
          >
            <div class="p-2 bg-purple-500/20 rounded-lg">
              <Heart class="text-purple-400" :size="20" />
            </div>
            <div>
              <h4
                class="text-xs font-black uppercase tracking-tighter text-[var(--text-primary)]"
              >
                AI 总结
              </h4>
              <p class="text-[10px] text-slate-600 dark:text-slate-500 mt-0.5">
                {{ dashboardSummary }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-stretch">
      <div class="lg:col-span-7 flex flex-col">
        <div class="glass-card p-8 flex-1 relative overflow-hidden">
          <div
            class="absolute inset-x-0 top-0 h-24 bg-[radial-gradient(circle_at_top,_rgba(168,85,247,0.18),transparent_70%)]"
          ></div>
          <div class="relative z-10 h-full">
            <div class="mb-6 flex items-center gap-3">
              <Cloud class="text-purple-400" />
              <h3 class="text-xl font-black text-[var(--text-primary)]">
                语义关键词云
              </h3>
            </div>
            <KeywordCloud :keywords="keywordsData" />
          </div>
        </div>
      </div>

      <div class="lg:col-span-5 flex flex-col">
        <div class="glass-card p-8 flex-1 flex flex-col gap-8 overflow-hidden">
          <div class="flex items-center gap-3">
            <Orbit class="text-cyan-400" />
            <h3 class="text-xl font-black text-[var(--text-primary)]">
              社交能力雷达
            </h3>
          </div>

          <div
            class="rounded-[2rem] border border-white/10 bg-white/5 p-4 sm:p-6 backdrop-blur-xl"
          >
            <RadarSpectrum :emotions="radarMetrics" :size="320" color="blue" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes dash {
  from {
    stroke-dashoffset: 1000;
    stroke-dasharray: 1000;
  }
  to {
    stroke-dashoffset: 0;
    stroke-dasharray: 1000;
  }
}

svg {
  filter: drop-shadow(0 0 10px rgba(0, 0, 0, 0.5));
}
</style>
