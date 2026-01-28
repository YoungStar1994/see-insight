<script setup>
import { ref, computed } from 'vue';
import {
  Type,
  Mic,
  Image as ImageIcon,
  Send,
  Loader2,
  Sparkles,
} from 'lucide-vue-next';
import { cn } from '@/utils/cn';
import BaseCard from '@/components/ui/BaseCard.vue';

const inputContent = defineModel('inputContent', { default: '' });
const activeInputMode = defineModel('activeInputMode', { default: 'text' });
const selectedFiles = ref([]); // 存储选中的图片文件
const fileInputRef = ref(null);

defineProps({
  isAnalyzing: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(['analyze', 'startAudio', 'startImage', 'imageSelected']);

const inputModes = [
  { id: 'text', icon: Type, label: '文字' },
  { id: 'audio', icon: Mic, label: '语音' },
  { id: 'image', icon: ImageIcon, label: '图片' },
];

const canSubmit = computed(
  () => (inputContent.value && inputContent.value.trim()) || selectedFiles.value.length > 0
);

const triggerFileInput = () => {
  fileInputRef.value?.click();
};

const handleFileChange = (event) => {
  const files = Array.from(event.target.files);
  if (files.length === 0) return;

  // 添加到已选列表（为简洁起见，目前仅处理单图或首图预览）
  selectedFiles.value = [...selectedFiles.value, ...files];
  emit('imageSelected', files);
};

const removeFile = (index) => {
  selectedFiles.value.splice(index, 1);
};
</script>

<template>
  <BaseCard class="space-y-5">
    <div
      class="flex p-1.5 bg-white/10 dark:bg-white/5 backdrop-blur-xl rounded-2xl border border-white/20 dark:border-white/5 w-fit mx-auto sm:mx-0 transition-all duration-500 shadow-sm"
    >
      <button
        v-for="mode in inputModes"
        :key="mode.id"
        @click="activeInputMode = mode.id"
        :data-testid="`mode-btn-${mode.id}`"
        :class="
          cn(
            'flex items-center gap-2 px-3 sm:px-4 py-2 rounded-lg transition-all duration-300',
            activeInputMode === mode.id
              ? 'bg-white dark:bg-purple-500/30 text-purple-600 dark:text-purple-300 shadow-sm dark:shadow-[0_0_15px_rgba(168,85,247,0.2)]'
              : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-200 hover:bg-white/40 dark:hover:bg-white/10'
          )
        "
      >
        <component :is="mode.icon" :size="16" />
        <span class="text-xs sm:text-sm font-medium">{{ mode.label }}</span>
      </button>
    </div>

    <textarea
      v-model="inputContent"
      data-testid="input-textarea"
      placeholder="输入对话内容，获取改善关系的沟通指引..."
      class="w-full h-32 sm:h-40 bg-[var(--glass-input-bg)] border border-white/40 dark:border-white/10 backdrop-blur-md rounded-2xl p-4 sm:p-6 text-[var(--text-primary)] placeholder:text-slate-400 dark:placeholder:text-white/40 focus:ring-2 ring-purple-500/20 transition-all resize-none text-sm sm:text-base outline-none shadow-sm dark:shadow-none"
    ></textarea>

    <div
      class="flex flex-col sm:flex-row items-center justify-between gap-4 sm:gap-0"
    >
      <div
        class="text-xs text-slate-500 w-full sm:w-auto text-center sm:text-left"
      >
        <Sparkles :size="12" class="inline mr-1" />
        支持多轮对话与图片分析
      </div>
      <div class="flex gap-2 sm:gap-3 w-full sm:w-auto">
        <!-- 隐形文件输入 -->
        <input
          type="file"
          ref="fileInputRef"
          class="hidden"
          accept="image/*"
          @change="handleFileChange"
          multiple
        />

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
          @click="triggerFileInput"
          :disabled="isAnalyzing"
          data-testid="action-btn-image"
          class="flex-1 sm:flex-none px-4 sm:px-6 py-2 sm:py-3 rounded-xl border border-dashed border-slate-700 text-slate-400 hover:text-white hover:bg-white/5 transition-all active:scale-95 disabled:opacity-50 flex flex-col items-center gap-1 min-w-[80px]"
        >
          <ImageIcon :size="20" />
          <span class="text-[10px]">选择图片</span>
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

    <!-- 图片预览区域 -->
    <div v-if="selectedFiles.length > 0" class="flex flex-wrap gap-3 mt-4 animate-in fade-in zoom-in-95">
      <div v-for="(file, index) in selectedFiles" :key="index" class="relative group">
        <div class="w-20 h-20 rounded-xl overflow-hidden border border-white/10 shadow-lg">
          <img :src="URL.createObjectURL(file)" class="w-full h-full object-cover" />
        </div>
        <button 
          @click="removeFile(index)"
          class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity shadow-md"
        >
          <Loader2 :size="12" class="rotate-45" /> 
          <!-- 这里借用 Loader2 代替 Close 图标，实际项目中建议导入 X 图标 -->
        </button>
      </div>
    </div>
  </BaseCard>
</template>
