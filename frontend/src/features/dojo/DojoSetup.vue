<script setup>
import { ref, onMounted, computed } from 'vue';
import { dojoApi } from '@/services/api';
import { useDojoStore } from '@/stores/dojo';
import {
  Users,
  BookOpen,
  History as HistoryIcon,
  Loader2,
  Play,
  Sword,
  Target,
  AlertTriangle,
  RefreshCcw,
} from 'lucide-vue-next';
import { useUserStore } from '@/stores/user';
import BaseButton from '@/components/ui/BaseButton.vue';

const dojoStore = useDojoStore();
const userStore = useUserStore();

const loading = ref(true);
const error = ref(null);
const configData = ref({ characters: {}, scenarios: {}, history: {} });
const selectedTab = ref('characters'); // 'characters' | 'scenarios' | 'history'
const selectedId = ref('controller');

const loadConfig = async () => {
  loading.value = true;
  error.value = null;
  try {
    const data = await dojoApi.getConfig();
    let historyMap = {};
    if (userStore.isAuthenticated) {
      try {
        const hData = await historyApi.getDojoHistoryList(1, 20);
        if (hData && hData.list) {
          hData.list.forEach(item => {
            historyMap[item.id] = {
              ...item,
              name: `演练记录: ${new Date(item.createdAt).toLocaleString('zh-CN')}`,
              description: `得分: ${item.feedbackScore || '未完成'} | 对手: ${item.characterId || item.scenarioId || '未知'}`
            };
          });
        }
      } catch (e) {
        console.warn('获取历史记录失败', e);
      }
    }

    if (data && (data.characters || data.scenarios)) {
      configData.value = { ...data, history: historyMap };
      // Auto-select first item if current selection is not in the list
      if (
        !configData.value.characters[selectedId.value] &&
        !configData.value.scenarios[selectedId.value] &&
        !configData.value.history[selectedId.value]
      ) {
        const firstId =
          Object.keys(data.characters)[0] || Object.keys(data.scenarios)[0];
        if (firstId) selectedId.value = firstId;
      }
    } else {
      throw new Error('获取到的配置数据为空');
    }
  } catch (err) {
    console.error('Failed to load dojo config:', err);
    error.value = err.message || '无法连接到服务器，请检查网络设置';
  } finally {
    loading.value = false;
  }
};

onMounted(loadConfig);

const currentSelection = computed(() => {
  if (selectedTab.value === 'characters') {
    return configData.value.characters[selectedId.value];
  }
  return configData.value.scenarios[selectedId.value];
});

const handleStart = () => {
  if (!currentSelection.value) return;

  if (selectedTab.value === 'history') {
    // 处理历史记录还原
    try {
      const messages = JSON.parse(currentSelection.value.messages || '[]');
      dojoStore.configureDojo({
        characterId: currentSelection.value.characterId,
        scenarioId: currentSelection.value.scenarioId,
        name: currentSelection.value.name,
        opening: messages.length > 0 ? messages[0].content : '',
        description: '回放演练历史...',
      });
      // 覆盖消息历史
      setTimeout(() => {
        dojoStore.messages = messages;
      }, 50);
    } catch (e) {
      console.error(e);
    }
    return;
  }

  const config = {
    characterId: selectedTab.value === 'characters' ? selectedId.value : null,
    scenarioId: selectedTab.value === 'scenarios' ? selectedId.value : null,
    name: currentSelection.value.name,
    opening: currentSelection.value.opening,
    description: currentSelection.value.description,
  };

  dojoStore.configureDojo(config);
};

const selectItem = (id) => {
  selectedId.value = id;
};
</script>

