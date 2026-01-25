<script setup>
import { X, Moon, Sun, Monitor } from 'lucide-vue-next';
import { useAppStore } from '@/stores/app';
import { storeToRefs } from 'pinia';

const props = defineProps({
  isOpen: Boolean,
});

const emit = defineEmits(['close']);

const appStore = useAppStore();
const { theme } = storeToRefs(appStore);

const themes = [
  { id: 'light', name: '浅色模式', icon: Sun },
  { id: 'dark', name: '深色模式', icon: Moon },
  { id: 'system', name: '跟随系统', icon: Monitor },
];
</script>

<template>
  <div
    v-if="isOpen"
    class="fixed inset-0 z-50 flex items-center justify-center p-4"
  >
    <!-- Backdrop -->
    <div
      class="absolute inset-0 bg-slate-950/60 backdrop-blur-sm"
      @click="emit('close')"
    ></div>

    <!-- Modal Content -->
    <div
      class="relative w-full max-w-md bg-white dark:bg-slate-900/80 border border-slate-200 dark:border-white/10 backdrop-blur-xl rounded-2xl p-6 shadow-2xl animate-scale-in"
    >
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-bold">设置</h2>
        <button
          @click="emit('close')"
          class="p-2 rounded-full hover:bg-slate-200 dark:hover:bg-white/10 text-slate-500 dark:text-slate-400 transition-colors"
        >
          <X :size="20" />
        </button>
      </div>

      <div class="space-y-6">
        <div>
          <h3
            class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3"
          >
            外观
          </h3>
          <div class="grid grid-cols-3 gap-3">
            <button
              v-for="t in themes"
              :key="t.id"
              @click="theme = t.id"
              :class="[
                'flex flex-col items-center gap-2 p-3 rounded-xl border transition-all duration-200',
                theme === t.id
                  ? 'bg-purple-50 border-purple-500/50 text-purple-600 dark:bg-purple-500/20 dark:border-purple-500/50 dark:text-purple-300'
                  : 'bg-slate-50 border-slate-200 text-slate-600 hover:bg-slate-100 dark:bg-slate-800/50 dark:border-white/5 dark:text-slate-400 dark:hover:bg-white/5',
              ]"
            >
              <component :is="t.icon" :size="20" />
              <span class="text-xs font-medium">{{ t.name }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-scale-in {
  animation: scaleIn 0.2s ease-out forwards;
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}
</style>
