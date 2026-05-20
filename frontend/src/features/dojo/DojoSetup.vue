<script setup>
import { computed, onMounted, ref } from 'vue';
import {
  BookOpen,
  History as HistoryIcon,
  Loader2,
  Play,
  Plus,
  RefreshCcw,
  Target,
  Users,
  AlertTriangle,
} from 'lucide-vue-next';
import { dojoApi, historyApi } from '@/services/api';
import { useDojoStore } from '@/stores/dojo';
import { useUserStore } from '@/stores/user';
import BaseButton from '@/components/ui/BaseButton.vue';
import CustomRoleModal from './CustomRoleModal.vue';
import CustomScenarioModal from './CustomScenarioModal.vue';

const dojoStore = useDojoStore();
const userStore = useUserStore();

const loading = ref(true);
const error = ref(null);
const actionMessage = ref('');
const actionError = ref('');
const configData = ref({
  characters: {},
  scenarios: {},
  history: {},
  customRoles: [],
  customScenarios: [],
});
const selectedTab = ref('characters');
const selectedId = ref('controller');
const isRoleModalOpen = ref(false);
const isScenarioModalOpen = ref(false);
const isSavingRole = ref(false);
const isSavingScenario = ref(false);

const canCreateCustomContent = computed(() => userStore.isAuthenticated);

const tabOptions = [
  { id: 'characters', label: '性格对手', icon: Users },
  { id: 'scenarios', label: '剧本挑战', icon: BookOpen },
  { id: 'history', label: '历史回溯', icon: HistoryIcon },
];

const getFirstId = (tab, source = configData.value) =>
  Object.keys(source?.[tab] || {})[0] || '';

const buildHistoryMap = async () => {
  if (!userStore.isAuthenticated) {
    return {};
  }

  try {
    const historyData = await historyApi.getDojoHistoryList(1, 20);
    const historyMap = {};

    if (historyData?.list) {
      historyData.list.forEach((item) => {
        historyMap[item.id] = {
          ...item,
          name: `演练记录 · ${new Date(item.createdAt).toLocaleString('zh-CN')}`,
          description: `得分：${item.feedbackScore || '未完成'} ｜ 对手：${item.customCharacterId || item.characterId || item.scenarioId || '未知'}`,
          opening: '继续回放这段互动，观察当时的判断与回应节奏。',
        };
      });
    }

    return historyMap;
  } catch (historyError) {
    console.warn('获取历史记录失败', historyError);
    return {};
  }
};

const applyPreferredSelection = (nextConfig, preferredSelection) => {
  if (
    preferredSelection?.tab &&
    preferredSelection?.id &&
    nextConfig?.[preferredSelection.tab]?.[preferredSelection.id]
  ) {
    selectedTab.value = preferredSelection.tab;
    selectedId.value = preferredSelection.id;
    return true;
  }

  return false;
};

const syncSelection = (nextConfig) => {
  if (nextConfig?.[selectedTab.value]?.[selectedId.value]) {
    return;
  }

  const firstAvailableTab = ['characters', 'scenarios', 'history'].find((tab) =>
    getFirstId(tab, nextConfig)
  );

  selectedTab.value = firstAvailableTab || 'characters';
  selectedId.value = getFirstId(selectedTab.value, nextConfig);
};

const loadConfig = async (preferredSelection = null) => {
  loading.value = true;
  error.value = null;

  try {
    const [config, historyMap] = await Promise.all([
      dojoApi.getConfig(),
      buildHistoryMap(),
    ]);

    const nextConfig = {
      characters: config?.characters || {},
      scenarios: config?.scenarios || {},
      history: historyMap,
      customRoles: config?.customRoles || [],
      customScenarios: config?.customScenarios || [],
    };

    configData.value = nextConfig;

    if (!applyPreferredSelection(nextConfig, preferredSelection)) {
      syncSelection(nextConfig);
    }
  } catch (loadError) {
    console.error('Failed to load dojo config:', loadError);
    error.value = loadError.message || '无法连接到服务器，请检查网络设置';
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadConfig();
});

const currentSelection = computed(() => {
  if (selectedTab.value === 'history') {
    return configData.value.history[selectedId.value];
  }

  return configData.value[selectedTab.value]?.[selectedId.value] || null;
});

