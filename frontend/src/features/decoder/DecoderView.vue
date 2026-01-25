<script setup>
import { ref, watch, nextTick } from 'vue';
import { Sparkles, MessageSquareQuote, AlertTriangle } from 'lucide-vue-next';
import { analyzeApi } from '@/services/api';
import { useDecoderStore } from '@/stores/decoder';
import InputPanel from './components/InputPanel.vue';
import ResultPanel from './components/ResultPanel.vue';
import HistoryPanel from './components/HistoryPanel.vue';

const decoderStore = useDecoderStore();

const inputContent = ref('');
const activeInputMode = ref('text');
const isRecording = ref(false);
const isScanning = ref(false);
const selectedRelationship = ref('一般人际关系');

const relationshipOptions = [
  '一般人际关系',
  '恋人/配偶',
  '暧昧/约会',
  '同事/上下级',
  '亲子关系',
  '陌生人',
];

const error = ref(null);
const isRestoringHistory = ref(false);

watch(inputContent, (newVal) => {
  if (!isRestoringHistory.value) {
    decoderStore.clearResult();
  }
});

const handleAnalyze = async (manualContent = null) => {
  const contentToAnalyze = manualContent || inputContent.value;
  if (!contentToAnalyze.trim() || decoderStore.isAnalyzing) return;

  decoderStore.setAnalyzing(true);
  decoderStore.setError(null);

  try {
    const data = await analyzeApi.analyze(
      contentToAnalyze,
      selectedRelationship.value
    );
    if (!data || !data.result) {
      throw new Error('分析结果格式不正确或为空');
    }
    const result = data.result;

    decoderStore.addToHistory({
      originalContent: contentToAnalyze,
      preview:
        contentToAnalyze.substring(0, 30) +
        (contentToAnalyze.length > 30 ? '...' : ''),
      timestamp: new Date().toLocaleString(),
      ...result,
    });
  } catch (err) {
    decoderStore.setError(err.message || '分析失败，请检查网络或配置');
  } finally {
    decoderStore.setAnalyzing(false);
  }
};

const startAudioSimulation = () => {
  isRecording.value = true;
  setTimeout(() => {
    isRecording.value = false;
    inputContent.value =
      '（带着哭腔）你怎么总是这么晚才回消息？你是不是根本不在乎我了？';
    handleAnalyze();
  }, 3000);
};

const startImageSimulation = () => {
  isScanning.value = true;
  setTimeout(() => {
    isScanning.value = false;
    inputContent.value =
      'A: 明晚一起吃个饭？\nB: 看情况吧，最近挺忙的。\nA: 忙到连吃饭的时间都没有了？还是在躲着我？';
    handleAnalyze();
  }, 2500);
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

const presets = [
  {
    label: '高压沟通示例',
    text: '"我这都是为了你好，除了我还有谁能忍受你这种脾气？"',
  },
  {
    label: '情感施压示例',
    text: '"你要是不帮我这个忙，我真的不知道该怎么办了，我在你心里就这么不重要吗？"',
  },
];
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
          @startImage="startImageSimulation"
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
