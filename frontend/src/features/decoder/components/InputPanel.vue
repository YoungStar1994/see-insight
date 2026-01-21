<script setup>
import { ref, computed } from 'vue';
import { Type, Mic, Image as ImageIcon, Send, Loader2, Sparkles } from 'lucide-vue-next';

const props = defineProps({
  inputContent: String,
  isAnalyzing: Boolean,
  activeInputMode: String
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
  <div class="glass-card p-6 space-y-4">
    <div class="flex p-1 bg-slate-900/50 rounded-xl border border-white/5 w-fit">
      <button
        v-for="mode in inputModes"
        :key="mode.id"
        @click="$emit('update:activeInputMode', mode.id)"
        :class="[
          'flex items-center gap-2 px-4 py-2 rounded-lg transition-all duration-300',
          activeInputMode === mode.id
            ? 'bg-purple-500/20 text-purple-400'
            : 'text-slate-400 hover:text-slate-200 hover:bg-white/5'
        ]"
      >
        <component :is="mode.icon" :size="16" />
        <span class="text-sm font-medium">{{ mode.label }}</span>
      </button>
    </div>

    <textarea
      v-model="localInput"
      placeholder="输入社交素材，AI 将深度解码潜台词..."
      class="w-full h-40 bg-slate-900/50 border border-white/5 rounded-2xl p-6 text-slate-200 placeholder:text-slate-600 focus:ring-2 ring-purple-500/30 transition-all resize-none"
    ></textarea>

    <div class="flex items-center justify-between">
      <div class="text-xs text-slate-500">
        <Sparkles :size="12" class="inline mr-1" />
        支持多轮对话分析
      </div>
      <div class="flex gap-3">
        <button
          v-if="activeInputMode === 'audio'"
          @click="$emit('startAudio')"
          :disabled="isAnalyzing"
          class="px-6 py-3 rounded-xl text-slate-400 hover:text-white hover:bg-white/5 transition-all active:scale-95 disabled:opacity-50"
        >
          <Mic :size="20" :class="{ 'animate-pulse': isAnalyzing }" />
        </button>
        <button
          v-if="activeInputMode === 'image'"
          @click="$emit('startImage')"
          :disabled="isAnalyzing"
          class="px-6 py-3 rounded-xl text-slate-400 hover:text-white hover:bg-white/5 transition-all active:scale-95 disabled:opacity-50"
        >
          <ImageIcon :size="20" :class="{ 'animate-pulse': isAnalyzing }" />
        </button>
        <button
          @click="$emit('analyze')"
          :disabled="!canSubmit || isAnalyzing"
          class="flex items-center gap-2 px-8 py-3 bg-gradient-to-r from-purple-600 to-indigo-600 rounded-xl text-white font-black shadow-lg shadow-purple-900/30 hover:shadow-purple-900/50 transition-all active:scale-95 disabled:opacity-50 disabled:grayscale"
        >
          <Loader2 v-if="isAnalyzing" :size="20" class="animate-spin" />
          <Send v-else :size="20" />
          {{ isAnalyzing ? '分析中...' : '开始分析' }}
        </button>
      </div>
    </div>
  </div>
</template>
