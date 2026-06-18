<script setup>
import { Copy, MessageCircle } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

defineProps({
  replies: { type: Array, default: () => [] },
});

const copyReply = async (text) => {
  await navigator.clipboard.writeText(text);
};
</script>

<template>
  <BaseCard v-if="replies.length" class="space-y-4">
    <h3
      class="flex items-center gap-2 text-sm font-black uppercase tracking-[0.2em] text-slate-500"
    >
      <MessageCircle :size="16" class="text-emerald-500" />
      下一句话
    </h3>
    <div class="grid gap-3 md:grid-cols-2">
      <div
        v-for="(reply, index) in replies"
        :key="`${reply.style}-${index}`"
        class="rounded-xl border border-white/10 bg-white/5 p-4"
      >
        <div class="mb-3 flex items-center justify-between gap-3">
          <div class="text-sm font-black text-[var(--text-primary)]">
            {{ reply.label }}
          </div>
          <button
            :data-testid="`copy-reply-${index}`"
            class="rounded-lg border border-white/10 p-2 text-slate-400 hover:text-purple-400"
            @click="copyReply(reply.text)"
          >
            <Copy :size="14" />
          </button>
        </div>
        <p class="text-sm leading-6 text-slate-700 dark:text-slate-200">
          "{{ reply.text }}"
        </p>
        <div
          class="mt-3 grid gap-2 text-xs leading-5 text-slate-500 dark:text-slate-400"
        >
          <p>
            <span class="font-bold text-slate-400">适用：</span
            >{{ reply.whenToUse }}
          </p>
          <p>
            <span class="font-bold text-slate-400">风险：</span>{{ reply.risk }}
          </p>
        </div>
      </div>
    </div>
  </BaseCard>
</template>
