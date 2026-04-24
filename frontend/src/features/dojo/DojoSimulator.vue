<script setup>
import { ref, nextTick, onMounted, computed, watch } from 'vue';
import {
  Shield,
  Send,
  Loader2,
  RefreshCcw,
  Target,
  Zap,
  ChevronRight,
  User,
  AlertTriangle,
  AlertCircle,
  X,
  Maximize2,
  Minimize2,
} from 'lucide-vue-next';
import { dojoApi, historyApi } from '@/services/api';
import { useDojoStore } from '@/stores/dojo';
import DojoSetup from './DojoSetup.vue';
import BaseInput from '@/components/ui/BaseInput.vue';
import BaseButton from '@/components/ui/BaseButton.vue';
import { useUserStore } from '@/stores/user';
const dojoStore = useDojoStore();
const userStore = useUserStore();
const dojoSessionId = ref(`dojo-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`);

const chatContainer = ref(null);
const error = ref(null);

const messages = computed(() => dojoStore.messages);
const isTyping = computed(() => dojoStore.isTyping);
const isConfigured = computed(() => dojoStore.isConfigured);
const currentConfig = computed(() => dojoStore.currentConfig);

const userInput = computed({
  get: () => dojoStore.userInput,
  set: (val) => dojoStore.setUserInput(val),
});

// Watch for configuration changes to scroll to bottom when starting
watch(isConfigured, async (newVal) => {
  if (newVal) {
    await scrollToBottom();
  }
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
    const chatHistory = messages.value.map((m) => ({
      role: m.role,
      content: m.content,
    }));

    const data = await dojoApi.sendMessage(chatHistory, {
      characterId: currentConfig.value.characterId,
      scenarioId: currentConfig.value.scenarioId,
    });

    if (!data || !data.reply) {
      throw new Error('服务器未返回有效的回复内容');
    }

    dojoStore.addMessage({
      role: 'assistant',
      content: data.reply,
      feedback: data.feedback,
    });

    // 异步保存对话历史（不影响主流程）
    if (userStore.isAuthenticated && data.feedback) {
      const allMessages = messages.value.map((m) => ({
        role: m.role,
        content: m.content,
      }));
      historyApi.saveDojoHistory({
        sessionId: dojoSessionId.value,
        characterId: currentConfig.value.characterId || null,
        customCharacterId: currentConfig.value.customCharacterId || null,
        scenarioId: currentConfig.value.scenarioId || null,
        messages: JSON.stringify(allMessages),
        feedbackScore: data.feedback.score || null,
        feedbackAnalysis: data.feedback.analysis || null,
        feedbackSuggestion: data.feedback.suggestion || null,
      }).catch(err => {
        console.warn('[Dojo] 对话历史保存失败（不影响使用）:', err.message);
      });
    }
  } catch (err) {
    error.value = err.message;
    console.error('[Dojo] 发送失败:', err.message);
  } finally {
    dojoStore.setTyping(false);
    await scrollToBottom();
  }
};

const handleExit = () => {
  if (confirm('确定要结束当前演练吗？所有进度将丢失。')) {
    dojoStore.exitDojo();
  }
};

const resetDojo = () => {
  if (confirm('确定要重置当前演练吗？')) {
    dojoStore.resetDojo();
  }
};

const getScoreColor = (score) => {
  if (score >= 80) return 'text-safe';
  if (score >= 60) return 'text-risk-mid';
  return 'text-risk-high';
};

const getStressLevel = computed(() => {
  // Simple stress calculation based on last feedback score
  const lastMsg = messages.value
    .slice()
    .reverse()
    .find((m) => m.feedback);
  if (!lastMsg) return 'normal';
  const score = lastMsg.feedback.score;
  if (score < 40) return 'high';
  if (score < 70) return 'medium';
  return 'low';
});

