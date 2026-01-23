<script setup>
import { ref, nextTick, onMounted, computed } from 'vue';
import { 
  Shield, Sparkles, Send, Loader2, RefreshCcw, 
  MessageSquare, Target, Zap, ChevronRight, User, AlertTriangle, AlertCircle
} from 'lucide-vue-next';
import { dojoApi } from '@/services/api';
import { useDojoStore } from '@/stores/dojo';

const dojoStore = useDojoStore();

const chatContainer = ref(null);
const showFeedback = ref(true);
const error = ref(null);

const messages = computed(() => dojoStore.messages);
const isTyping = computed(() => dojoStore.isTyping);
const userInput = computed({
  get: () => dojoStore.userInput,
  set: (val) => dojoStore.setUserInput(val)
});

const scrollToBottom = async () => {
  await nextTick();
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
  }
};

const handleSend = async () => {
  if (!userInput.value.trim() || isTyping.value) return;

  const currentInput = userInput.value;
  dojoStore.setUserInput('');
  
  dojoStore.addMessage({ role: 'user', content: currentInput });
  await scrollToBottom();
  
  dojoStore.setTyping(true);
  error.value = null;

  try {
    const chatHistory = messages.value.map(m => ({
      role: m.role,
      content: m.content
    }));

    const data = await dojoApi.sendMessage(chatHistory);
    
    dojoStore.addMessage({
      role: 'assistant',
      content: data.reply,
      feedback: data.feedback
    });
  } catch (err) {
    error.value = err.message;
    console.error('[Dojo] 发送失败:', err.message);
  } finally {
    dojoStore.setTyping(false);
    await scrollToBottom();
  }
};

const resetDojo = () => {
  dojoStore.resetDojo();
};

const getScoreColor = (score) => {
  if (score >= 80) return 'text-safe';
  if (score >= 60) return 'text-risk-mid';
  return 'text-risk-high';
};

onMounted(scrollToBottom);
</script>

