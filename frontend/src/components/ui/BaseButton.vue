<script setup>
import { computed } from 'vue';
import { Loader2 } from 'lucide-vue-next';
import { cn } from '@/utils/cn';

const props = defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: (value) =>
      ['primary', 'secondary', 'ghost', 'outline', 'danger'].includes(value),
  },
  size: {
    type: String,
    default: 'md',
    validator: (value) => ['sm', 'md', 'lg'].includes(value),
  },
  loading: {
    type: Boolean,
    default: false,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  block: {
    type: Boolean,
    default: false,
  },
  to: {
    type: [String, Object],
    default: null,
  },
  icon: {
    type: [Object, Function],
    default: null,
  },
  as: {
    type: [String, Object],
    default: 'button',
  },
});

const baseClasses =
  'inline-flex items-center justify-center rounded-xl font-medium transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed active-shrink';

const variantClasses = {
  primary:
    'bg-gradient-to-r from-purple-600 to-indigo-600 text-white hover:from-purple-700 hover:to-indigo-700 shadow-lg hover:shadow-purple-500/30 focus:ring-purple-500 border border-transparent hover-scale',
  secondary:
    'glass-button text-slate-900 dark:text-white border border-slate-200 dark:border-white/10 focus:ring-slate-500 hover:bg-white/60 dark:hover:bg-white/20',
  ghost:
    'bg-transparent text-slate-500 hover:text-slate-900 dark:text-slate-400 dark:hover:text-white hover:bg-slate-100 dark:hover:bg-white/5 focus:ring-slate-500',
  outline:
    'bg-transparent border border-slate-200 dark:border-white/20 text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-white/5 focus:ring-purple-500',
  danger:
    'bg-red-500 text-white hover:bg-red-600 shadow-lg hover:shadow-red-500/30 focus:ring-red-500 border border-transparent hover-scale',
};

const sizeClasses = {
  sm: 'px-3 py-1.5 text-xs',
  md: 'px-4 py-3 text-sm',
  lg: 'px-6 py-4 text-base',
};

const classes = computed(() => {
  return cn(
    baseClasses,
    variantClasses[props.variant],
    sizeClasses[props.size],
    props.block ? 'w-full' : '',
    props.loading ? 'cursor-wait' : ''
  );
});

const componentType = computed(() => {
  if (props.to) return 'router-link';
  return props.as;
});
</script>

<template>
  <component
    :is="componentType"
    :to="to"
    :class="classes"
    :disabled="disabled || loading"
    v-bind="$attrs"
  >
    <Loader2
      v-if="loading"
      class="animate-spin mr-2"
      :size="size === 'sm' ? 14 : 18"
    />
    <component
      :is="icon"
      v-else-if="icon"
      class="mr-2"
      :size="size === 'sm' ? 16 : 20"
    />
    <slot></slot>
  </component>
</template>
