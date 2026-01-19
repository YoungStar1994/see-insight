<script setup>
import { LayoutDashboard, Users, MessageSquare, TrendingUp } from 'lucide-vue-next';

const stats = [
  { label: '分析次数', value: '42', icon: MessageSquare, color: 'text-blue-400' },
  { label: '模拟角色', value: '8', icon: Users, color: 'text-purple-400' },
  { label: '成长指数', value: '85%', icon: TrendingUp, color: 'text-emerald-400' },
];
</script>

<template>
  <div class="max-w-6xl mx-auto w-full flex flex-col gap-8 animate-in fade-in slide-in-from-bottom-4 duration-700">
    <header>
      <h2 class="text-3xl font-bold text-white flex items-center gap-3">
        数据看板 <LayoutDashboard class="text-emerald-400" />
      </h2>
      <p class="text-slate-400">追踪你的社交智慧成长曲线</p>
    </header>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div v-for="stat in stats" :key="stat.label" class="glass-card p-8 flex flex-col gap-4 group hover:border-white/20 transition-all">
        <div class="flex items-center justify-between">
          <span class="text-slate-500 font-medium">{{ stat.label }}</span>
          <component :is="stat.icon" :class="stat.color" />
        </div>
        <div class="text-4xl font-bold text-white tracking-tight group-hover:scale-110 transition-transform origin-left">
          {{ stat.value }}
        </div>
      </div>
    </div>

    <!-- Growth Graph Placeholder -->
    <div class="glass-card p-8 min-h-[400px] flex items-center justify-center border-dashed border-white/10">
      <div class="text-center space-y-4">
        <div class="w-16 h-16 bg-white/5 rounded-full flex items-center justify-center mx-auto">
          <TrendingUp class="text-slate-600" :size="32" />
        </div>
        <p class="text-slate-500">更多维度的数据统计正在开发中...</p>
      </div>
    </div>
  </div>
</template>
