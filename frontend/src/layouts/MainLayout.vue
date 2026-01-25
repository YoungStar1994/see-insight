<script setup>
import {
  Eye,
  Shield,
  LayoutDashboard,
  BrainCircuit,
  Settings,
} from 'lucide-vue-next';
import { ref, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useAppStore } from '@/stores/app';
import { useUserStore } from '@/stores/user';
import SettingsModal from '@/components/SettingsModal.vue';
import { User } from 'lucide-vue-next';

const router = useRouter();
const route = useRoute();
const appStore = useAppStore();
const userStore = useUserStore();

const isSettingsOpen = ref(false);

const navigation = [
  { id: 'decoder', name: '关系透镜', icon: BrainCircuit, path: '/decoder' },
  { id: 'dojo', name: '社交演练场', icon: Shield, path: '/dojo' },
  {
    id: 'dashboard',
    name: '趋势看板',
    icon: LayoutDashboard,
    path: '/dashboard',
  },
];

const activeTab = computed({
  get: () => appStore.activeTab,
  set: (val) => appStore.setTab(val),
});

// Sync activeTab with current route
watch(
  () => route.path,
  (newPath) => {
    // Extract tab id from path (e.g., '/decoder' -> 'decoder')
    // Handle root path '/' defaulting to 'decoder'
    const tabId = newPath.replace('/', '') || 'decoder';
    if (
      appStore.activeTab !== tabId &&
      navigation.some((n) => n.id === tabId)
    ) {
      appStore.setTab(tabId);
    }
  },
  { immediate: true }
);

const navigateTo = (path) => {
  // Navigation will trigger the watcher above to update the store
  router.push(path);
};
</script>