const stressClasses = computed(() => {
  switch (getStressLevel.value) {
    case 'high':
      return 'shadow-[0_0_50px_rgba(239,68,68,0.3)] border-risk-high/30';
    case 'medium':
      return 'shadow-[0_0_30px_rgba(234,179,8,0.2)] border-risk-mid/30';
    default:
      return '';
  }
});

onMounted(() => {
  if (isConfigured.value) {
    scrollToBottom();
  }
});
</script>

<template>
  <div class="flex-1 w-full h-full flex flex-col overflow-hidden">
    <!-- Setup Mode -->
    <DojoSetup
      v-if="!isConfigured"
      class="flex-1 animate-in fade-in zoom-in-95 duration-500"
    />

    <!-- Simulator Mode -->
    <div
      v-else
      class="max-w-5xl mx-auto w-full flex flex-col flex-1 animate-in fade-in slide-in-from-bottom-8 duration-1000 h-full p-4 md:p-6"
    >
      <!-- Header -->
      <header class="flex items-center justify-between mb-4 flex-shrink-0">
        <div class="flex flex-col gap-1">
          <h2
            class="text-xl md:text-2xl font-black flex items-center gap-2 text-[var(--text-primary)]"
          >
            <Shield class="text-purple-500 w-5 h-5 md:w-6 md:h-6" />
            <span>{{ currentConfig.name }}</span>
          </h2>
          <div
            class="flex items-center gap-2 text-xs md:text-sm text-slate-500"
          >
            <span
              v-if="currentConfig.scenarioId"
              class="px-1.5 py-0.5 rounded bg-purple-500/10 text-purple-400 font-bold uppercase text-[10px]"
              >剧本模式</span
            >
            <span
              v-else
              class="px-1.5 py-0.5 rounded bg-indigo-500/10 text-indigo-400 font-bold uppercase text-[10px]"
              >自由对战</span
            >
            <span class="truncate max-w-[200px] md:max-w-md">{{
              currentConfig.description
            }}</span>
          </div>
        </div>

        <div class="flex items-center gap-2">
          <button
            @click="resetDojo"
            class="p-2 rounded-lg hover:bg-white/10 text-slate-400 hover:text-white transition-colors"
            title="重置"
          >
            <RefreshCcw :size="18" />
          </button>
          <button
            @click="handleExit"
            class="p-2 rounded-lg hover:bg-risk-high/20 text-slate-400 hover:text-risk-high transition-colors"
            title="退出演练"
          >
            <X :size="18" />
          </button>
        </div>
      </header>

      <!-- Chat Hub -->
      <div
        class="flex-1 flex flex-col glass-card relative flex-shrink-0 overflow-hidden transition-all duration-1000"
        :class="stressClasses"
      >
        <!-- Dynamic Stress Background -->
        <div
          class="absolute inset-0 pointer-events-none transition-opacity duration-1000"
          :class="{
            'bg-gradient-to-b from-risk-high/10 to-transparent opacity-100':
              getStressLevel === 'high',
            'bg-gradient-to-b from-risk-mid/5 to-transparent opacity-100':
              getStressLevel === 'medium',
            'bg-gradient-to-b from-purple-500/5 to-transparent opacity-100':
              getStressLevel === 'low',
            'opacity-0': getStressLevel === 'normal',
          }"
        ></div>

        <!-- Messages Area -->
        <div
          ref="chatContainer"
          class="flex-1 overflow-y-auto p-4 md:p-6 lg:p-8 space-y-6 md:space-y-8 scroll-smooth overscroll-contain"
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
                  : 'bg-[var(--glass-input-bg)] border border-slate-200 dark:border-white/10 text-[var(--text-primary)] shadow-sm backdrop-blur-md',
              ]"
            >
              <!-- Avatar/Icon -->
              <div
                class="absolute -top-2 -right-2 w-5 h-5 md:w-6 md:h-6 rounded-full flex items-center justify-center text-[10px] font-black shadow-lg"
                :class="
                  msg.role === 'user'
                    ? 'bg-indigo-400 text-indigo-950'
                    : 'bg-risk-high text-white'
                "
              >
                <User v-if="msg.role === 'user'" :size="10" />
                <AlertTriangle v-else :size="10" />
              </div>

              <p class="leading-relaxed font-medium text-sm md:text-base">
                {{ msg.content }}
              </p>
            </div>

            <!-- Feedback Module (AI Assistant only) -->
            <div
              v-if="msg.feedback"
              class="w-full md:w-[85%] glass-card p-4 md:p-6 bg-[var(--glass-input-bg)] border-slate-200 dark:border-slate-800/50 animate-in zoom-in-95 duration-500"
            >
              <div
                class="flex items-center justify-between mb-3 md:mb-4 pb-3 md:pb-4 border-b border-white/5"
              >
                <div class="flex items-center gap-2">
                  <Zap class="text-amber-400" :size="16" />
                  <span
                    class="text-[10px] md:text-xs font-black uppercase text-slate-500 tracking-widest"
                    >即时反馈</span
                  >
                </div>
                <div
                  class="flex items-center gap-1 font-mono font-bold"
                  :class="getScoreColor(msg.feedback.score)"
                >
                  <Target :size="12" />
                  <span class="text-sm md:text-base">{{
                    msg.feedback.score
                  }}</span>
                </div>
              </div>

              <div class="space-y-3 md:space-y-4">
                <div>
                  <span
                    class="text-[10px] font-bold text-slate-600 uppercase mb-1 block"
                    >分析</span
                  >
                  <p class="text-sm text-slate-400 leading-relaxed">
                    {{ msg.feedback.analysis }}
                  </p>
                </div>
                <div class="p-3 bg-safe/5 rounded-lg border border-safe/10">
                  <span
                    class="text-[10px] font-bold text-safe uppercase mb-1 block"
                    >建议</span
                  >
                  <p class="text-sm text-safe/80 italic">
                    "{{ msg.feedback.suggestion }}"
                  </p>
                </div>
              </div>
            </div>
          </div>

          <!-- Typing Indicator -->
          <div
            v-if="isTyping"
            class="flex gap-2 p-3 bg-[var(--glass-input-bg)] backdrop-blur-md border border-slate-200 dark:border-transparent rounded-xl w-fit animate-pulse"
          >
            <div
              class="w-2 h-2 rounded-full bg-slate-300 dark:bg-slate-700"
            ></div>
            <div
              class="w-2 h-2 rounded-full bg-slate-400 dark:bg-slate-600"
            ></div>
            <div
              class="w-2 h-2 rounded-full bg-slate-300 dark:bg-slate-700"
            ></div>
          </div>
        </div>

        <!-- Input Bar - Fixed at bottom -->
        <div
          class="flex-shrink-0 p-3 md:p-6 bg-slate-900/80 border-t border-slate-700/50 backdrop-blur-xl transition-colors"
        >
          <!-- Error Display -->
          <div
            v-if="error"
            class="mb-3 p-3 bg-risk-high/10 border border-risk-high/20 rounded-lg flex items-center gap-2"
          >
            <AlertCircle :size="16" class="text-risk-high" />
            <span class="text-sm text-risk-high">{{ error }}</span>
          </div>
          <form
            @submit.prevent="handleSend"
            class="flex gap-2 md:gap-4 items-end"
          >
            <div class="flex-1">
              <BaseInput
                v-model="userInput"
                placeholder="输入你的回复..."
                :disabled="isTyping"
                class="bg-white/10 border-white/10 text-white placeholder-slate-400 focus:bg-white/15 focus:ring-purple-500/50"
              />
            </div>
            <BaseButton
              type="submit"
              :disabled="!userInput.trim() || isTyping"
              :loading="isTyping"
              variant="primary"
              class="h-[46px] shadow-lg shadow-purple-900/40"
              :icon="!isTyping ? Send : undefined"
            >
              {{ isTyping ? '' : '发送' }}
            </BaseButton>
          </form>
        </div>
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