<template>
  <div class="max-w-5xl mx-auto w-full flex flex-col flex-1 animate-in fade-in slide-in-from-bottom-8 duration-1000">
    <!-- Header -->
    <header class="flex items-center justify-between mb-4 md:mb-6 flex-shrink-0">
      <div class="flex flex-col gap-1">
        <h2 class="text-2xl md:text-3xl font-black text-white flex items-center gap-2 md:gap-3">
          <Shield class="text-blue-500 w-6 h-6 md:w-7 md:h-7" />
          <span class="hidden md:inline">社交演练场</span>
          <span class="md:hidden">演练场</span>
        </h2>
        <p class="text-slate-500 text-xs md:text-sm hidden md:block">当前演练对象：<span class="text-risk-high font-bold">控制型人格 (The Controller)</span></p>
      </div>
      <button 
        @click="resetDojo"
        class="flex items-center gap-1 md:gap-2 px-3 py-2 md:px-4 glass-card hover:bg-white/5 text-slate-400 hover:text-white transition-all active:scale-95"
      >
        <RefreshCcw :size="14" />
        <span class="text-[10px] md:text-xs font-bold uppercase tracking-widest hidden md:inline">重置演练</span>
      </button>
    </header>

    <!-- Chat Hub -->
    <div class="flex-1 flex flex-col glass-card relative flex-shrink-0 overflow-hidden">
      <!-- Background Pulsing Effect -->
      <div class="absolute inset-0 bg-gradient-to-b from-blue-500/5 to-transparent pointer-events-none"></div>
      <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-transparent via-blue-500/20 to-transparent animate-pulse"></div>

      <!-- Messages Area -->
      <div 
        ref="chatContainer"
        class="flex-1 overflow-y-auto p-4 md:p-6 lg:p-8 space-y-6 md:space-y-8 scroll-smooth"
      >
        <div 
          v-for="(msg, idx) in messages" 
          :key="idx"
          class="flex flex-col gap-3 md:gap-4 animate-in fade-in slide-in-from-bottom-4 duration-500"
          :class="msg.role === 'user' ? 'items-end' : 'items-start'"
        >
          <!-- Message Bubble -->
          <div 
            class="max-w-[90%] md:max-w-[80%] p-4 md:p-5 rounded-2xl relative group transition-all"
            :class="[
              msg.role === 'user' 
                ? 'bg-gradient-to-br from-indigo-600 to-purple-700 text-white shadow-xl shadow-indigo-900/20' 
                : 'bg-white/70 dark:bg-slate-900/80 border border-slate-200 dark:border-white/5 text-slate-900 dark:text-slate-200 shadow-sm backdrop-blur-md'
            ]"
          >
            <!-- Avatar/Icon -->
            <div 
              class="absolute -top-2 -right-2 w-5 h-5 md:w-6 md:h-6 rounded-full flex items-center justify-center text-[10px] font-black"
              :class="msg.role === 'user' ? 'bg-indigo-400 text-indigo-950' : 'bg-risk-high text-white'"
            >
              <User v-if="msg.role === 'user'" :size="10" />
              <AlertTriangle v-else :size="10" />
            </div>

            <p class="leading-relaxed font-medium text-sm md:text-base">{{ msg.content }}</p>
          </div>

          <!-- Feedback Module (AI Assistant only) -->
          <div 
            v-if="msg.feedback" 
            class="w-full md:w-[85%] glass-card p-4 md:p-6 bg-white/40 dark:bg-slate-950/40 border-slate-200 dark:border-slate-800/50 animate-in zoom-in-95 duration-500"
          >
            <div class="flex items-center justify-between mb-3 md:mb-4 pb-3 md:pb-4 border-b border-white/5">
              <div class="flex items-center gap-2">
                <Zap class="text-amber-400" :size="16" />
                <span class="text-[10px] md:text-xs font-black uppercase text-slate-500 tracking-widest">即时反馈</span>
              </div>
              <div class="flex items-center gap-1 font-mono font-bold" :class="getScoreColor(msg.feedback.score)">
                <Target :size="12" />
                <span class="text-sm md:text-base">{{ msg.feedback.score }}</span>
              </div>
            </div>
            
            <div class="space-y-3 md:space-y-4">
              <div>
                <span class="text-[10px] font-bold text-slate-600 uppercase mb-1 block">分析</span>
                <p class="text-sm text-slate-400 leading-relaxed">{{ msg.feedback.analysis }}</p>
              </div>
              <div class="p-3 bg-safe/5 rounded-lg border border-safe/10">
                <span class="text-[10px] font-bold text-safe uppercase mb-1 block">建议</span>
                <p class="text-sm text-safe/80 italic">"{{ msg.feedback.suggestion }}"</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Typing Indicator -->
        <div v-if="isTyping" class="flex gap-2 p-4 bg-white/40 dark:bg-slate-900/40 backdrop-blur-md border border-slate-200 dark:border-transparent rounded-xl w-fit animate-pulse">
           <div class="w-2 h-2 rounded-full bg-slate-300 dark:bg-slate-700"></div>
           <div class="w-2 h-2 rounded-full bg-slate-400 dark:bg-slate-600"></div>
           <div class="w-2 h-2 rounded-full bg-slate-300 dark:bg-slate-700"></div>
        </div>
      </div>

      <!-- Input Bar - Fixed at bottom -->
      <div class="flex-shrink-0 p-3 md:p-6 bg-white/40 dark:bg-slate-950/80 border-t border-slate-200 dark:border-white/5 backdrop-blur-xl transition-colors">
        <!-- Error Display -->
        <div v-if="error" class="mb-3 p-3 bg-risk-high/10 border border-risk-high/20 rounded-lg flex items-center gap-2">
          <AlertCircle :size="16" class="text-risk-high" />
          <span class="text-sm text-risk-high">{{ error }}</span>
        </div>
        <form @submit.prevent="handleSend" class="flex gap-2 md:gap-4">
          <input 
            v-model="userInput"
            type="text" 
            placeholder="输入你的回复..."
            class="flex-1 bg-white/60 dark:bg-white/5 border border-slate-200 dark:border-white/10 rounded-xl px-3 md:px-6 py-3 md:py-4 text-sm md:text-base text-slate-900 dark:text-white placeholder:text-slate-400 dark:placeholder:text-slate-600 focus:ring-2 ring-blue-500/30 transition-all outline-none shadow-inner dark:shadow-none"
            :disabled="isTyping"
          />
          <button 
            type="submit"
            :disabled="!userInput.trim() || isTyping"
            class="px-4 md:px-8 bg-blue-600 hover:bg-blue-500 disabled:opacity-30 disabled:grayscale transition-all rounded-xl text-white font-black flex items-center gap-2 active-shrink shadow-lg shadow-blue-900/40 text-sm md:text-base"
          >
            {{ isTyping ? '' : '发送' }}
            <Loader2 v-if="isTyping" class="animate-spin" :size="18" />
            <Send v-else :size="18" />
          </button>
        </form>
      </div>
    </div>

    <!-- Tips Footer -->
    <div class="hidden md:flex items-center gap-6 px-4 mt-4 flex-shrink-0">
       <div class="flex items-center gap-2 text-slate-600">
          <ChevronRight :size="14" />
          <span class="text-[10px] font-black uppercase tracking-widest">通关技巧</span>
       </div>
       <div class="flex gap-4 text-[10px] font-bold text-slate-500 uppercase tracking-tighter">
          <span class="flex items-center gap-1"><Zap :size="10" class="text-amber-500" /> 温和而坚定</span>
          <span class="flex items-center gap-1"><Zap :size="10" class="text-amber-500" /> 不解释不辩护</span>
          <span class="flex items-center gap-1"><Zap :size="10" class="text-amber-500" /> 识别情绪勒索</span>
       </div>
    </div>
  </div>
</template>

<style scoped>
::-webkit-scrollbar {
  width: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}
::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.1);
}
</style>
