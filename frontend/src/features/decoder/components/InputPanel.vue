<script setup>
import { ref, computed, onUnmounted } from 'vue';
import {
  Type,
  Mic,
  Image as ImageIcon,
  Send,
  Loader2,
  Sparkles,
  X,
  Square,
  Upload,
} from 'lucide-vue-next';
import { cn } from '@/utils/cn';
import BaseCard from '@/components/ui/BaseCard.vue';
import audioRecorder from '@/services/audioRecorder';

const inputContent = defineModel('inputContent', { default: '' });
const activeInputMode = defineModel('activeInputMode', { default: 'text' });
const selectedFiles = ref([]); // 存储选中的图片文件
const selectedAudio = ref(null); // 存储选中的语音文件
const fileInputRef = ref(null);
const audioInputRef = ref(null);

// 录音相关状态
const isRecording = ref(false);
const recordingDuration = ref(0);
const recordingVolume = ref(0);
const recordingError = ref(null);
let recordingTimer = null;

defineProps({
  isAnalyzing: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits([
  'analyze',
  'startImage',
  'imageSelected',
  'imageRemoved',
  'audioSelected',
  'audioRemoved',
  'recordingStateChange',
]);

const inputModes = [
  { id: 'text', icon: Type, label: '文字' },
  { id: 'audio', icon: Mic, label: '语音' },
  { id: 'image', icon: ImageIcon, label: '图片' },
];

const canSubmit = computed(
  () =>
    (inputContent.value && inputContent.value.trim()) ||
    selectedFiles.value.length > 0 ||
    selectedAudio.value !== null
);

const triggerFileInput = () => {
  fileInputRef.value?.click();
};

const triggerAudioInput = () => {
  audioInputRef.value?.click();
};

const handleFileChange = (event) => {
  const files = Array.from(event.target.files);
  if (files.length === 0) return;

  files.forEach((file) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      selectedFiles.value.push({
        file,
        url: e.target.result, // 这里是 base64 数据
      });
    };
    reader.readAsDataURL(file);
  });

  emit('imageSelected', files);
};

const handleAudioChange = (event) => {
  const files = Array.from(event.target.files);
  if (files.length === 0) return;

  const file = files[0];
  selectedAudio.value = {
    file,
    name: file.name,
    size: (file.size / 1024 / 1024).toFixed(2), // MB
  };

  emit('audioSelected', file);
};

const removeFile = (index) => {
  selectedFiles.value.splice(index, 1);
  emit('imageRemoved', index);
};

const removeAudio = () => {
  selectedAudio.value = null;
  if (audioInputRef.value) {
    audioInputRef.value.value = '';
  }
  emit('audioRemoved');
};

// 开始麦克风录音
const startRecording = async () => {
  recordingError.value = null;

  try {
    await audioRecorder.start({
      onVolumeChange: (volume) => {
        recordingVolume.value = volume;
      },
    });

    isRecording.value = true;
    recordingDuration.value = 0;
    emit('recordingStateChange', { isRecording: true });

    // 开始计时
    recordingTimer = setInterval(() => {
      recordingDuration.value++;
    }, 1000);
  } catch (error) {
    recordingError.value = error.message;
    console.error('录音启动失败:', error);
  }
};

// 停止录音
const stopRecording = async () => {
  if (!isRecording.value) return;

  // 停止计时器
  if (recordingTimer) {
    clearInterval(recordingTimer);
    recordingTimer = null;
  }

  try {
    const result = await audioRecorder.stop();

    selectedAudio.value = {
      file: result.file,
      name: result.file.name,
      size: (result.blob.size / 1024 / 1024).toFixed(2),
      duration: result.duration,
      url: result.url,
    };

    emit('audioSelected', result.file);
  } catch (error) {
    recordingError.value = error.message;
    console.error('录音停止失败:', error);
  } finally {
    isRecording.value = false;
    recordingDuration.value = 0;
    recordingVolume.value = 0;
    emit('recordingStateChange', { isRecording: false });
  }
};

// 取消录音
const cancelRecording = () => {
  if (recordingTimer) {
    clearInterval(recordingTimer);
    recordingTimer = null;
  }

  audioRecorder.cancel();
  isRecording.value = false;
  recordingDuration.value = 0;
  recordingVolume.value = 0;
  recordingError.value = null;
  emit('recordingStateChange', { isRecording: false });
};

