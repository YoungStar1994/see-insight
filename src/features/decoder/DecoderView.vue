<script setup>
import { ref, onMounted } from 'vue';
import { Send, Sparkles, History, Trash2, Loader2, MessageSquareQuote } from 'lucide-vue-next';
import { analyzeDialogue } from './api/openRouterService';

const inputContent = ref('');
const analysisResult = ref('');
const isAnalyzing = ref(false);
const error = ref(null);
const history = ref([]);

onMounted(() => {
  const saved = localStorage.getItem('see_insight_history');
  if (saved) history.value = JSON.parse(saved);
});

const handleAnalyze = async () => {
  if (!inputContent.value.trim() || isAnalyzing.value) return;

  isAnalyzing.value = true;
  error.value = null;

  try {
    const apiKey = import.meta.env.VITE_OPENROUTER_API_KEY;
    const result = await analyzeDialogue(inputContent.value, apiKey);
    analysisResult.value = result;
    
    const newEntry = {
      id: Date.now(),
      preview: inputContent.value.substring(0, 30) + (inputContent.value.length > 30 ? '...' : ''),
      content: inputContent.value,
      result: result,
      timestamp: new Date().toLocaleString()
    };
    
    history.value = [newEntry, ...history.value.slice(0, 9)];
    localStorage.setItem('see_insight_history', JSON.stringify(history.value));
  } catch (err) {
    error.value = err.message || '分析失败，请检查网络或 API 配置';
  } finally {
    isAnalyzing.value = false;
  }
};

const clearHistory = () => {
  history.value = [];
  localStorage.removeItem('see_insight_history');
};

const loadFromHistory = (item) => {
  inputContent.value = item.content;
  analysisResult.value = item.result;
};
</script>

<template>
  <div class="max-w-6xl mx-auto w-full flex flex-col gap-6 animate-in fade-in slide-in-from-bottom-4 duration-700">
    <!-- Header -->
    <header class="flex flex-col gap-2">
      <h2 class="text-3xl font-bold text-white flex items-center gap-3">
        关系透镜 <Sparkles class="text-yellow-400 w-6 h-6 animate-pulse" />
      </h2>
      <p class="text-slate-400">输入对话片段，AI 将为你解码潜台词与深层动机</p>
    </header>

    <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
      <!-- Input Area -->
      <div class="lg:col-span-12 xl:col-span-7 flex flex-col gap-4">
        <div class="glass-card p-6 flex flex-col gap-4 focus-within:ring-2 ring-blue-500/30 transition-all duration-300">
          <div class="flex items-center justify-between">
            <label class="text-sm font-medium text-slate-400 flex items-center gap-2">
              <MessageSquareQuote :size="16" /> 对话内容
            </label>
            <span class="text-xs text-slate-500">{{ inputContent.length }} / 2000 字符</span>
          </div>
          <textarea
            v-model="inputContent"
            placeholder="粘贴一段让你困惑、尴尬或不解的聊天记录..."
            class="w-full h-48 bg-transparent border-none focus:ring-0 text-slate-100 placeholder:text-slate-600 resize-none text-lg leading-relaxed"
          ></textarea>
          
          <div class="flex items-center justify-between pt-4 border-t border-white/5">
            <button
              @click="inputContent = ''"
              class="text-sm text-slate-500 hover:text-red-400 transition-colors"
            >
              清空文本
            </button>
            <button
              @click="handleAnalyze"
              :disabled="!inputContent.trim() || isAnalyzing"
              class="flex items-center gap-2 px-6 py-2.5 bg-blue-600 hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed rounded-xl font-semibold text-white transition-all shadow-lg shadow-blue-600/20 active:scale-95"
            >
              <Loader2 v-if="isAnalyzing" class="animate-spin" :size="20" />
              <Send v-else :size="20" />
              {{ isAnalyzing ? '解析中...' : '开始洞察' }}
            </button>
          </div>
        </div>

        <div v-if="error" class="p-4 bg-red-500/10 border border-red-500/30 rounded-xl text-red-400 text-sm flex items-center gap-2">
          <span>⚠️</span> {{ error }}
        </div>

        <!-- Result Area -->
        <div v-if="analysisResult" class="glass-card p-8 min-h-[400px] animate-in zoom-in-95 duration-500 relative overflow-hidden group">
          <div class="absolute top-0 right-0 p-4 opacity-10 group-hover:opacity-20 transition-opacity">
            <Sparkles :size="80" />
          </div>
          <div class="prose prose-invert max-w-none prose-headings:text-blue-400 prose-strong:text-purple-400 prose-p:text-slate-300">
            <div v-html="analysisResult.replace(/\n/g, '<br>')"></div>
          </div>
        </div>
      </div>

      <!-- History Sidebar -->
      <div class="lg:col-span-12 xl:col-span-5">
        <div class="glass-card p-6 flex flex-col gap-6 sticky top-8">
          <div class="flex items-center justify-between">
            <h3 class="font-bold flex items-center gap-2 text-slate-200">
              <History :size="18" /> 历史记录
            </h3>
            <button @click="clearHistory" class="p-2 hover:bg-white/5 rounded-lg text-slate-500 transition-colors">
              <Trash2 :size="16" />
            </button>
          </div>

          <div v-if="history.length === 0" class="flex flex-col items-center justify-center py-12 text-slate-600 gap-3">
            <div class="w-12 h-12 rounded-full bg-white/5 flex items-center justify-center">
              <History :size="24" />
            </div>
            <p class="text-sm">暂无历史记录</p>
          </div>

          <div v-else class="space-y-3">
            <button
              v-for="item in history"
              :key="item.id"
              @click="loadFromHistory(item)"
              class="w-full text-left p-4 rounded-xl border border-white/5 hover:bg-white/5 hover:border-white/10 transition-all group"
            >
              <p class="text-sm font-medium text-slate-300 line-clamp-1 group-hover:text-blue-400 transition-colors">
                {{ item.preview }}
              </p>
              <span class="text-[10px] text-slate-500 mt-1 block">{{ item.timestamp }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.prose {
  line-height: 1.8;
}
</style>