const activeCollectionCount = computed(
  () => Object.keys(configData.value?.[selectedTab.value] || {}).length
);

const currentMeta = computed(() => {
  if (!currentSelection.value) {
    return [];
  }

  if (selectedTab.value === 'characters') {
    return [
      currentSelection.value.behaviorStyle
        ? `行为风格 · ${currentSelection.value.behaviorStyle}`
        : null,
      currentSelection.value.difficulty
        ? `压力等级 · ${currentSelection.value.difficulty}`
        : null,
      currentSelection.value.custom ? '自定义角色' : '系统角色',
    ].filter(Boolean);
  }

  if (selectedTab.value === 'scenarios') {
    return [
      currentSelection.value.objective
        ? `目标 · ${currentSelection.value.objective}`
        : null,
      currentSelection.value.custom ? '自定义剧本' : '系统剧本',
      currentSelection.value.difficulty
        ? `难度 · ${currentSelection.value.difficulty}`
        : null,
    ].filter(Boolean);
  }

  return ['历史记录回放'];
});

const selectTab = (tab) => {
  selectedTab.value = tab;
  selectedId.value = getFirstId(tab);
};

const selectItem = (id) => {
  selectedId.value = id;
};

const handleStart = () => {
  if (!currentSelection.value) {
    return;
  }

  actionMessage.value = '';
  actionError.value = '';

  if (selectedTab.value === 'history') {
    try {
      const messages = JSON.parse(currentSelection.value.messages || '[]');
      dojoStore.configureDojo({
        characterId:
          currentSelection.value.customCharacterId ||
          currentSelection.value.characterId,
        customCharacterId: currentSelection.value.customCharacterId || null,
        scenarioId: currentSelection.value.scenarioId,
        name: currentSelection.value.name,
        opening:
          messages.length > 0 ? messages[0].content : '继续演练这段历史互动。',
        description: '回放演练历史，复盘自己的节奏和判断。',
      });

      setTimeout(() => {
        dojoStore.messages = messages;
      }, 50);
    } catch (historyError) {
      console.error(historyError);
      actionError.value = '历史记录解析失败，无法回放。';
    }
    return;
  }

  dojoStore.configureDojo({
    characterId: selectedTab.value === 'characters' ? selectedId.value : null,
    customCharacterId:
      selectedTab.value === 'characters' && currentSelection.value.custom
        ? selectedId.value
        : null,
    scenarioId: selectedTab.value === 'scenarios' ? selectedId.value : null,
    name: currentSelection.value.name,
    opening: currentSelection.value.opening,
    description: currentSelection.value.description,
  });
};

const handleCreateRole = async (payload) => {
  actionMessage.value = '';
  actionError.value = '';
  isSavingRole.value = true;

  try {
    const result = await dojoApi.createCustomRole(payload);
    isRoleModalOpen.value = false;
    actionMessage.value = '自定义角色已加入对手列表，可以直接开始演练。';
    await loadConfig({ tab: 'characters', id: result?.id || result?.role?.id });
  } catch (requestError) {
    actionError.value = requestError.message || '创建自定义角色失败';
  } finally {
    isSavingRole.value = false;
  }
};

const handleCreateScenario = async (payload) => {
  actionMessage.value = '';
  actionError.value = '';
  isSavingScenario.value = true;

  try {
    const result = await dojoApi.createCustomScenario(payload);
    isScenarioModalOpen.value = false;
    actionMessage.value = '自定义剧本已写入挑战列表，随时可以开练。';
    await loadConfig({
      tab: 'scenarios',
      id: result?.id || result?.scenario?.id,
    });
  } catch (requestError) {
    actionError.value = requestError.message || '创建自定义剧本失败';
  } finally {
    isSavingScenario.value = false;
  }
};
</script>

