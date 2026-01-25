<script setup>
import { computed } from 'vue';
import { cn } from '@/utils/cn';

const modelValue = defineModel();

const props = defineProps({
  label: {
    type: String,
    default: '',
  },
  type: {
    type: String,
    default: 'text',
  },
  placeholder: {
    type: String,
    default: '',
  },
  error: {
    type: String,
    default: '',
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  id: {
    type: String,
    default: () => `input-${Math.random().toString(36).substr(2, 9)}`,
  },
  icon: {
    type: [Object, Function],
    default: null,
  },
});
</script>

<template>
  <div class="w-full">
    <label
      v-if="label"
      :for="id"
      class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5"
    >
      {{ label }}
    </label>
    <div class="relative rounded-lg shadow-sm">
      <div
        v-if="icon"
        class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400"
      >
        <component :is="icon" :size="18" />
      </div>
      <input
        :id="id"
        v-model="modelValue"
        :type="type"
        :disabled="disabled"
        :placeholder="placeholder"
        :class="
          cn(
            'appearance-none relative block w-full px-4 py-3 border border-slate-200 dark:border-white/10 placeholder-slate-400 dark:placeholder-slate-500 text-slate-900 dark:text-white bg-white/50 dark:bg-white/5 backdrop-blur-md rounded-xl focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-purple-500 sm:text-sm transition-all duration-200 shadow-inner dark:shadow-none',
            icon ? 'pl-10' : '',
            error
              ? 'border-red-500 focus:ring-red-500 focus:border-red-500'
              : '',
            disabled
              ? 'opacity-50 cursor-not-allowed bg-slate-100 dark:bg-white/5'
              : ''
          )
        "
        v-bind="$attrs"
      />
    </div>
    <p
      v-if="error"
      class="mt-1 text-xs text-red-500 animate-in slide-in-from-top-1"
    >
      {{ error }}
    </p>
  </div>
</template>
