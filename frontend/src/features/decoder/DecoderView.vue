<script setup>
import { ref, watch, nextTick } from 'vue';
import { Sparkles, MessageSquareQuote, AlertTriangle } from 'lucide-vue-next';
import { analyzeApi, aiApi } from '@/services/api';
import { useDecoderStore } from '@/stores/decoder';
import { simulationService } from '@/services/simulationService';
import { RELATIONSHIP_OPTIONS, PRESETS } from '@/constants/decoder';
import InputPanel from './components/InputPanel.vue';
import ResultPanel from './components/ResultPanel.vue';
import HistoryPanel from './components/HistoryPanel.vue';

const decoderStore = useDecoderStore();

const inputContent = ref('');
const activeInputMode = ref('text');
const isRecording = ref(false);
const isScanning = ref(false);
const selectedRelationship = ref(RELATIONSHIP_OPTIONS[0]);

const relationshipOptions = RELATIONSHIP_OPTIONS;

const error = ref(null);
const isRestoringHistory = ref(false);
const pendingImages = ref([]); // 暂存待分析的图片文件

const handleImageSelected = (files) => {
  pendingImages.value = [...pendingImages.value, ...files];
};

watch(inputContent, (newVal) => {
  if (!isRestoringHistory.value) {
    decoderStore.clearResult();
  }
});

const handleAnalyze = async (manualContent = null) => {
  const contentToAnalyze = manualContent || inputContent.value;
  const hasImages = pendingImages.value.length > 0;
  
  if (!contentToAnalyze.trim() && !hasImages) return;
  if (decoderStore.isAnalyzing) return;

  decoderStore.setAnalyzing(true);
  decoderStore.setError(null);

  try {
    let data;
    if (hasImages) {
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

    decoderStore.addToHistory({
      originalContent: contentToAnalyze || (hasImages ? "[图片分析]" : ""),
      preview: hasImages ? "[图片消息]" : (contentToAnalyze.substring(0, 30) + (contentToAnalyze.length > 30 ? '...' : '')),
      timestamp: new Date().toLocaleString(),
      ...result,
    });
    
    // 清理已选图片
    pendingImages.value = [];
  } catch (err) {
    decoderStore.setError(err.message || '分析失败，请检查网络或配置');
  } finally {
    decoderStore.setAnalyzing(false);
  }
};

const startAudioSimulation = () => {
  simulationService.simulateAudio(
    () => { isRecording.value = true; },
    (text) => {
      isRecording.value = false;
      inputContent.value = text;
      handleAnalyze();
    }
  );
};

const startImageSimulation = () => {
  simulationService.simulateImage(
    () => { isScanning.value = true; },
    (text) => {
      isScanning.value = false;
      inputContent.value = text;
      handleAnalyze();
    }
  );
};

const clearHistory = () => {
  decoderStore.clearHistory();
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

        <InputPanel
          v-model:inputContent="inputContent"
          v-model:activeInputMode="activeInputMode"
          :isAnalyzing="decoderStore.isAnalyzing"
          @analyze="handleAnalyze"
          @startAudio="startAudioSimulation"
          @imageSelected="handleImageSelected"
        />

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