<template>
  <div class="w-full max-w-5xl mx-auto p-4 md:p-8 flex flex-col items-center">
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
          Android 模拟器可能需要使用特定的服务器地址（如 10.0.2.2）
          才能访问宿主机后端。
        </p>
      </div>
      <BaseButton @click="loadConfig" variant="outline" :icon="RefreshCcw">
        重试加载
      </BaseButton>
    </div>

    <div
      v-else
      class="w-full space-y-6 animate-in fade-in duration-700 delay-150"
    >
      <div class="grid grid-cols-1 xl:grid-cols-12 gap-6 md:gap-8">
        <div class="xl:col-span-5 flex flex-col gap-6">
          <div
            class="rounded-[28px] border border-white/10 bg-slate-950/70 backdrop-blur-2xl p-5 shadow-[0_24px_80px_rgba(15,23,42,0.45)] overflow-hidden relative"
          >
            <div
              class="absolute inset-0 bg-[radial-gradient(circle_at_top_left,rgba(168,85,247,0.18),transparent_42%),radial-gradient(circle_at_bottom_right,rgba(99,102,241,0.16),transparent_36%)]"
            ></div>
            <div class="relative z-10 space-y-5">
              <div class="flex items-start justify-between gap-4">
                <div>
                  <p
                    class="text-[11px] uppercase tracking-[0.3em] text-purple-300/70 font-black mb-2"
                  >
                    Forge your pressure test
                  </p>
                  <h2 class="text-white text-xl font-black">
                    打造专属演练对象
                  </h2>
                </div>
                <div
                  class="w-11 h-11 rounded-2xl bg-white/8 border border-white/10 flex items-center justify-center text-purple-300"
                >
                  <Target :size="18" />
                </div>
              </div>

              <p class="text-sm leading-6 text-slate-300/80">
                把现实里最难处理的人和情境，直接写进你的压力训练池。
              </p>

              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <button
                  type="button"
                  class="group rounded-2xl border border-white/10 bg-white/5 px-4 py-4 text-left transition-all duration-300 hover:border-purple-400/40 hover:bg-white/10 disabled:cursor-not-allowed disabled:opacity-55"
                  :disabled="!canCreateCustomContent"
                  @click="isRoleModalOpen = true"
                >
                  <div class="flex items-center gap-3 mb-3">
                    <div
                      class="w-10 h-10 rounded-2xl bg-purple-500/15 text-purple-300 flex items-center justify-center border border-purple-400/20"
                    >
                      <Users :size="18" />
                    </div>
                    <div>
                      <p class="text-white font-bold">创建自定义角色</p>
                      <p class="text-xs text-slate-400">写入你的专属对手画像</p>
                    </div>
                  </div>
                  <span
                    class="text-xs font-bold uppercase tracking-[0.22em] text-purple-200/70 group-hover:text-purple-100"
                  >
                    New role
                  </span>
                </button>

                <button
                  type="button"
                  class="group rounded-2xl border border-white/10 bg-white/5 px-4 py-4 text-left transition-all duration-300 hover:border-indigo-400/40 hover:bg-white/10 disabled:cursor-not-allowed disabled:opacity-55"
                  :disabled="!canCreateCustomContent"
                  @click="isScenarioModalOpen = true"
                >
                  <div class="flex items-center gap-3 mb-3">
                    <div
                      class="w-10 h-10 rounded-2xl bg-indigo-500/15 text-indigo-300 flex items-center justify-center border border-indigo-400/20"
                    >
                      <BookOpen :size="18" />
                    </div>
                    <div>
                      <p class="text-white font-bold">创建自定义剧本</p>
                      <p class="text-xs text-slate-400">保存你真正想练的场景</p>
                    </div>
                  </div>
                  <span
                    class="text-xs font-bold uppercase tracking-[0.22em] text-indigo-200/70 group-hover:text-indigo-100"
                  >
                    New scenario
                  </span>
                </button>
              </div>

              <p class="text-xs text-slate-400 flex items-center gap-2">
                <Plus :size="14" class="text-purple-300" />
                {{
                  canCreateCustomContent
                    ? `已收纳 ${configData.customRoles.length} 个自定义角色、${configData.customScenarios.length} 个自定义剧本。`
                    : '登录后可保存自定义角色与剧本到你的专属训练库。'
                }}
              </p>
            </div>
          </div>

          <div
            class="flex p-1 bg-slate-100 dark:bg-slate-800/50 backdrop-blur-md rounded-xl border border-slate-200 dark:border-white/10"
          >
            <button
              v-for="tab in tabOptions"
              :key="tab.id"
              type="button"
              class="flex-1 flex items-center justify-center gap-2 py-3 rounded-lg text-sm font-bold transition-all"
              :class="
                selectedTab === tab.id
                  ? 'bg-gradient-to-br from-purple-600 to-indigo-600 text-white shadow-lg shadow-purple-900/20'
                  : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white hover:bg-slate-200 dark:hover:bg-white/10'
              "
              @click="selectTab(tab.id)"
            >
              <component :is="tab.icon" :size="16" />
              {{ tab.label }}
            </button>
          </div>

          <div class="flex items-center justify-between px-1">
            <div>
              <p
                class="text-xs uppercase tracking-[0.22em] text-slate-500 dark:text-slate-400 font-black"
              >
                当前池子
              </p>
              <p class="text-sm text-slate-600 dark:text-slate-300 mt-1">
                共 {{ activeCollectionCount }} 项可选内容
              </p>
            </div>
            <button
              type="button"
              class="text-xs font-bold uppercase tracking-[0.18em] text-purple-400 hover:text-purple-300 transition-colors"
              @click="loadConfig({ tab: selectedTab, id: selectedId })"
            >
              刷新列表
            </button>
          </div>

          <div
            class="flex flex-col gap-3 h-[320px] lg:h-[520px] overflow-y-auto pr-2 custom-scrollbar overscroll-contain"
          >
            <button
              v-for="(item, key) in configData?.[selectedTab] || {}"
              :key="key"
              type="button"
              class="group text-left p-4 rounded-2xl border transition-all duration-300 relative shrink-0 w-full backdrop-blur-sm"
              :class="
                selectedId === key
                  ? 'bg-purple-600/10 border-purple-500/50 ring-1 ring-purple-500/50 dark:bg-purple-600/20 shadow-[0_16px_40px_rgba(109,40,217,0.16)]'
                  : 'bg-white dark:bg-slate-800/40 border-slate-200 dark:border-white/10 hover:bg-slate-50 dark:hover:bg-slate-700/50 hover:border-purple-300/50 dark:hover:border-white/20'
              "
              @click="selectItem(key)"
            >
              <div class="flex items-start justify-between gap-3 mb-2">
                <div>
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
                </div>

                <div class="flex flex-wrap items-center justify-end gap-2">
                  <span
                    v-if="item.custom"
                    class="text-[10px] font-black uppercase px-2.5 py-1 rounded-full bg-white/10 border border-white/10 text-purple-200"
                  >
                    自定义
                  </span>
                  <span
                    v-if="item.difficulty"
                    class="text-[10px] font-black uppercase px-2.5 py-1 rounded-full bg-risk-high text-white"
                  >
                    {{ item.difficulty }}
                  </span>
                </div>
              </div>

              <p
                class="text-xs md:text-sm text-slate-500 dark:text-slate-400 group-hover:text-slate-600 dark:group-hover:text-slate-300 line-clamp-2"
              >
                {{ item.description }}
              </p>
            </button>

            <div
              v-if="activeCollectionCount === 0"
              class="rounded-2xl border border-dashed border-white/10 bg-slate-900/40 px-5 py-8 text-center text-slate-400"
            >
              当前分类还没有内容。
            </div>
          </div>
        </div>

        <div class="xl:col-span-7">
          <div
            class="h-full glass-card p-6 md:p-8 flex flex-col relative overflow-hidden group min-h-[480px]"
          >
            <div
              class="absolute -top-20 -right-20 w-60 h-60 bg-purple-500/10 blur-[80px] rounded-full group-hover:bg-indigo-500/10 transition-colors duration-1000"
            ></div>

            <template v-if="currentSelection">
              <div class="relative z-10 flex-1 flex flex-col">
                <div class="mb-6 space-y-5">
                  <div class="flex flex-wrap items-center gap-2">
                    <span
                      class="text-xs font-black text-purple-500 dark:text-purple-400 uppercase tracking-widest"
                    >
                      {{
                        selectedTab === 'characters'
                          ? '当前对手'
                          : selectedTab === 'scenarios'
                            ? '当前剧本'
                            : '演练回访'
                      }}
                    </span>
                    <span
                      v-for="meta in currentMeta"
                      :key="meta"
                      class="px-3 py-1 rounded-full bg-slate-100 dark:bg-white/5 border border-slate-200 dark:border-white/10 text-[11px] text-slate-600 dark:text-slate-300"
                    >
                      {{ meta }}
                    </span>
                  </div>

                  <div>
                    <h2
                      class="text-2xl md:text-4xl font-black text-[var(--text-primary)] mb-4"
                    >
                      {{ currentSelection.name }}
                    </h2>
                    <p
                      class="text-slate-600 dark:text-slate-300 text-base md:text-lg leading-relaxed"
                    >
                      {{ currentSelection.description }}
                    </p>
                  </div>

                  <div
                    v-if="currentSelection.traits?.length"
                    class="flex flex-wrap gap-2"
                  >
                    <span
                      v-for="trait in currentSelection.traits"
                      :key="trait"
                      class="px-3 py-1 rounded-full bg-slate-100 dark:bg-white/5 border border-slate-200 dark:border-white/10 text-xs text-slate-600 dark:text-slate-300"
                    >
                      # {{ trait }}
                    </span>
                  </div>

                  <div
                    v-if="
                      selectedTab === 'scenarios' &&
                      currentSelection.possibleReactions
                    "
                    class="grid grid-cols-1 md:grid-cols-2 gap-4"
                  >
                    <div
                      class="rounded-2xl border border-white/10 bg-slate-950/40 p-4"
                    >
                      <p
                        class="text-[11px] uppercase tracking-[0.22em] text-slate-400 font-black mb-2"
                      >
                        目标设定
                      </p>
                      <p class="text-sm leading-6 text-slate-200">
                        {{
                          currentSelection.objective || '稳住局势并拿回主动权。'
                        }}
                      </p>
                    </div>
                    <div
                      class="rounded-2xl border border-white/10 bg-slate-950/40 p-4"
                    >
                      <p
                        class="text-[11px] uppercase tracking-[0.22em] text-slate-400 font-black mb-2"
                      >
                        对方反应
                      </p>
                      <p class="text-sm leading-6 text-slate-200">
                        {{ currentSelection.possibleReactions }}
                      </p>
                    </div>
                  </div>
                </div>

                <div
                  class="mt-auto bg-slate-50 dark:bg-black/40 rounded-2xl p-4 md:p-6 border border-slate-200 dark:border-white/5 backdrop-blur-sm"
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
                    “{{ currentSelection.opening }}”
                  </p>
                </div>

                <div
                  v-if="actionMessage || actionError"
                  class="mt-6 rounded-2xl border px-4 py-3 text-sm"
                  :class="
                    actionError
                      ? 'border-red-500/25 bg-red-500/10 text-red-200'
                      : 'border-emerald-400/20 bg-emerald-500/10 text-emerald-200'
                  "
                >
                  {{ actionError || actionMessage }}
                </div>

                <div
                  class="mt-8 pt-6 border-t border-slate-200 dark:border-white/10 flex justify-end"
                >
                  <BaseButton
                    variant="primary"
                    size="lg"
                    class="shadow-lg shadow-purple-900/40 transform hover:scale-105"
                    :icon="Play"
                    :disabled="!currentSelection"
                    @click="handleStart"
                  >
                    <span>{{
                      selectedTab === 'history' ? '查看回放' : '开始演练'
                    }}</span>
                  </BaseButton>
                </div>
              </div>
            </template>

            <div
              v-else
              class="relative z-10 h-full flex flex-col items-center justify-center text-center text-slate-400 gap-3"
            >
              <Target class="text-purple-400" :size="24" />
              <p class="text-lg font-bold text-slate-200">
                这里还没有可预览内容
              </p>
              <p class="max-w-md text-sm leading-6">
                试着切换分类，或创建一个新的自定义角色 /
                剧本，把真正棘手的局面收进演练场。
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <CustomRoleModal
      :is-open="isRoleModalOpen"
      :loading="isSavingRole"
      @close="isRoleModalOpen = false"
      @submit="handleCreateRole"
    />
    <CustomScenarioModal
      :is-open="isScenarioModalOpen"
      :loading="isSavingScenario"
      @close="isScenarioModalOpen = false"
      @submit="handleCreateScenario"
    />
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
  background: rgba(255, 255, 255, 0.12);
  border-radius: 4px;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.24);
}
</style>
