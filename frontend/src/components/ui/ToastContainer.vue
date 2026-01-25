<script setup>
import { useToast } from '@/composables/useToast';
import {
  X,
  CheckCircle,
  AlertCircle,
  Info,
  AlertTriangle,
} from 'lucide-vue-next';

const { toasts, removeToast } = useToast();

const getIcon = (type) => {
  switch (type) {
    case 'success':
      return CheckCircle;
    case 'error':
      return AlertCircle;
    case 'warning':
      return AlertTriangle;
    default:
      return Info;
  }
};

const getClasses = (type) => {
  const base =
    'flex items-center gap-3 px-4 py-3 rounded-xl shadow-lg border backdrop-blur-md transition-all duration-300 transform translate-y-0 opacity-100';
  const styles = {
    success:
      'bg-green-50 dark:bg-green-900/30 border-green-200 dark:border-green-800 text-green-800 dark:text-green-200',
    error:
      'bg-red-50 dark:bg-red-900/30 border-red-200 dark:border-red-800 text-red-800 dark:text-red-200',
    warning:
      'bg-orange-50 dark:bg-orange-900/30 border-orange-200 dark:border-orange-800 text-orange-800 dark:text-orange-200',
    info: 'bg-blue-50 dark:bg-blue-900/30 border-blue-200 dark:border-blue-800 text-blue-800 dark:text-blue-200',
  };
  return `${base} ${styles[type] || styles.info}`;
};
</script>

<template>
  <div
    class="fixed top-4 right-4 z-[9999] flex flex-col gap-2 w-full max-w-sm pointer-events-none pr-4 sm:pr-0"
  >
    <TransitionGroup
      enter-active-class="transition duration-300 ease-out"
      enter-from-class="transform translate-x-full opacity-0"
      enter-to-class="transform translate-x-0 opacity-100"
      leave-active-class="transition duration-200 ease-in"
      leave-from-class="transform translate-x-0 opacity-100"
      leave-to-class="transform translate-x-full opacity-0"
    >
      <div
        v-for="toast in toasts"
        :key="toast.id"
        :class="getClasses(toast.type)"
        class="pointer-events-auto cursor-pointer"
        @click="removeToast(toast.id)"
      >
        <component :is="getIcon(toast.type)" :size="20" class="shrink-0" />
        <p class="text-sm font-medium flex-1">{{ toast.message }}</p>
        <button
          @click.stop="removeToast(toast.id)"
          class="text-current opacity-60 hover:opacity-100 transition-opacity"
        >
          <X :size="16" />
        </button>
      </div>
    </TransitionGroup>
  </div>
</template>
