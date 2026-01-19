<script setup>
import { ref, onMounted, computed } from 'vue';
import { 
  Send, Sparkles, History, Trash2, Loader2, MessageSquareQuote, 
  Mic, Image as ImageIcon, Type, AlertCircle, TrendingUp, Scale, Flame, ShieldCheck, HeartHandshake
} from 'lucide-vue-next';
import { analyzeDialogue } from './api/openRouterService';

const inputContent = ref('');
const analysisResult = ref(null);
const isAnalyzing = ref(false);
const error = ref(null);
const history = ref([]);
const activeInputMode = ref('text'); // 'text', 'audio', 'image'
const isRecording = ref(false);
const isScanning = ref(false);

onMounted(() => {
  const saved = localStorage.getItem('see_insight_history');
  if (saved) history.value = JSON.parse(saved);
});

const handleAnalyze = async (manualContent = null) => {
  const contentToAnalyze = manualContent || inputContent.value;
  if (!contentToAnalyze.trim() || isAnalyzing.value) return;

  isAnalyzing.value = true;
  error.value = null;

  try {
    const result = await analyzeDialogue(contentToAnalyze);
    analysisResult.value = result;
    
    // 只有在文本模式下才保存预览
    const newEntry = {
      id: Date.now(),
      preview: contentToAnalyze.substring(0, 30) + (contentToAnalyze.length > 30 ? '...' : ''),
      content: contentToAnalyze,
      result: result,
      timestamp: new Date().toLocaleString()
    };
    
    history.value = [newEntry, ...history.value.slice(0, 9)];
    localStorage.setItem('see_insight_history', JSON.stringify(history.value));
  } catch (err) {
    error.value = err.message || '分析失败，请检查网络或配置';
  } finally {
    isAnalyzing.value = false;
  }
};

// 模拟语音录制
const startAudioSimulation = () => {
  isRecording.value = true;
  setTimeout(() => {
    isRecording.value = false;
    inputContent.value = "（带着哭腔）你怎么总是这么晚才回消息？你是不是根本不在乎我了？";
    handleAnalyze();
  }, 3000);
};

// 模拟图片 OCR 扫描
const startImageSimulation = () => {
  isScanning.value = true;
  setTimeout(() => {
    isScanning.value = false;
    inputContent.value = "A: 明晚一起吃个饭？\nB: 看情况吧，最近挺忙的。\nA: 忙到连吃饭的时间都没有了？还是在躲着我？";
    handleAnalyze();
  }, 2500);
};

const clearHistory = () => {
  history.value = [];
  localStorage.removeItem('see_insight_history');
};

const loadFromHistory = (item) => {
  inputContent.value = item.content;
  analysisResult.value = item.result;
};

// 根据颜色值获取对应的 CSS 类
const getEmotionColorClass = (color) => {
  const colors = {
    red: 'bg-risk-high shadow-[0_0_12px_rgba(239,68,68,0.4)]',
    orange: 'bg-risk-mid shadow-[0_0_12px_rgba(249,115,22,0.4)]',
    safe: 'bg-safe shadow-[0_0_12px_rgba(34,197,94,0.4)]',
    pink: 'bg-emotion shadow-[0_0_12px_rgba(236,72,153,0.4)]'
  };
  return colors[color] || colors.orange;
};

// 典型场景预设
const presets = [
  { label: 'PUA 场景', text: '“我这都是为了你好，除了我还有谁能忍受你这种脾气？”' },
  { label: '道德绑架', text: '“你要是不帮我这个忙，我真的不知道该怎么办了，我在你心里就这么不重要吗？”' }
];
</script>