<template>
  <div
    class="min-h-screen flex text-slate-900 dark:text-slate-100 selection:bg-purple-500/30 transition-colors duration-300"
  >
    <!-- Desktop Sidebar -->
    <aside
      class="hidden md:flex flex-col w-72 glass-card m-4 border-slate-200 dark:border-white/5 fixed h-[calc(100vh-2rem)] z-40 transition-all duration-500 overflow-hidden"
    >
      <div class="p-8">
        <h1
          class="text-2xl font-black text-gradient tracking-tighter flex items-center gap-2 group cursor-default"
        >
          <div
            class="p-2 bg-gradient-to-br from-purple-600 to-indigo-600 rounded-lg shadow-lg shadow-purple-900/40 relative overflow-hidden"
          >
            <BrainCircuit class="text-white w-6 h-6 relative z-10" />
            <div
              class="absolute inset-0 bg-white/20 translate-y-full group-hover:translate-y-0 transition-transform duration-500"
            ></div>
          </div>
          洞察者
        </h1>
        <p
          class="text-[10px] text-slate-500 font-bold uppercase tracking-widest mt-2 ml-12"
        >
          Insight System
        </p>
      </div>

      <nav class="flex-1 px-4 space-y-3 mt-4">
        <button
          v-for="item in navigation"
          :key="item.id"
          @click="navigateTo(item.path)"
          :class="[
            'w-full flex items-center gap-4 px-4 py-3.5 rounded-2xl transition-all duration-500 group relative overflow-hidden',
            activeTab === item.id
              ? 'text-purple-900 dark:text-white shadow-xl bg-gradient-to-r from-purple-600/10 to-indigo-600/10 dark:from-purple-600/20 dark:to-indigo-600/20 shadow-purple-200/50 dark:shadow-purple-900/20'
              : 'text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-100 hover:bg-slate-100 dark:hover:bg-white/5',
          ]"
        >
          <!-- Active Indicator Backdrop -->
          <div
            v-if="activeTab === item.id"
            class="absolute left-0 top-0 bottom-0 w-1 bg-gradient-to-b from-purple-500 to-indigo-500"
          ></div>

          <component
            :is="item.icon"
            :size="22"
            :class="[
              'transition-all duration-500 z-10',
              activeTab === item.id
                ? 'text-purple-500 dark:text-purple-400 scale-110 drop-shadow-[0_0_8px_rgba(168,85,247,0.5)]'
                : 'group-hover:scale-110',
            ]"
          />
          <span class="font-semibold z-10 flex-1 text-left">{{
            item.name
          }}</span>

          <div
            v-if="activeTab === item.id"
            class="absolute inset-0 bg-gradient-to-r from-purple-600/10 to-transparent animate-pulse-slow"
          ></div>
        </button>
      </nav>

      <div class="p-6 mt-auto space-y-4">
        <!-- User Profile -->
        <button
          v-if="userStore.isAuthenticated"
          @click="navigateTo('/profile')"
          class="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-100 hover:bg-slate-100 dark:hover:bg-white/5 transition-all"
        >
          <div
            class="w-5 h-5 rounded-full bg-gradient-to-br from-purple-500 to-indigo-500 flex items-center justify-center text-[10px] text-white font-bold shadow-lg"
          >
            {{ userStore.user?.nickname?.[0]?.toUpperCase() || 'U' }}
          </div>
          <span class="font-medium text-sm truncate flex-1 text-left">{{
            userStore.user?.nickname || '用户'
          }}</span>
        </button>
        <button
          v-else
          @click="navigateTo('/login')"
          class="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-100 hover:bg-slate-100 dark:hover:bg-white/5 transition-all"
        >
          <User :size="20" />
          <span class="font-medium text-sm">登录 / 注册</span>
        </button>

        <button
          @click="isSettingsOpen = true"
          class="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-100 hover:bg-slate-100 dark:hover:bg-white/5 transition-all"
        >
          <Settings :size="20" />
          <span class="font-medium text-sm">设置</span>
        </button>

        <div
          class="p-4 rounded-xl border border-slate-200 dark:border-white/5 bg-slate-100 dark:bg-slate-900/30 text-[10px] text-slate-500 font-medium flex items-center justify-between"
        >
          <span>SECURE PROTOCOL</span>
          <div class="flex items-center gap-1">
            <div
              class="w-1.5 h-1.5 rounded-full bg-green-500 animate-pulse"
            ></div>
            <span>v2.1</span>
          </div>
        </div>
      </div>
    </aside>

    <!-- Mobile Header -->
    <header
      class="md:hidden fixed top-0 left-0 right-0 h-[calc(4rem+env(safe-area-inset-top,0px))] pt-[env(safe-area-inset-top,0px)] glass-card rounded-none border-t-0 border-x-0 z-50 flex items-center justify-between px-6 bg-white/70 dark:bg-slate-950/70 backdrop-blur-xl transition-all duration-300"
    >
      <div class="flex items-center gap-2.5">
        <div
          class="p-1.5 bg-gradient-to-br from-purple-500/20 to-indigo-500/20 rounded-lg"
        >
          <BrainCircuit
            class="text-purple-600 dark:text-purple-400"
            :size="20"
          />
        </div>
        <h1 class="text-lg font-black text-gradient tracking-tight">洞察者</h1>
      </div>
      <div class="flex items-center gap-2">
        <button
          @click="
            userStore.isAuthenticated
              ? navigateTo('/profile')
              : navigateTo('/login')
          "
          class="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-white/5 text-slate-600 dark:text-slate-300 active:scale-95 transition-all"
        >
          <User :size="20" />
        </button>
        <button
          @click="isSettingsOpen = true"
          class="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-white/5 text-slate-600 dark:text-slate-300 active:scale-95 transition-all"
        >
          <Settings :size="20" />
        </button>
      </div>
    </header>

    <!-- Main Content -->
    <main
      class="flex-1 flex flex-col md:ml-80 min-h-screen p-4 md:p-8 mt-[calc(6rem+env(safe-area-inset-top,0px))] md:mt-4 pb-[calc(7rem+env(safe-area-inset-bottom,0px))] md:pb-8 transition-all duration-700"
    >
      <div class="max-w-7xl mx-auto w-full">
        <slot></slot>
      </div>
    </main>

    <!-- Mobile Bottom Nav -->
    <nav
      class="md:hidden fixed bottom-[calc(1.5rem+env(safe-area-inset-bottom,0px))] left-6 right-6 h-20 glass-card rounded-[2.5rem] flex items-center justify-around px-2 z-50 border-white/20 dark:border-white/10 shadow-2xl"
    >
      <button
        v-for="item in navigation"
        :key="item.id"
        @click="navigateTo(item.path)"
        :class="[
          'flex flex-col items-center gap-1.5 p-3 rounded-2xl transition-all duration-500 active:scale-90',
          activeTab === item.id
            ? 'text-purple-600 dark:text-purple-400 bg-purple-500/10 dark:bg-purple-500/20'
            : 'text-slate-500 hover:text-slate-700 dark:hover:text-slate-300',
        ]"
      >
        <component
          :is="item.icon"
          :size="24"
          :class="
            activeTab === item.id
              ? 'drop-shadow-[0_0_8px_rgba(168,85,247,0.4)]'
              : ''
          "
        />
        <span class="text-[10px] font-bold uppercase tracking-tighter">{{
          item.name
        }}</span>
      </button>
    </nav>

    <!-- Mobile Menu Overlay Removed -->

    <SettingsModal :isOpen="isSettingsOpen" @close="isSettingsOpen = false" />
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-out forwards;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
</style>
