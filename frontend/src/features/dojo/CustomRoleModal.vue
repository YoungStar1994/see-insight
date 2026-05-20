<script setup>
import { ref, watch } from 'vue';
import { AlertTriangle, Target, Users, X } from 'lucide-vue-next';

const props = defineProps({
  isOpen: Boolean,
  loading: Boolean,
});

const emit = defineEmits(['close', 'submit']);

const name = ref('');
const description = ref('');
const behaviorStyle = ref('控制型');
const difficulty = ref('中等');
const error = ref('');

const styleOptions = ['控制型', '回避型', '讨好型', '自恋型', '被动攻击型'];
const difficultyOptions = ['简单', '中等', '困难'];

const resetForm = () => {
  name.value = '';
  description.value = '';
  behaviorStyle.value = '控制型';
  difficulty.value = '中等';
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
  if (!name.value.trim() || !description.value.trim()) {
    error.value = '请先填写角色名称和角色描述。';
    return;
  }

  error.value = '';
  emit('submit', {
    name: name.value.trim(),
    description: description.value.trim(),
    behaviorStyle: behaviorStyle.value,
    difficulty: difficulty.value,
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
      class="relative w-full max-w-2xl overflow-hidden rounded-[30px] border border-white/10 bg-slate-950/95 shadow-[0_30px_120px_rgba(0,0,0,0.55)] animate-scale-in"
    >
      <div
        class="absolute inset-0 bg-[radial-gradient(circle_at_top_left,rgba(168,85,247,0.2),transparent_30%),radial-gradient(circle_at_bottom_right,rgba(99,102,241,0.18),transparent_36%)]"
      ></div>

      <div class="relative z-10 p-6 md:p-8">
        <div class="flex items-start justify-between gap-4 mb-8">
          <div>
            <p
              class="text-[11px] uppercase tracking-[0.32em] text-purple-300/70 font-black mb-2"
            >
              Custom role lab
            </p>
            <h2 class="text-2xl md:text-3xl font-black text-white">
              创建自定义角色
            </h2>
            <p class="text-sm text-slate-300/70 mt-3 max-w-xl leading-6">
              把你最想练习的对象写成一个可复用的压力人格模型。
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
            <span class="text-sm font-bold text-slate-200">角色名称</span>
            <input
              v-model="name"
              type="text"
              maxlength="30"
              class="w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-white placeholder:text-slate-500 outline-none transition-all focus:border-purple-400/50 focus:ring-2 focus:ring-purple-500/20"
              placeholder="例如：边界压迫者"
            />
          </label>

          <div class="grid grid-cols-2 gap-4">
            <label class="space-y-2 block">
              <span class="text-sm font-bold text-slate-200">行为风格</span>
              <select
                v-model="behaviorStyle"
                class="w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-white outline-none transition-all focus:border-purple-400/50 focus:ring-2 focus:ring-purple-500/20"
              >
                <option
                  v-for="option in styleOptions"
                  :key="option"
                  :value="option"
                  class="bg-slate-900 text-white"
                >
                  {{ option }}
                </option>
              </select>
            </label>

            <label class="space-y-2 block">
              <span class="text-sm font-bold text-slate-200">难度等级</span>
              <select
                v-model="difficulty"
                class="w-full rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-white outline-none transition-all focus:border-purple-400/50 focus:ring-2 focus:ring-purple-500/20"
              >
                <option
                  v-for="option in difficultyOptions"
                  :key="option"
                  :value="option"
                  class="bg-slate-900 text-white"
                >
                  {{ option }}
                </option>
              </select>
            </label>
          </div>
        </div>

        <label class="space-y-2 block mb-5">
          <span class="text-sm font-bold text-slate-200">角色描述 / 特点</span>
          <textarea
            v-model="description"
            rows="5"
            maxlength="300"
            class="w-full rounded-[24px] border border-white/10 bg-white/5 px-4 py-3 text-white placeholder:text-slate-500 outline-none transition-all resize-none leading-7 focus:border-purple-400/50 focus:ring-2 focus:ring-purple-500/20"
            placeholder="描述对方常见说法、施压方式、让你难受的点，比如：表面客气，实则不断越界，习惯以‘为你好’控制你的决定。"
          />
        </label>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-3 mb-6">
          <div class="rounded-2xl border border-white/10 bg-white/5 p-4">
            <div class="flex items-center gap-2 text-purple-300 mb-2">
              <Users :size="16" />
              <span class="text-xs font-black uppercase tracking-[0.2em]"
                >风格基调</span
              >
            </div>
            <p class="text-sm text-slate-300 leading-6">
              {{ behaviorStyle }}，会成为对话开场和施压节奏的核心线索。
            </p>
          </div>
          <div class="rounded-2xl border border-white/10 bg-white/5 p-4">
            <div class="flex items-center gap-2 text-amber-300 mb-2">
              <AlertTriangle :size="16" />
              <span class="text-xs font-black uppercase tracking-[0.2em]"
                >训练强度</span
              >
            </div>
            <p class="text-sm text-slate-300 leading-6">
              {{ difficulty }}，用于提示你这类对象的情绪负载强度。
            </p>
          </div>
          <div class="rounded-2xl border border-white/10 bg-white/5 p-4">
            <div class="flex items-center gap-2 text-indigo-300 mb-2">
              <Target :size="16" />
              <span class="text-xs font-black uppercase tracking-[0.2em]"
                >即时生成</span
              >
            </div>
            <p class="text-sm text-slate-300 leading-6">
              系统会自动为该角色生成首句开场，创建后即可开始模拟。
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
            class="px-5 py-3 rounded-2xl bg-gradient-to-r from-purple-600 to-indigo-600 text-white font-bold shadow-lg shadow-purple-900/40 disabled:opacity-60 disabled:cursor-not-allowed"
            :disabled="loading"
            @click="handleSubmit"
          >
            {{ loading ? '正在保存...' : '保存角色' }}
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