<template>
  <div class="max-w-7xl mx-auto w-full flex flex-col gap-8 pb-20 animate-in fade-in slide-in-from-bottom-8 duration-1000">
    <!-- Header -->
    <header class="flex flex-col gap-3">
      <h2 class="text-4xl font-black text-white flex items-center gap-4">
        关系透镜 <Sparkles class="text-purple-400 w-8 h-8 animate-pulse" />
      </h2>
      <p class="text-slate-400 text-lg">输入社交素材，AI 深度解码潜台词与情绪黑盒</p>
    </header>

    <div class="grid grid-cols-1 xl:grid-cols-12 gap-8 items-start">
      <!-- Input Column -->
      <div class="xl:col-span-7 flex flex-col gap-6">
        <!-- Input Modes Tab -->
        <div class="flex p-1 bg-slate-900/50 rounded-2xl border border-white/5 w-fit">
          <button 
            v-for="mode in [
              { id: 'text', icon: Type, label: '文字' },
              { id: 'audio', icon: Mic, label: '模拟语音' },
              { id: 'image', icon: ImageIcon, label: '模拟截图' }
            ]" 
            :key="mode.id"
            @click="activeInputMode = mode.id"
            :class="[
              'flex items-center gap-2 px-6 py-2.5 rounded-xl transition-all duration-300 font-bold text-sm',
              activeInputMode === mode.id ? 'bg-purple-600 text-white shadow-lg shadow-purple-900/40' : 'text-slate-500 hover:text-slate-300'
            ]"
          >
            <component :is="mode.id === 'text' ? Type : mode.id === 'audio' ? Mic : ImageIcon" :size="16" />
            {{ mode.label }}
          </button>
        </div>

        <div class="glass-card group relative">
          <!-- Text Mode -->
          <div v-if="activeInputMode === 'text'" class="p-8">
            <div class="flex items-center justify-between mb-4">
              <label class="text-sm font-bold text-slate-500 uppercase tracking-widest flex items-center gap-2">
                <MessageSquareQuote :size="16" /> 对话内容
              </label>
              <div class="flex gap-2">
                <button 
                  v-for="p in presets" :key="p.label"
                  @click="inputContent = p.text"
                  class="text-[10px] px-2 py-1 rounded bg-white/5 hover:bg-white/10 text-slate-400 transition-colors"
                >
                  {{ p.label }}
                </button>
              </div>
            </div>
            <textarea
              v-model="inputContent"
              placeholder="粘贴聊天记录、邮件或对话..."
              class="w-full h-48 bg-transparent border-none focus:ring-0 text-slate-100 placeholder:text-slate-700 resize-none text-xl leading-relaxed font-medium"
            ></textarea>
            
            <div class="flex items-center justify-between pt-6 border-t border-white/5">
              <span class="text-xs text-slate-600 font-mono">{{ inputContent.length }} CHARS</span>
              <div class="flex gap-3">
                <button @click="inputContent = ''" class="px-4 py-2 text-sm text-slate-500 hover:text-red-400 transition-colors active:scale-95">清空</button>
                <button
                  @click="handleAnalyze()"
                  :disabled="!inputContent.trim() || isAnalyzing"
                  class="flex items-center gap-2 px-8 py-3 bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-500 hover:to-indigo-500 disabled:opacity-30 disabled:grayscale rounded-xl font-black text-white transition-all shadow-xl shadow-purple-900/20 active-shrink"
                >
                  <Loader2 v-if="isAnalyzing" class="animate-spin" :size="20" />
                  <Send v-else :size="20" />
                  开始洞察
                </button>
              </div>
            </div>
          </div>

          <!-- Audio Simulation Mode -->
          <div v-if="activeInputMode === 'audio'" class="p-12 flex flex-col items-center justify-center gap-8 min-h-[300px]">
            <div 
              class="relative w-24 h-24 flex items-center justify-center rounded-full border-2 transition-all duration-700"
              :class="isRecording ? 'border-red-500 scale-125' : 'border-slate-800'"
            >
              <div v-if="isRecording" class="absolute inset-0 bg-red-500/20 rounded-full animate-ping"></div>
              <Mic :size="40" :class="isRecording ? 'text-red-500' : 'text-slate-600'" />
            </div>
            <div class="text-center">
              <h4 class="text-white font-bold text-xl mb-2">{{ isRecording ? '正在捕捉情绪波长...' : '点击模拟语音分析' }}</h4>
              <p class="text-slate-500 text-sm max-w-xs">AI 将分析语调中的潜在情绪压力（演示功能）</p>
            </div>
            <button 
              @click="startAudioSimulation"
              :disabled="isRecording || isAnalyzing"
              class="px-10 py-3 bg-red-600 hover:bg-red-500 rounded-2xl font-black text-white transition-all shadow-xl shadow-red-900/20 active-shrink disabled:opacity-50"
            >
              {{ isRecording ? 'REC...' : '开始模拟录制' }}
            </button>
          </div>

          <!-- Image Simulation Mode -->
          <div v-if="activeInputMode === 'image'" class="p-12 flex flex-col items-center justify-center gap-8 min-h-[300px]">
             <div class="relative w-48 h-32 bg-slate-900/50 rounded-xl border border-dashed border-slate-700 flex items-center justify-center overflow-hidden">
                <ImageIcon v-if="!isScanning" :size="32" class="text-slate-700" />
                <div v-if="isScanning" class="absolute inset-0">
                  <div class="w-full h-1 bg-purple-500/50 shadow-[0_0_15px_rgba(168,85,247,0.8)] absolute top-0 left-0 animate-[scan_2s_ease-in-out_infinite]"></div>
                  <div class="p-3 space-y-2 opacity-20">
                    <div class="h-2 w-full bg-slate-700 rounded"></div>
                    <div class="h-2 w-3/4 bg-slate-700 rounded"></div>
                    <div class="h-2 w-full bg-slate-700 rounded"></div>
                  </div>
                </div>
             </div>
             <div class="text-center">
              <h4 class="text-white font-bold text-xl mb-2">{{ isScanning ? '正在提取文本向量...' : '模拟聊天截图 OCR' }}</h4>
              <p class="text-slate-500 text-sm">上传图片以模拟对话内容自动识别（演示功能）</p>
            </div>
            <button 
               @click="startImageSimulation"
               :disabled="isScanning || isAnalyzing"
               class="px-10 py-3 bg-indigo-600 hover:bg-indigo-500 rounded-2xl font-black text-white transition-all shadow-xl shadow-indigo-900/20 active-shrink disabled:opacity-50"
            >
              {{ isScanning ? 'SCANNING...' : '模拟图片识别' }}
            </button>
          </div>
        </div>

        <!-- Result Area -->
        <div v-if="analysisResult" class="flex flex-col gap-6 animate-in zoom-in-95 duration-700">
           <!-- Subtext Translation -->
           <div class="glass-card p-8">
              <div class="flex items-center gap-3 mb-6">
                <BrainCircuit class="text-purple-400" :size="24" />
                <h3 class="text-xl font-black text-white">潜台词翻译 (The Decoder)</h3>
              </div>
              <div class="space-y-4">
                <div v-for="(item, idx) in analysisResult.subtext" :key="idx" class="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div class="p-4 bg-slate-950/50 rounded-xl border border-white/5">
                    <span class="text-[10px] font-bold text-slate-500 uppercase mb-2 block">Original</span>
                    <p class="text-slate-400 italic">“{{ item.original }}”</p>
                  </div>
                  <div class="p-4 bg-purple-900/20 rounded-xl border border-purple-500/20">
                    <span class="text-[10px] font-bold text-purple-400 uppercase mb-2 block">Deep Intent</span>
                    <p class="text-white font-medium text-lg">{{ item.intent }}</p>
                  </div>
                </div>
              </div>
           </div>

           <!-- Emotion & Power -->
           <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <!-- Emotion Spectrum -->
              <div class="glass-card p-8">
                 <div class="flex items-center gap-3 mb-6">
                    <Flame class="text-pink-500" :size="24" />
                    <h3 class="text-xl font-black text-white">情绪光谱仪</h3>
                 </div>
                 <div class="space-y-6">
                    <div v-for="emo in analysisResult.emotions" :key="emo.label">
                       <div class="flex justify-between items-end mb-2">
                          <span class="text-sm font-bold text-slate-300">{{ emo.label }}</span>
                          <span class="text-sm font-mono text-slate-500">{{ emo.value }}%</span>
                       </div>
                       <div class="h-2 w-full bg-slate-900 rounded-full overflow-hidden">
                          <div 
                            class="h-full transition-all duration-1000 ease-out" 
                            :class="getEmotionColorClass(emo.color)"
                            :style="{ width: `${emo.value}%` }"
                          ></div>
                       </div>
                    </div>
                 </div>
              </div>

              <!-- Power Balance -->
              <div class="glass-card p-8">
                 <div class="flex items-center gap-3 mb-6">
                    <Scale class="text-amber-400" :size="24" />
                    <h3 class="text-xl font-black text-white">权力天平</h3>
                 </div>
                 <div class="flex flex-col gap-6 h-full">
                    <div class="relative pt-8 pb-4">
                       <div class="h-4 w-full bg-slate-900 rounded-full flex overflow-hidden ring-4 ring-slate-950">
                          <div class="h-full bg-blue-500 transition-all duration-1000 shadow-[0_0_15px_rgba(59,130,246,0.5)]" :style="{ width: `${analysisResult.powerBalance.user}%` }"></div>
                          <div class="h-full bg-risk-high transition-all duration-1000 shadow-[0_0_15px_rgba(239,68,68,0.5)]" :style="{ width: `${analysisResult.powerBalance.opponent}%` }"></div>
                       </div>
                       <div class="absolute -top-1 left-0 flex flex-col items-center" :style="{ left: `calc(${analysisResult.powerBalance.user}% - 8px)` }">
                          <div class="w-4 h-4 rounded-full bg-white border-4 border-blue-500 z-10"></div>
                       </div>
                    </div>
                    <div class="flex justify-between text-xs font-black uppercase tracking-tighter">
                       <span class="text-blue-400">Your Base</span>
                       <span class="text-risk-high">Opponent</span>
                    </div>
                    <div class="mt-4 p-4 rounded-xl bg-white/5 border border-white/5">
                       <div class="text-lg font-bold text-gradient mb-1">{{ analysisResult.powerBalance.status }}</div>
                       <p class="text-sm text-slate-400">{{ analysisResult.powerBalance.reason }}</p>
                    </div>
                 </div>
              </div>
           </div>

           <!-- Red Flags -->
           <div class="glass-card p-8">
              <div class="flex items-center gap-3 mb-6">
                 <AlertCircle class="text-risk-high" :size="24" />
                 <h3 class="text-xl font-black text-white">红旗侦测 (Red Flags)</h3>
              </div>
              <div class="flex flex-wrap gap-3">
                 <div 
                    v-for="flag in analysisResult.flags" :key="flag.type"
                    class="group relative flex items-center gap-2 px-4 py-2 bg-risk-high/10 border border-risk-high/30 rounded-xl text-risk-high"
                 >
                    <span class="font-bold border-r border-risk-high/30 pr-2">{{ flag.type }}</span>
                    <span class="text-sm">{{ flag.description }}</span>
                 </div>
              </div>
           </div>

           <!-- Strategies -->
           <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div class="glass-card p-8 border-safe/20 hover:border-safe/40 transition-colors">
                 <div class="flex items-center gap-3 mb-4">
                    <HeartHandshake class="text-safe" :size="24" />
                    <h3 class="text-xl font-black text-safe">温和方案 (Soft)</h3>
                 </div>
                 <p class="text-slate-300 leading-relaxed">{{ analysisResult.strategies.soft }}</p>
              </div>
              <div class="glass-card p-8 border-purple-500/20 hover:border-purple-500/40 transition-colors">
                 <div class="flex items-center gap-3 mb-4">
                    <ShieldCheck class="text-purple-400" :size="24" />
                    <h3 class="text-xl font-black text-purple-400">坚定方案 (Firm)</h3>
                 </div>
                 <p class="text-slate-300 leading-relaxed">{{ analysisResult.strategies.firm }}</p>
              </div>
           </div>
        </div>

        <div v-if="error" class="p-6 bg-red-500/10 border border-red-500/20 rounded-2xl text-red-400 flex items-center gap-3 animate-shake">
          <AlertCircle />
          <p class="font-bold">{{ error }}</p>
        </div>
      </div>

      <!-- Sidebar Column -->
      <div class="xl:col-span-5 h-full">
        <div class="glass-card p-8 flex flex-col gap-8 sticky top-8">
          <div class="flex items-center justify-between">
            <h3 class="text-xl font-black flex items-center gap-3 text-slate-100">
              <History :size="20" class="text-slate-500" /> 历史记录
            </h3>
            <button @click="clearHistory" class="p-2 hover:bg-white/5 rounded-xl text-slate-600 hover:text-red-400 transition-all active:scale-90">
              <Trash2 :size="18" />
            </button>
          </div>

          <div v-if="history.length === 0" class="flex flex-col items-center justify-center py-20 text-slate-700 gap-4">
            <div class="w-16 h-16 rounded-3xl bg-slate-900 flex items-center justify-center border border-white/5">
              <History :size="32" />
            </div>
            <p class="font-bold uppercase tracking-widest text-xs">No Records Yet</p>
          </div>

          <div v-else class="space-y-4">
            <button
              v-for="item in history"
              :key="item.id"
              @click="loadFromHistory(item)"
              class="w-full text-left p-6 rounded-2xl border border-white/5 hover:border-purple-500/30 hover:bg-purple-500/5 transition-all group relative overflow-hidden"
            >
              <div class="relative z-10">
                <p class="font-bold text-slate-300 line-clamp-2 group-hover:text-white transition-colors">
                  {{ item.preview }}
                </p>
                <div class="flex items-center justify-between mt-4">
                  <span class="text-[10px] font-mono text-slate-600 group-hover:text-slate-400 font-bold tracking-tighter">{{ item.timestamp }}</span>
                  <TrendingUp :size="14" class="text-slate-700 group-hover:text-purple-500 transition-colors" />
                </div>
              </div>
              <div class="absolute inset-0 bg-gradient-to-br from-purple-600/5 to-transparent opacity-0 group-hover:opacity-100 transition-opacity"></div>
            </button>
          </div>

          <div class="mt-auto p-6 rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-white/5">
            <h4 class="text-white font-black mb-2 flex items-center gap-2">
              <ShieldCheck :size="16" class="text-blue-400" /> 隐私承诺
            </h4>
            <p class="text-xs text-slate-500 leading-relaxed">您的所有分析请求均通过安全代理处理，数据不进行永久留存。历史记录仅保存在您的浏览器本地。</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes scan {
  0% { top: 0; }
  50% { top: 100%; }
  100% { top: 0; }
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-4px); }
  75% { transform: translateX(4px); }
}

.animate-shake {
  animation: shake 0.4s ease-in-out;
}
</style>

<style scoped>
.prose {
  line-height: 1.8;
}
</style>
