<script setup>
import { ref } from 'vue';
import { Shield, Sparkles } from 'lucide-vue-next';

// 简化的 Mock 版本，用于占位
</script>

<template>
  <div class="max-w-4xl mx-auto w-full h-full flex flex-col items-center justify-center gap-6 text-center py-20 animate-in fade-in zoom-in duration-700">
    <div class="relative">
      <div class="absolute inset-0 bg-blue-500/20 blur-3xl rounded-full"></div>
      <Shield :size="120" class="text-blue-500 relative" />
    </div>
    <h2 class="text-4xl font-bold text-white flex items-center gap-3">
      社交演练场 <Sparkles class="text-yellow-400 w-8 h-8" />
    </h2>
    <p class="text-xl text-slate-400 max-w-md">
      Vue 版本正在紧急重构中... 下个小版本将支持 AI 驱动的 1:1 对话演练功能。
    </p>
    <div class="flex gap-4">
      <div class="px-6 py-3 glass-card text-blue-400 font-medium tracking-wider uppercase text-sm">
        Coming Soon
      </div>
    </div>
  </div>
</template>
