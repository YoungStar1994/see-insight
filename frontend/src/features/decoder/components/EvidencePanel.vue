<script setup>
import { SearchCheck } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

defineProps({
  evidenceQuotes: { type: Array, default: () => [] },
  confidence: { type: Object, default: () => ({}) },
  followUpQuestions: { type: Array, default: () => [] },
});
</script>

<template>
  <BaseCard class="space-y-5">
    <h3
      class="flex items-center gap-2 text-sm font-black uppercase tracking-[0.2em] text-slate-500"
    >
      <SearchCheck :size="16" class="text-blue-500" />
      判断依据
    </h3>

    <div v-if="evidenceQuotes.length" class="grid gap-3">
      <div
        v-for="(item, index) in evidenceQuotes"
        :key="index"
        class="rounded-xl border border-white/10 bg-white/5 p-4"
      >
        <blockquote class="text-sm font-medium leading-6 text-[var(--text-primary)]">
          "{{ item.quote }}"
        </blockquote>
        <div class="mt-3 flex flex-wrap gap-2 text-xs">
          <span class="rounded-full bg-blue-500/10 px-2 py-1 text-blue-400">
            {{ item.speaker || '未知' }}
          </span>
          <span
            class="rounded-full bg-purple-500/10 px-2 py-1 text-purple-400"
          >
            {{ item.signal || '信号待确认' }}
          </span>
        </div>
        <p class="mt-3 text-xs leading-5 text-slate-500 dark:text-slate-400">
          {{ item.interpretation }}
        </p>
      </div>
    </div>
    <p v-else class="text-sm text-slate-500">
      模型没有返回可引用证据，建议补充更多上下文后重试。
    </p>

    <div
      class="rounded-xl border border-white/10 bg-white/5 p-4 text-sm text-slate-600 dark:text-slate-300"
    >
      置信度：{{ confidence.label || '低' }}
      <span v-if="confidence.score !== undefined"
        >({{ Math.round(Number(confidence.score) * 100) }}%)</span
      >
      <ul
        v-if="confidence.limits?.length"
        class="mt-2 list-disc space-y-1 pl-5 text-xs text-slate-500"
      >
        <li v-for="limit in confidence.limits" :key="limit">{{ limit }}</li>
      </ul>
    </div>

    <div v-if="followUpQuestions.length" class="text-xs text-slate-500">
      <div class="mb-2 font-bold text-slate-400">可补充的信息</div>
      <ul class="list-disc space-y-1 pl-5">
        <li v-for="question in followUpQuestions" :key="question">
          {{ question }}
        </li>
      </ul>
    </div>
  </BaseCard>
</template>
