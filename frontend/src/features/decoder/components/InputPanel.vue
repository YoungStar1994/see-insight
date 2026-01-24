<script setup>
import { ref, computed } from 'vue';
import { Type, Mic, Image as ImageIcon, Send, Loader2, Sparkles } from 'lucide-vue-next';
import { cn } from '@/utils/cn';

const props = defineProps({
  inputContent: {
    type: String,
    default: ''
  },
  isAnalyzing: {
    type: Boolean,
    default: false
  },
  activeInputMode: {
    type: String,
    default: 'text'
  }
});

const emit = defineEmits(['update:inputContent', 'analyze', 'startAudio', 'startImage']);

const localInput = computed({
  get: () => props.inputContent,
  set: (val) => emit('update:inputContent', val)
});

const inputModes = [
  { id: 'text', icon: Type, label: '文字' },
  { id: 'audio', icon: Mic, label: '语音' },
  { id: 'image', icon: ImageIcon, label: '图片' }
];

const canSubmit = computed(() => localInput.value && localInput.value.trim());
</script>

<template>
  <div class="glass-card p-4 sm:p-6 space-y-5">
    <div class="flex p-1.5 bg-white/10 dark:bg-white/5 backdrop-blur-xl rounded-2xl border border-white/20 dark:border-white/5 w-fit mx-auto sm:mx-0 transition-all duration-500 shadow-sm">
      <button
        v-for="mode in inputModes"
        :key="mode.id"
        @click="$emit('update:activeInputMode', mode.id)"
        :data-testid="`mode-btn-${mode.id}`"
        :class="cn(
          'flex items-center gap-2 px-3 sm:px-4 py-2 rounded-lg transition-all duration-300',
          activeInputMode === mode.id
            ? 'bg-white dark:bg-purple-500/30 text-purple-600 dark:text-purple-300 shadow-sm dark:shadow-[0_0_15px_rgba(168,85,247,0.2)]'
            : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-200 hover:bg-white/40 dark:hover:bg-white/10'
        )"
      >
        <component :is="mode.icon" :size="16" />
        <span class="text-xs sm:text-sm font-medium">{{ mode.label }}</span>
      </button>
    </div>

    <textarea
      v-model="localInput"
      data-testid="input-textarea"
      placeholder="输入对话内容，获取改善关系的沟通指引..."
      class="w-full h-32 sm:h-40 bg-[var(--glass-input-bg)] border border-white/40 dark:border-white/10 backdrop-blur-md rounded-2xl p-4 sm:p-6 text-[var(--text-primary)] placeholder:text-slate-400 dark:placeholder:text-white/40 focus:ring-2 ring-purple-500/20 transition-all resize-none text-sm sm:text-base outline-none shadow-sm dark:shadow-none"
    ></textarea>

    <div class="flex flex-col sm:flex-row items-center justify-between gap-4 sm:gap-0">
      <div class="text-xs text-slate-500 w-full sm:w-auto text-center sm:text-left">
        <Sparkles :size="12" class="inline mr-1" />
        支持多轮对话分析
      </div>
      <div class="flex gap-2 sm:gap-3 w-full sm:w-auto">
        <button
          v-if="activeInputMode === 'audio'"
          @click="$emit('startAudio')"
          :disabled="isAnalyzing"
          data-testid="action-btn-audio"
          class="flex-1 sm:flex-none px-4 sm:px-6 py-2 sm:py-3 rounded-xl text-slate-400 hover:text-white hover:bg-white/5 transition-all active:scale-95 disabled:opacity-50 flex justify-center"
        >
          <Mic :size="20" :class="{ 'animate-pulse': isAnalyzing }" />
        </button>
        <button
          v-if="activeInputMode === 'image'"
          @click="$emit('startImage')"
          :disabled="isAnalyzing"
          data-testid="action-btn-image"
          class="flex-1 sm:flex-none px-4 sm:px-6 py-2 sm:py-3 rounded-xl text-slate-400 hover:text-white hover:bg-white/5 transition-all active:scale-95 disabled:opacity-50 flex justify-center"
        >
          <ImageIcon :size="20" :class="{ 'animate-pulse': isAnalyzing }" />
        </button>
        <button
          @click="$emit('analyze')"
          :disabled="!canSubmit || isAnalyzing"
          data-testid="analyze-btn"
          class="flex-1 sm:flex-none flex items-center justify-center gap-2 px-8 sm:px-10 py-3 sm:py-4 bg-gradient-to-br from-purple-600 via-purple-500 to-indigo-600 rounded-2xl text-white font-black shadow-xl shadow-purple-900/20 hover:shadow-purple-900/40 hover:scale-[1.02] active:scale-95 disabled:opacity-40 disabled:scale-100 transition-all duration-300 whitespace-nowrap group"
        >
          <Loader2 v-if="isAnalyzing" :size="20" class="animate-spin" />
          <Send v-else :size="20" />
          {{ isAnalyzing ? '分析中...' : '开始分析' }}
        </button>
      </div>
    </div>
  </div>
</template>
