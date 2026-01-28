<script setup>
import { X } from 'lucide-vue-next';
import { useAppStore } from '@/stores/app';

const props = defineProps({
  isOpen: Boolean,
});

const emit = defineEmits(['close']);

const appStore = useAppStore();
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
      class="relative w-full max-w-md bg-white border border-slate-200 backdrop-blur-xl rounded-2xl p-6 shadow-2xl animate-scale-in"
    >
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-bold">设置</h2>
        <button
          @click="emit('close')"
          class="p-2 rounded-full hover:bg-slate-200 text-slate-500 transition-colors"
        >
          <X :size="20" />
        </button>
      </div>

      <div class="space-y-6">
        <div class="text-slate-500 text-sm italic">
          暂无更多设置项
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
