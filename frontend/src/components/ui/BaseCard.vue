<script setup>
import { cn } from '@/utils/cn';

const props = defineProps({
  noPadding: {
    type: Boolean,
    default: false,
  },
  hoverEffect: {
    type: Boolean,
    default: false,
  },
});
</script>

<template>
  <div
    :class="
      cn(
        'glass-card transition-all duration-300',
        !noPadding && 'p-6',
        hoverEffect && 'interactive',
        $attrs.class
      )
    "
  >
    <slot></slot>
  </div>
</template>
