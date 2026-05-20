<script setup>
import { ref, watch } from 'vue';
import { BookOpen, Plus, Sword, Target, X } from 'lucide-vue-next';

const props = defineProps({
  isOpen: Boolean,
  loading: Boolean,
});

const emit = defineEmits(['close', 'submit']);

const name = ref('');
const description = ref('');
const objective = ref('');
const possibleReactions = ref('');
const error = ref('');

const resetForm = () => {
  name.value = '';
  description.value = '';
  objective.value = '';
  possibleReactions.value = '';
  error.value = '';
};

watch(
  () => props.isOpen,
  (isOpen) => {
    if (isOpen) {
      resetForm();
    }
  }
);

const handleSubmit = () => {
  if (
    !name.value.trim() ||
    !description.value.trim() ||
    !objective.value.trim() ||
    !possibleReactions.value.trim()
  ) {
    error.value = '请完整填写剧本信息后再保存。';
    return;
  }

  error.value = '';
  emit('submit', {
    name: name.value.trim(),
    description: description.value.trim(),
    objective: objective.value.trim(),
    possibleReactions: possibleReactions.value.trim(),
  });
};
</script>

<template>
  <div
    v-if="isOpen"
    class="fixed inset-0 z-50 flex items-center justify-center p-4"
  >
    <div
      class="absolute inset-0 bg-slate-950/80 backdrop-blur-md"
      @click="emit('close')"
    ></div>

    <div
      class="relative w-full max-w-3xl overflow-hidden rounded-[30px] border border-white/10 bg-slate-950/95 shadow-[0_30px_120px_rgba(0,0,0,0.55)] animate-scale-in"
    >
      <div
        class="absolute inset-0 bg-[radial-gradient(circle_at_top_left,rgba(79,70,229,0.22),transparent_34%),radial-gradient(circle_at_bottom_right,rgba(14,165,233,0.18),transparent_40%)]"
      ></div>

      <div class="relative z-10 p-6 md:p-8">
        <div class="flex items-start justify-between gap-4 mb-8">
          <div>
            <p
              class="text-[11px] uppercase tracking-[0.32em] text-indigo-300/70 font-black mb-2"
            >
              Scenario forge
            </p>
            <h2 class="text-2xl md:text-3xl font-black text-white">
              创建自定义剧本
            </h2>
            <p class="text-sm text-slate-300/70 mt-3 max-w-2xl leading-6">
              把现实里的谈判、试探、拉扯与越界，变成你能反复练习的情境脚本。
            </p>
          </div>

          <button
            type="button"
            class="w-10 h-10 rounded-2xl border border-white/10 bg-white/5 text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
            @click="emit('close')"
          >
            <X class="mx-auto" :size="18" />
          </button>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-5">
          <label class="space-y-2 block">
            <span class="text-sm font-bold text-slate-200">剧本名称</span>
            <input
              v-model="name"
              type="text"
              maxlength="40"
              class="w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-white placeholder:text-slate-500 outline-none transition-all focus:border-indigo-400/50 focus:ring-2 focus:ring-indigo-500/20"
              placeholder="例如：预算谈判翻盘局"
            />
          </label>

          <label class="space-y-2 block">
            <span class="text-sm font-bold text-slate-200">目标设定</span>
            <input
              v-model="objective"
              type="text"
              maxlength="80"
              class="w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-white placeholder:text-slate-500 outline-none transition-all focus:border-indigo-400/50 focus:ring-2 focus:ring-indigo-500/20"
              placeholder="例如：守住底线，同时拿到明确承诺"
            />
          </label>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
          <label class="space-y-2 block">
            <span class="text-sm font-bold text-slate-200">场景描述</span>
            <textarea
              v-model="description"
              rows="6"
              maxlength="400"
              class="w-full rounded-[24px] border border-white/10 bg-white/5 px-4 py-3 text-white placeholder:text-slate-500 outline-none transition-all resize-none leading-7 focus:border-indigo-400/50 focus:ring-2 focus:ring-indigo-500/20"
              placeholder="写清楚场景背景、关系位置、压力来源，例如：对方在多人会议中突然追问你的方案，想借机压低你的主导权。"
            />
          </label>

          <label class="space-y-2 block">
            <span class="text-sm font-bold text-slate-200">对方可能反应</span>
            <textarea
              v-model="possibleReactions"
              rows="6"
              maxlength="400"
              class="w-full rounded-[24px] border border-white/10 bg-white/5 px-4 py-3 text-white placeholder:text-slate-500 outline-none transition-all resize-none leading-7 focus:border-indigo-400/50 focus:ring-2 focus:ring-indigo-500/20"
              placeholder="例如：先否定你的方案，再要求你立刻给出更低成本版本，同时不断打断你解释。"
            />
          </label>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-3 mb-6">
          <div class="rounded-2xl border border-white/10 bg-white/5 p-4">
            <div class="flex items-center gap-2 text-indigo-300 mb-2">
              <BookOpen :size="16" />
              <span class="text-xs font-black uppercase tracking-[0.2em]"
                >场景背景</span
              >
            </div>
            <p class="text-sm text-slate-300 leading-6">
              让系统理解局面结构，别只写一个抽象主题。
            </p>
          </div>
          <div class="rounded-2xl border border-white/10 bg-white/5 p-4">
            <div class="flex items-center gap-2 text-cyan-300 mb-2">
              <Target :size="16" />
              <span class="text-xs font-black uppercase tracking-[0.2em]"
                >目标约束</span
              >
            </div>
            <p class="text-sm text-slate-300 leading-6">
              明确你想守住什么、争取什么、绝不能失去什么。
            </p>
          </div>
          <div class="rounded-2xl border border-white/10 bg-white/5 p-4">
            <div class="flex items-center gap-2 text-amber-300 mb-2">
              <Sword :size="16" />
              <span class="text-xs font-black uppercase tracking-[0.2em]"
                >对抗线索</span
              >
            </div>
            <p class="text-sm text-slate-300 leading-6">
              写出对方常用招数，系统会据此生成第一轮施压。
            </p>
          </div>
        </div>

        <div
          v-if="error"
          class="mb-5 rounded-2xl border border-red-500/20 bg-red-500/10 px-4 py-3 text-sm text-red-200"
        >
          {{ error }}
        </div>

        <div class="flex flex-col-reverse sm:flex-row sm:justify-end gap-3">
          <button
            type="button"
            class="px-5 py-3 rounded-2xl border border-white/10 text-slate-300 hover:text-white hover:bg-white/5 transition-colors"
            @click="emit('close')"
          >
            取消
          </button>
          <button
            type="button"
            class="px-5 py-3 rounded-2xl bg-gradient-to-r from-indigo-600 to-cyan-600 text-white font-bold shadow-lg shadow-indigo-900/40 disabled:opacity-60 disabled:cursor-not-allowed inline-flex items-center justify-center gap-2"
            :disabled="loading"
            @click="handleSubmit"
          >
            <Plus :size="16" />
            {{ loading ? '正在保存...' : '保存剧本' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-scale-in {
  animation: scaleIn 0.22s ease-out forwards;
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: translateY(8px) scale(0.97);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
</style>
