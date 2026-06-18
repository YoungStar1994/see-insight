<script setup>
import { ref, watch, nextTick, onMounted } from 'vue';
import { Sparkles, MessageSquareQuote, AlertTriangle } from 'lucide-vue-next';
import { analyzeApi, aiApi, historyApi } from '@/services/api';
import { useDecoderStore } from '@/stores/decoder';
import { useUserStore } from '@/stores/user';
import { RELATIONSHIP_OPTIONS, PRESETS } from '@/constants/decoder';
import InputPanel from './components/InputPanel.vue';
import ResultPanel from './components/ResultPanel.vue';
import HistoryPanel from './components/HistoryPanel.vue';
const decoderStore = useDecoderStore();
const userStore = useUserStore();

const inputContent = ref('');
const activeInputMode = ref('text');
const isRecording = ref(false);
const selectedRelationship = ref(RELATIONSHIP_OPTIONS[0]);

const relationshipOptions = RELATIONSHIP_OPTIONS;

const isRestoringHistory = ref(false);
const pendingImages = ref([]); // 暂存待分析的图片文件
const pendingAudio = ref(null); // 暂存待分析的语音文件
const extractedContentNotice = ref(null);

const handleImageSelected = (files) => {
  pendingImages.value = [...pendingImages.value, ...files];
};

const handleImageRemoved = (index) => {
  pendingImages.value.splice(index, 1);
};

const handleAudioSelected = (file) => {
  pendingAudio.value = file;
};

const handleAudioRemoved = () => {
  pendingAudio.value = null;
};

watch(inputContent, () => {
  if (!isRestoringHistory.value) {
    decoderStore.clearResult();
    extractedContentNotice.value = null;
  }
});

const handleAnalyze = async (manualContent = null) => {
  const contentToAnalyze = manualContent || inputContent.value;
  const hasImages = pendingImages.value.length > 0;
  const hasAudio = pendingAudio.value !== null;

  if (!contentToAnalyze.trim() && !hasImages && !hasAudio) return;
  if (decoderStore.isAnalyzing) return;

  decoderStore.setAnalyzing(true);
  decoderStore.setError(null);

  try {
    let data;
    if (hasAudio) {
      // 如果有语音，调用语音分析接口
      data = await aiApi.analyzeAudio(
        pendingAudio.value,
        selectedRelationship.value
      );
    } else if (hasImages) {
      // 如果有图片，调用多模态接口分析（目前处理第一张图片）
      data = await aiApi.analyzeImage(
        pendingImages.value[0],
        selectedRelationship.value
      );
    } else {
      // 纯文字分析
      data = await analyzeApi.analyze(
        contentToAnalyze,
        selectedRelationship.value
      );
    }

    if (!data || !data.result) {
      throw new Error('分析结果格式不正确或为空');
    }
    const result = data.result;

    // 根据输入类型生成预览文本
    let previewText;
    if (hasAudio) {
      previewText = '[语音消息]';
    } else if (hasImages) {
      previewText = '[图片消息]';
    } else {
      previewText =
        contentToAnalyze.substring(0, 30) +
        (contentToAnalyze.length > 30 ? '...' : '');
    }

    // 如果有提取的内容（图片/语音识别），填充到输入框
    if (result.extractedContent && (hasImages || hasAudio)) {
      inputContent.value = result.extractedContent;
      extractedContentNotice.value = '识别文本已回填，请校对后可再次分析。';
    }

    decoderStore.addToHistory({
      originalContent:
        result.extractedContent ||
        contentToAnalyze ||
        (hasImages ? '[图片分析]' : hasAudio ? '[语音分析]' : ''),
      preview: previewText,
      timestamp: new Date().toLocaleString(),
      ...result,
    });

    // 清理已选文件
    pendingImages.value = [];
    pendingAudio.value = null;
    // 异步保存历史到后端（不影响主流程）
    if (userStore.isAuthenticated) {
      const originalText = result.extractedContent || contentToAnalyze || '';
      historyApi
        .saveAnalysisHistory({
          conversationText: originalText,
          relationship: selectedRelationship.value,
          subtext: JSON.stringify(result.subtext || []),
          emotions: JSON.stringify(result.emotions || []),
          powerBalance: result.powerBalance
            ? JSON.stringify(result.powerBalance)
            : null,
          flags: JSON.stringify(result.flags || []),
          strategies: JSON.stringify(result.strategies || {}),
          analysisSummary: result.analysisSummary || null,
        })
        .catch((err) => {
          console.warn(
            '[Decoder] 历史记录保存失败（不影响使用）:',
            err.message
          );
        });
    }
  } catch (err) {
    decoderStore.setError(err.message || '分析失败，请检查网络或配置');
  } finally {
    decoderStore.setAnalyzing(false);
  }
};

// 音频录音状态（由InputPanel内部管理，这里保留用于兼容）
const handleRecordingStateChange = (state) => {
  isRecording.value = state.isRecording;
};

const clearHistory = () => {
  decoderStore.clearHistory();
};

const applyPreset = (presetText) => {
  inputContent.value = presetText;
};

const loadFromHistory = (item) => {
  isRestoringHistory.value = true;
  inputContent.value = item.content || item.originalContent;
  decoderStore.addToHistory(
    item.result
      ? {
          originalContent: item.content || item.originalContent,
          preview: item.preview,
          timestamp: item.timestamp,
          ...item.result,
        }
      : {
          originalContent: item.content || item.originalContent,
          preview: item.preview,
          timestamp: item.timestamp,
        }
  );

  nextTick(() => {
    isRestoringHistory.value = false;
  });
};

