<script setup>
import { AlertTriangle, CheckCircle2 } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

defineProps({
  riskLevel: { type: Object, default: () => ({}) },
  priorityInsight: { type: Object, default: () => ({}) },
  actionPlan: { type: Array, default: () => [] },
});
</script>

<template>
  <BaseCard class="space-y-5 border-purple-500/20 bg-purple-500/5">
    <div
      class="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between"
    >
      <div>
        <div
          class="mb-2 flex items-center gap-2 text-sm font-black text-purple-500"
        >
          <AlertTriangle :size="16" />
          {{ riskLevel.label || '风险待确认' }}
        </div>
        <h3 class="text-xl font-black text-[var(--text-primary)]">
          {{ priorityInsight.title || '核心判断' }}
        </h3>
        <p class="mt-2 text-sm leading-6 text-slate-600 dark:text-slate-300">
          {{ priorityInsight.summary || '当前结果缺少核心判断摘要。' }}
        </p>
      </div>
      <p
        class="max-w-sm rounded-xl border border-white/10 bg-white/5 p-3 text-xs leading-5 text-slate-500 dark:text-slate-300"
      >
        {{
          riskLevel.reason ||
          priorityInsight.whyItMatters ||
          '建议结合上下文谨慎判断。'
        }}
      </p>
    </div>

    <div v-if="actionPlan.length" class="grid gap-3 md:grid-cols-3">
      <div
        v-for="item in actionPlan"
        :key="item.step"
        class="rounded-xl border border-white/10 bg-white/5 p-4"
      >
        <div class="mb-2 flex items-center gap-2 text-xs font-black text-safe">
          <CheckCircle2 :size="14" />
          第 {{ item.step }} 步
        </div>
        <div class="text-sm font-bold text-[var(--text-primary)]">
          {{ item.title }}
        </div>
        <p class="mt-1 text-xs leading-5 text-slate-500 dark:text-slate-400">
          {{ item.description }}
        </p>
      </div>
    </div>
  </BaseCard>
</template>
