<script setup>
import { ref, nextTick, onMounted } from 'vue';
import { 
  Shield, Sparkles, Send, Loader2, RefreshCcw, 
  MessageSquare, Target, Zap, ChevronRight, User, AlertTriangle
} from 'lucide-vue-next';

const chatContainer = ref(null);
const messages = ref([
  { 
    role: 'assistant', 
    content: '你怎么又不接我电话？我不是说了吗，我有急事找你，你现在做事怎么一点交代都没有？', 
    feedback: null 
  }
]);
const isTyping = ref(false);
const userInput = ref('');
const showFeedback = ref(true);

const scrollToBottom = async () => {
  await nextTick();
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
  }
};

const handleSend = async () => {
  if (!userInput.value.trim() || isTyping.value) return;

  const currentInput = userInput.value;
  userInput.value = '';
  
  messages.value.push({ role: 'user', content: currentInput });
  await scrollToBottom();
  
  isTyping.value = true;

  try {
    const chatHistory = messages.value.map(m => ({
      role: m.role,
      content: m.content
    }));

    const response = await fetch('/api/dojo/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ messages: chatHistory })
    });

    if (!response.ok) throw new Error('演练场能量不足，请稍后再试');

    const data = await response.json();
    messages.value.push({
      role: 'assistant',
      content: data.reply,
      feedback: data.feedback
    });
  } catch (err) {
    messages.value.push({
      role: 'assistant',
      content: `[系统错误]: ${err.message}`,
      isError: true
    });
  } finally {
    isTyping.value = false;
    await scrollToBottom();
  }
};

const resetDojo = () => {
  messages.value = [
    { 
      role: 'assistant', 
      content: '你怎么又不接我电话？我不是说了吗，我有急事找你，你现在做事怎么一点交代都没有？', 
      feedback: null 
    }
  ];
  userInput.value = '';
};

const getScoreColor = (score) => {
  if (score >= 80) return 'text-safe';
  if (score >= 60) return 'text-risk-mid';
  return 'text-risk-high';
};

onMounted(scrollToBottom);
</script>