// 格式化录音时长
const formatDuration = (seconds) => {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${mins}:${secs.toString().padStart(2, '0')}`;
};

onUnmounted(() => {
  // 清理资源
  if (recordingTimer) {
    clearInterval(recordingTimer);
  }
  audioRecorder.cleanup();

  // Base64 预览图不需要手动调用 revokeObjectURL 清理
});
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
        <span v-if="canSubmit">
          将分析：
          <span v-if="inputContent?.trim()">文字</span>
          <span v-if="selectedFiles.length"> + 图片 {{ selectedFiles.length }} 张</span>
          <span v-if="selectedAudio"> + 语音</span>
        </span>
        <span v-else>支持多轮对话、图片与语音分析</span>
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

        <!-- 语音文件输入 -->
        <input
          type="file"
          ref="audioInputRef"
          class="hidden"
          accept="audio/*"
          @change="handleAudioChange"
        />

        <!-- 录音中状态显示 -->
        <div
          v-if="activeInputMode === 'audio' && isRecording"
          class="flex-1 sm:flex-none flex items-center gap-3 px-4 sm:px-6 py-2 sm:py-3 rounded-xl bg-red-500/10 border border-red-500/30 min-w-[200px]"
        >
          <!-- 音量波形动画 -->
          <div class="flex items-center gap-1 h-8">
            <div
              v-for="i in 5"
              :key="i"
              class="w-1 bg-red-500 rounded-full transition-all duration-100"
              :style="{
                height: `${Math.max(20, Math.min(100, recordingVolume * (0.5 + i * 0.2)))}%`,
                opacity: 0.4 + i * 0.15,
              }"
            />
          </div>

          <!-- 录音时长 -->
          <span class="text-red-400 font-mono text-sm">
            {{ formatDuration(recordingDuration) }}
          </span>

          <!-- 停止按钮 -->
          <button
            @click="stopRecording"
            class="ml-2 w-8 h-8 rounded-full bg-red-500 hover:bg-red-600 flex items-center justify-center transition-colors"
          >
            <Square :size="14" class="text-white" />
          </button>

          <button
            @click="cancelRecording"
            class="px-3 py-1.5 rounded-lg border border-slate-300/20 bg-white/5 text-slate-200 hover:bg-white/10 transition-colors text-xs font-medium"
          >
            取消
          </button>
        </div>

        <!-- 录音错误提示 -->
        <div
          v-else-if="activeInputMode === 'audio' && recordingError"
          class="flex-1 sm:flex-none px-4 py-2 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-xs"
        >
          {{ recordingError }}
        </div>

        <!-- 录音控制按钮 -->
        <template v-else-if="activeInputMode === 'audio'">
          <button
            @click="startRecording"
            :disabled="isAnalyzing"
            data-testid="action-btn-record"
            class="flex-1 sm:flex-none px-4 sm:px-6 py-2 sm:py-3 rounded-xl bg-purple-600 hover:bg-purple-700 text-white transition-all active:scale-95 disabled:opacity-50 flex flex-col items-center gap-1 min-w-[80px]"
          >
            <Mic :size="20" />
            <span class="text-[10px]">开始录音</span>
          </button>

          <button
            @click="triggerAudioInput"
            :disabled="isAnalyzing"
            data-testid="action-btn-audio"
            class="flex-1 sm:flex-none px-4 sm:px-6 py-2 sm:py-3 rounded-xl border border-dashed border-slate-700 text-slate-400 hover:text-white hover:bg-white/5 transition-all active:scale-95 disabled:opacity-50 flex flex-col items-center gap-1 min-w-[80px]"
          >
            <Upload :size="20" />
            <span class="text-[10px]">选择文件</span>
          </button>
        </template>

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
    <div
      v-if="selectedFiles.length > 0"
      class="flex flex-wrap gap-3 mt-4 animate-in fade-in zoom-in-95"
    >
      <div
        v-for="(item, index) in selectedFiles"
        :key="index"
        class="relative group"
      >
        <div
          class="w-20 h-20 rounded-xl overflow-hidden border border-white/10 shadow-lg"
        >
          <img :src="item.url" class="w-full h-full object-cover" />
        </div>
        <button
          :data-testid="`remove-image-${index}`"
          @click="removeFile(index)"
          class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 opacity-100 sm:opacity-0 sm:group-hover:opacity-100 transition-opacity shadow-md"
        >
          <X :size="12" />
        </button>
      </div>
    </div>

    <!-- 语音文件预览区域 -->
    <div
      v-if="selectedAudio"
      class="flex items-center gap-3 mt-4 p-3 bg-white/5 rounded-xl border border-white/10 animate-in fade-in zoom-in-95"
    >
      <div
        class="w-10 h-10 rounded-full bg-purple-500/20 flex items-center justify-center"
      >
        <Mic :size="18" class="text-purple-400" />
      </div>
      <div class="flex-1 min-w-0">
        <p class="text-sm text-[var(--text-primary)] truncate">
          {{ selectedAudio.name }}
        </p>
        <p class="text-xs text-slate-500">
          {{ selectedAudio.size }} MB
          <span v-if="selectedAudio.duration"
            >· {{ formatDuration(selectedAudio.duration) }}</span
          >
        </p>
      </div>
      <button
        data-testid="remove-audio"
        @click="removeAudio"
        class="bg-red-500/20 hover:bg-red-500 text-red-400 hover:text-white rounded-full p-1.5 transition-all"
      >
        <X :size="14" />
      </button>
    </div>
  </BaseCard>
</template>