<template>
  <div class="w-full max-w-4xl mx-auto p-4 md:p-8 flex flex-col items-center">
    <!-- Header -->
    <div
      class="text-center mb-8 md:mb-12 animate-in slide-in-from-bottom-4 duration-700"
    >
      <h1 class="text-3xl md:text-5xl font-black mb-4 text-gradient">
        演练场深度化
      </h1>
      <p
        class="text-slate-500 dark:text-slate-400 text-lg md:text-xl max-w-2xl mx-auto"
      >
        选择你的对手或剧本，在真实的压力下打磨社交直觉。
      </p>
    </div>

    <div
      v-if="loading"
      class="flex flex-col items-center gap-4 text-slate-500 my-12"
    >
      <Loader2 class="animate-spin w-8 h-8 md:w-10 md:h-10 text-purple-500" />
      <span class="text-sm font-bold tracking-widest uppercase"
        >正在加载配置...</span
      >
    </div>

    <div
      v-else-if="error"
      class="flex flex-col items-center gap-6 my-12 animate-in fade-in zoom-in-95"
    >
      <div
        class="p-6 bg-red-500/10 border border-red-500/20 rounded-2xl flex flex-col items-center gap-3 max-w-md text-center"
      >
        <AlertTriangle class="w-10 h-10 text-red-500" />
        <p class="text-red-400 font-medium">{{ error }}</p>
        <p class="text-xs text-slate-500">
          Android 模拟器可能需要使用特定的服务器地址 (如 10.0.2.2)
          才能访问宿主机后端。
        </p>
      </div>
      <BaseButton @click="loadConfig" variant="outline" :icon="RefreshCcw">
        重试加载
      </BaseButton>
    </div>

    <div
      v-else
      class="w-full grid grid-cols-1 lg:grid-cols-12 gap-6 md:gap-8 animate-in fade-in duration-700 delay-150"
    >
      <!-- Left: Selection Panel -->
      <div class="lg:col-span-5 flex flex-col gap-6">
        <!-- Tabs -->
        <div
          class="flex p-1 bg-slate-100 dark:bg-slate-800/50 backdrop-blur-md rounded-xl border border-slate-200 dark:border-white/10"
        >
          <button
            v-for="tab in ['characters', 'scenarios', 'history']"
            :key="tab"
            @click="
              selectedTab = tab;
              selectedId = Object.keys(configData?.[tab] || {})[0];
            "
            class="flex-1 flex items-center justify-center gap-2 py-3 rounded-lg text-sm font-bold transition-all"
            :class="
              selectedTab === tab
                ? 'bg-gradient-to-br from-purple-600 to-indigo-600 text-white shadow-lg shadow-purple-900/20'
                : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white hover:bg-slate-200 dark:hover:bg-white/10'
            "
          >
            <Users v-if="tab === 'characters'" :size="16" />
            <BookOpen v-else-if="tab === 'scenarios'" :size="16" />
            <HistoryIcon v-else :size="16" />
            {{ tab === 'characters' ? '性格对手' : tab === 'scenarios' ? '剧本挑战' : '历史回溯' }}
          </button>
        </div>

        <!-- List -->
        <div
          class="flex flex-col gap-3 h-[300px] lg:h-[500px] overflow-y-auto pr-2 custom-scrollbar overscroll-contain"
        >
          <button
            v-for="(item, key) in configData?.[selectedTab] || {}"
            :key="key"
            @click="selectItem(key)"
            class="group text-left p-4 rounded-xl border transition-all duration-300 relative shrink-0 w-full backdrop-blur-sm"
            :class="
              selectedId === key
                ? 'bg-purple-600/10 border-purple-500/50 ring-1 ring-purple-500/50 dark:bg-purple-600/20'
                : 'bg-white dark:bg-slate-800/40 border-slate-200 dark:border-white/10 hover:bg-slate-50 dark:hover:bg-slate-700/50 hover:border-purple-300/50 dark:hover:border-white/20'
            "
          >
            <div class="flex items-center justify-between mb-1">
              <span
                class="font-bold text-base md:text-lg"
                :class="
                  selectedId === key
                    ? 'text-purple-600 dark:text-purple-300'
                    : 'text-slate-700 dark:text-slate-200 group-hover:text-slate-900 dark:group-hover:text-white'
                "
              >
                {{ item.name }}
              </span>
              <span
                v-if="item.difficulty"
                class="text-[10px] font-black uppercase px-2 py-0.5 rounded bg-risk-high text-white"
              >
                {{ item.difficulty }}
              </span>
            </div>
            <p
              class="text-xs md:text-sm text-slate-500 dark:text-slate-400 group-hover:text-slate-600 dark:group-hover:text-slate-300 line-clamp-2"
            >
              {{ item.description }}
            </p>
          </button>
        </div>
      </div>

      <!-- Right: Preview Panel -->
      <div class="lg:col-span-7">
        <div
          class="h-full glass-card p-6 md:p-8 flex flex-col relative overflow-hidden group"
        >
          <!-- Decorative BG -->
          <div
            class="absolute -top-20 -right-20 w-60 h-60 bg-purple-500/10 blur-[80px] rounded-full group-hover:bg-indigo-500/10 transition-colors duration-1000"
          ></div>

          <div
            v-if="currentSelection"
            class="relative z-10 flex-1 flex flex-col"
          >
            <div class="mb-6">
              <span
                class="text-xs font-black text-purple-500 dark:text-purple-400 uppercase tracking-widest mb-2 block"
              >
                {{ selectedTab === 'characters' ? '当前对手' : selectedTab === 'scenarios' ? '当前剧本' : '演练回访' }}
              </span>
              <h2
                class="text-2xl md:text-4xl font-black text-[var(--text-primary)] mb-4"
              >
                {{ currentSelection.name }}
              </h2>
              <p
                class="text-slate-600 dark:text-slate-300 text-base md:text-lg leading-relaxed mb-6"
              >
                {{ currentSelection.description }}
              </p>

              <!-- Traits Tags -->
              <div
                v-if="currentSelection.traits"
                class="flex flex-wrap gap-2 mb-6"
              >
                <span
                  v-for="trait in currentSelection.traits"
                  :key="trait"
                  class="px-3 py-1 rounded-full bg-slate-100 dark:bg-white/5 border border-slate-200 dark:border-white/10 text-xs text-slate-600 dark:text-slate-300"
                >
                  # {{ trait }}
                </span>
              </div>
            </div>

            <!-- Simulation Preview -->
            <div
              class="mt-auto bg-slate-50 dark:bg-black/40 rounded-xl p-4 md:p-6 border border-slate-200 dark:border-white/5 backdrop-blur-sm"
            >
              <div
                class="flex items-center gap-2 mb-3 text-xs font-bold text-slate-500 uppercase"
              >
                <AlertTriangle :size="12" class="text-risk-high" />
                <span>开场白预览</span>
              </div>
              <p
                class="text-slate-700 dark:text-white/90 italic font-medium leading-relaxed"
              >
                "{{ currentSelection.opening }}"
              </p>
            </div>

            <!-- Start Action -->
            <div
              class="mt-8 pt-6 border-t border-slate-200 dark:border-white/10 flex justify-end"
            >
              <BaseButton
                @click="handleStart"
                variant="primary"
                size="lg"
                class="shadow-lg shadow-purple-900/40 transform hover:scale-105"
                :icon="Play"
              >
                <span>{{ selectedTab === 'history' ? '查看回放' : '开始演练' }}</span>
              </BaseButton>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}
</style>
