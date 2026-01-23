<script setup>
import { Trash2, History } from 'lucide-vue-next';

const props = defineProps({
  history: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['clear', 'select']);

const formatTime = (timestamp) => {
  return new Date(timestamp).toLocaleString('zh-CN');
};
</script>

<template>
  <div class="glass-card p-6">
    <div class="flex items-center justify-between mb-4">
      <h3 class="text-sm font-black uppercase text-slate-500 tracking-widest flex items-center gap-2">
        <History :size="16" /> 分析历史
      </h3>
      <button
        v-if="history.length > 0"
        @click="$emit('clear')"
        class="flex items-center gap-1 text-xs text-slate-500 hover:text-risk-high transition-colors"
      >
        <Trash2 :size="12" /> 清空
      </button>
    </div>

    <div v-if="history.length === 0" class="text-center py-8">
      <History :size="32" class="mx-auto text-slate-700 mb-2" />
      <p class="text-sm text-slate-500">暂无分析记录</p>
    </div>

    <div v-else class="space-y-2 max-h-80 overflow-y-auto">
      <button
        v-for="item in history"
        :key="item.id"
        @click="$emit('select', item)"
        class="w-full text-left p-3 rounded-xl bg-white/40 dark:bg-slate-900/50 hover:bg-white/60 dark:hover:bg-slate-800/50 border border-slate-200 dark:border-white/5 hover:border-slate-300 dark:hover:border-white/10 transition-all group backdrop-blur-md"
      >
        <div class="flex items-start justify-between gap-2">
          <p class="text-sm text-slate-700 dark:text-slate-300 line-clamp-2 flex-1">
            {{ item.preview || item.content?.substring(0, 50) }}...
          </p>
          <span class="text-[10px] text-slate-400 dark:text-slate-600 whitespace-nowrap">
            {{ formatTime(item.timestamp) }}
          </span>
        </div>
      </button>
    </div>
  </div>
</template>