<template>
  <div class="max-w-5xl mx-auto w-full flex flex-col h-[calc(100vh-12rem)] animate-in fade-in slide-in-from-bottom-8 duration-1000">
    <!-- Header -->
    <header class="flex items-center justify-between mb-6">
      <div class="flex flex-col gap-1">
        <h2 class="text-3xl font-black text-white flex items-center gap-3">
          社交演练场 <Shield class="text-blue-500 w-7 h-7" />
        </h2>
        <p class="text-slate-500 text-sm">当前演练对象：<span class="text-risk-high font-bold">控制型人格 (The Controller)</span></p>
      </div>
      <button 
        @click="resetDojo"
        class="flex items-center gap-2 px-4 py-2 glass-card hover:bg-white/5 text-slate-400 hover:text-white transition-all active:scale-95"
      >
        <RefreshCcw :size="16" />
        <span class="text-xs font-bold uppercase tracking-widest">重置演练</span>
      </button>
    </header>

    <!-- Chat Hub -->
    <div class="flex-1 overflow-hidden flex flex-col glass-card relative mb-6">
      <!-- Background Pulsing Effect -->
      <div class="absolute inset-0 bg-gradient-to-b from-blue-500/5 to-transparent pointer-events-none"></div>
      <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-transparent via-blue-500/20 to-transparent animate-pulse"></div>

      <!-- Messages Area -->
      <div 
        ref="chatContainer"
        class="flex-1 overflow-y-auto p-6 md:p-8 space-y-8 scroll-smooth"
      >
        <div 
          v-for="(msg, idx) in messages" 
          :key="idx"
          class="flex flex-col gap-4 animate-in fade-in slide-in-from-bottom-4 duration-500"
          :class="msg.role === 'user' ? 'items-end' : 'items-start'"
        >
          <!-- Message Bubble -->
          <div 
            class="max-w-[85%] md:max-w-[70%] p-5 rounded-2xl relative group"
            :class="[
              msg.role === 'user' 
                ? 'bg-gradient-to-br from-indigo-600 to-purple-700 text-white shadow-xl shadow-indigo-900/20' 
                : 'bg-slate-900/80 border border-white/5 text-slate-200'
            ]"
          >
            <!-- Avatar/Icon -->
            <div 
              class="absolute -top-3 w-6 h-6 rounded-full flex items-center justify-center text-[10px] font-black"
              :class="msg.role === 'user' ? '-right-2 bg-indigo-400 text-indigo-950' : '-left-2 bg-risk-high text-white'"
            >
              <User v-if="msg.role === 'user'" :size="12" />
              <AlertTriangle v-else :size="12" />
            </div>

            <p class="leading-relaxed font-medium">{{ msg.content }}</p>
          </div>

          <!-- Feedback Module (AI Assistant only) -->
          <div 
            v-if="msg.feedback" 
            class="w-full md:w-[80%] glass-card p-6 bg-slate-950/40 border-slate-800/50 animate-in zoom-in-95 duration-500"
          >
            <div class="flex items-center justify-between mb-4 pb-4 border-b border-white/5">
              <div class="flex items-center gap-2">
                <Zap class="text-amber-400" :size="18" />
                <span class="text-xs font-black uppercase text-slate-500 tracking-widest">即时反馈 (Live Feedback)</span>
              </div>
              <div class="flex items-center gap-1 font-mono font-bold" :class="getScoreColor(msg.feedback.score)">
                <Target :size="14" />
                {{ msg.feedback.score }}
              </div>
            </div>
            
            <div class="space-y-4">
              <div>
                <span class="text-[10px] font-bold text-slate-600 uppercase mb-1 block">分析</span>
                <p class="text-sm text-slate-400 leading-relaxed">{{ msg.feedback.analysis }}</p>
              </div>
              <div class="p-3 bg-safe/5 rounded-lg border border-safe/10">
                <span class="text-[10px] font-bold text-safe uppercase mb-1 block">进阶建议</span>
                <p class="text-sm text-safe/80 italic">“{{ msg.feedback.suggestion }}”</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Typing Indicator -->
        <div v-if="isTyping" class="flex gap-2 p-4 bg-slate-900/40 rounded-xl w-fit animate-pulse">
           <div class="w-2 h-2 rounded-full bg-slate-700"></div>
           <div class="w-2 h-2 rounded-full bg-slate-600"></div>
           <div class="w-2 h-2 rounded-full bg-slate-700"></div>
        </div>
      </div>

      <!-- Input Bar -->
      <div class="p-6 bg-slate-950/50 border-t border-white/5 backdrop-blur-xl">
        <form @submit.prevent="handleSend" class="flex gap-4">
          <input 
            v-model="userInput"
            type="text" 
            placeholder="输入你的回复，尝试设立底线..."
            class="flex-1 bg-white/5 border border-white/10 rounded-xl px-6 py-4 text-white placeholder:text-slate-600 focus:ring-2 ring-blue-500/30 transition-all outline-none"
            :disabled="isTyping"
          />
          <button 
            type="submit"
            :disabled="!userInput.trim() || isTyping"
            class="px-8 bg-blue-600 hover:bg-blue-500 disabled:opacity-30 disabled:grayscale transition-all rounded-xl text-white font-black flex items-center gap-3 active-shrink shadow-lg shadow-blue-900/40"
          >
            {{ isTyping ? '计算中' : '发送' }}
            <Send v-if="!isTyping" :size="20" />
            <Loader2 v-else class="animate-spin" :size="20" />
          </button>
        </form>
      </div>
    </div>

    <!-- Tips Footer -->
    <div class="flex items-center gap-6 px-4">
       <div class="flex items-center gap-2 text-slate-600">
          <ChevronRight :size="14" />
          <span class="text-[10px] font-black uppercase tracking-widest">通关技巧</span>
       </div>
       <div class="flex gap-4 text-[10px] font-bold text-slate-500 uppercase tracking-tighter">
          <span class="flex items-center gap-1"><Zap :size="10" class="text-amber-500" /> 温和而坚定</span>
          <span class="flex items-center gap-1"><Zap :size="10" class="text-amber-500" /> 不解释，不辩护</span>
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
