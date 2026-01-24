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
  }
});
</script>

<template>
  <div 
    :class="cn(
      'glass-card rounded-2xl transition-all duration-300',
      !noPadding && 'p-6',
      hoverEffect && 'hover:scale-[1.01] hover:shadow-xl'
    )"
  >
    <slot></slot>
  </div>
</template>