const presets = PRESETS;

onMounted(async () => {
  if (userStore.isAuthenticated) {
    try {
      const res = await historyApi.getHistoryList(1, 50);
      if (res && res.list && res.list.length > 0) {
        const mappedList = res.list.map((item) => {
          let parsedResult = {};
          try {
            parsedResult = {
              subtext: JSON.parse(item.subtext || '[]'),
              emotions: JSON.parse(item.emotions || '[]'),
              powerBalance: item.powerBalance
                ? JSON.parse(item.powerBalance)
                : null,
              flags: JSON.parse(item.flags || '[]'),
              strategies: JSON.parse(item.strategies || '{}'),
              analysisSummary: item.analysisSummary,
            };
          } catch (e) {
            console.warn('Failed to parse history item:', e);
          }
          return {
            id: item.id,
            originalContent: item.conversationText,
            preview:
              item.conversationText.substring(0, 50) +
              (item.conversationText.length > 50 ? '...' : ''),
            timestamp: item.createdAt,
            result: parsedResult,
          };
        });
        decoderStore.setHistory(mappedList);
      }
    } catch (e) {
      console.warn('Failed to load history list:', e);
    }
  }
});
</script>

<template>
  <div
    class="max-w-7xl mx-auto w-full flex flex-col gap-8 pb-20 animate-in fade-in slide-in-from-bottom-8 duration-1000"
  >
    <header class="flex flex-col gap-3">
      <h2
        class="text-2xl sm:text-4xl font-black flex items-center gap-2 sm:gap-4 text-[var(--text-primary)]"
      >
        关系透镜
        <Sparkles class="text-purple-400 w-6 h-6 sm:w-8 sm:h-8 animate-pulse" />
      </h2>
      <p class="text-slate-400 text-sm sm:text-lg">
        深度解读沟通信号，助力关系健康发展
      </p>
    </header>

    <div class="grid grid-cols-1 xl:grid-cols-12 gap-8 items-start">
      <div class="xl:col-span-7 flex flex-col gap-6">
        <div
          class="flex flex-wrap gap-2 mb-4 animate-in fade-in slide-in-from-bottom-2"
        >
          <button
            v-for="rel in relationshipOptions"
            :key="rel"
            @click="selectedRelationship = rel"
            class="px-3 py-1.5 rounded-full text-sm font-medium transition-all duration-200 border"
            :class="
              selectedRelationship === rel
                ? 'bg-purple-600 text-white border-purple-500 shadow-md shadow-purple-500/20'
                : 'bg-white dark:bg-slate-800 text-slate-500 dark:text-slate-400 border-slate-200 dark:border-slate-700 hover:border-purple-300 dark:hover:border-purple-700'
            "
          >
            {{ rel }}
          </button>
        </div>

        <div class="flex flex-col gap-3">
          <div
            class="flex items-center gap-2 text-xs sm:text-sm text-slate-500 dark:text-slate-400"
          >
            <MessageSquareQuote :size="14" class="text-purple-400" />
            <span>快捷模板</span>
          </div>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="preset in presets"
              :key="preset.label"
              @click="applyPreset(preset.text)"
              class="px-3 py-1.5 rounded-full text-sm font-medium transition-all duration-200 border"
              :class="
                inputContent === preset.text
                  ? 'bg-purple-600 text-white border-purple-500 shadow-md shadow-purple-500/20'
                  : 'bg-white dark:bg-slate-800 text-slate-500 dark:text-slate-400 border-slate-200 dark:border-slate-700 hover:border-purple-300 dark:hover:border-purple-700'
              "
            >
              {{ preset.label }}
            </button>
          </div>
        </div>

        <InputPanel
          v-model:inputContent="inputContent"
          v-model:activeInputMode="activeInputMode"
          :isAnalyzing="decoderStore.isAnalyzing"
          @analyze="handleAnalyze"
          @imageSelected="handleImageSelected"
          @imageRemoved="handleImageRemoved"
          @audioSelected="handleAudioSelected"
          @audioRemoved="handleAudioRemoved"
          @recordingStateChange="handleRecordingStateChange"
        />

        <div
          v-if="extractedContentNotice"
          class="rounded-xl border border-blue-500/20 bg-blue-500/10 px-4 py-3 text-sm text-blue-300"
        >
          {{ extractedContentNotice }}
        </div>

        <div
          v-if="decoderStore.error"
          class="p-4 sm:p-5 rounded-2xl bg-red-50 dark:bg-red-500/10 border border-red-200 dark:border-red-500/20 text-red-600 dark:text-red-400 flex items-center gap-3 sm:gap-4 animate-in fade-in slide-in-from-top-2 shadow-sm font-medium"
        >
          <AlertTriangle :size="20" class="shrink-0" />
          <span class="text-sm sm:text-base">{{ decoderStore.error }}</span>
        </div>

        <ResultPanel :result="decoderStore.currentResult" />
      </div>

      <div class="xl:col-span-5">
        <HistoryPanel
          :history="decoderStore.history"
          @clear="clearHistory"
          @select="loadFromHistory"
        />
      </div>
    </div>
  </div>
</template>
