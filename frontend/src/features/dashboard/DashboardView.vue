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
} from 'lucide-vue-next';
import api from '@/services/axiosInstance';
import { useUserStore } from '@/stores/user';

const userStore = useUserStore();

// 状态
const loading = ref(false);
const statsData = ref(null);
const trendsData = ref([]);

// 加载数据
async function loadDashboardData() {
  if (!userStore.isAuthenticated) return;
  loading.value = true;
  try {
    const [statsRes, trendsRes] = await Promise.all([
      api.get('/insight/dashboard/stats'),
      api.get('/insight/dashboard/trends', { params: { days: 30 } }),
    ]);
    if (statsRes.data.code === '200') {
      statsData.value = statsRes.data.data;
    }
    if (trendsRes.data.code === '200') {
      trendsData.value = trendsRes.data.data.trends || [];
    }
  } catch (err) {
    console.warn('[Dashboard] 数据加载失败，展示默认值:', err.message);
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadDashboardData();
});

// 动态统计数据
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
    value: '--',
    icon: Shield,
    color: 'text-risk-high',
    trend: '--',
  },
  {
    label: '社交智慧评分',
    value: statsData.value ? String(statsData.value.wisdomScore) : '--',
    icon: Star,
    color: 'text-amber-400',
    trend: statsData.value ? `+${statsData.value.wisdomScore}` : '--',
  },
]);

// 趋势图：将后端返回的数据转为SVG路径
const trendPath = computed(() => {
  if (!trendsData.value || trendsData.value.length === 0) {
    return 'M0 250 Q 100 230 200 180 T 400 120 T 600 80 T 800 50';
  }
  const data = trendsData.value;
  const maxCount = Math.max(...data.map(d => Number(d.count)), 1);
  const points = data.map((d, i) => {
    const x = (i / Math.max(data.length - 1, 1)) * 800;
    const y = 280 - (Number(d.count) / maxCount) * 250;
    return `${x},${y}`;
  });
  if (points.length === 1) return `M0 280 L800 ${points[0].split(',')[1]}`;
  return `M${points.join(' L')}`;
});
const insights = [
  { label: '煤气灯识别', percentage: 40, color: 'bg-risk-high' },
  { label: '情感勒索', percentage: 25, color: 'bg-risk-mid' },
  { label: '共情响应', percentage: 20, color: 'bg-safe' },
  { label: '边界设立', percentage: 15, color: 'bg-blue-500' },
];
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
      <!-- Major Trend Chart -->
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

          <!-- Simulated Chart using SVG -->
          <div class="flex-1 min-h-[300px] relative mt-4">
            <svg
              viewBox="0 0 800 300"
              class="w-full h-full drop-shadow-[0_0_20px_rgba(59,130,246,0.2)]"
            >
              <!-- Grid -->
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

              <!-- Blue Line (Insights) -->
              <path
                :d="trendPath"
                fill="none"
                stroke="url(#blue-grad)"
                stroke-width="4"
                stroke-linecap="round"
                class="animate-[dash_3s_ease-out_forwards]"
              />

              <!-- Purple Line (Defense) -->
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

            <!-- X Axis Labels -->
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

      <!-- Insight Distribution -->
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
                你的防线正在建立，越来越能识别间接的操纵手段。
              </p>
            </div>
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
