<script setup>
import { Eye, Shield, LayoutDashboard, Menu, X } from 'lucide-vue-next';
import { ref } from 'vue';

defineProps({
  activeTab: String
});

defineEmits(['update:activeTab']);

const isMobileMenuOpen = ref(false);

const navigation = [
  { id: 'decoder', name: '关系透镜', icon: Eye },
  { id: 'dojo', name: '社交演练场', icon: Shield },
  { id: 'dashboard', name: '数据看板', icon: LayoutDashboard },
];
</script>

<template>
  <div class="min-h-screen flex text-slate-200">
    <!-- Desktop Sidebar -->
    <aside class="hidden md:flex flex-col w-64 glass-card m-4 border-r-0 fixed h-[calc(100vh-2rem)]">
      <div class="p-6">
        <h1 class="text-2xl font-bold text-gradient tracking-tight flex items-center gap-2">
          <Eye class="text-blue-400" />
          See Insight
        </h1>
      </div>
      
      <nav class="flex-1 px-4 space-y-2 mt-4">
        <button
          v-for="item in navigation"
          :key="item.id"
          @click="$emit('update:activeTab', item.id)"
          :class="[
            'w-full flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-300 group',
            activeTab === item.id 
              ? 'bg-blue-600/20 text-blue-400 shadow-[0_0_20px_rgba(37,99,235,0.15)]' 
              : 'hover:bg-white/5 text-slate-400 hover:text-slate-200'
          ]"
        >
          <component :is="item.icon" :size="20" :class="activeTab === item.id ? 'animate-pulse' : 'group-hover:scale-110 transition-transform'" />
          <span class="font-medium">{{ item.name }}</span>
        </button>
      </nav>

      <div class="p-4 mt-auto">
        <div class="p-4 glass-card bg-white/5 text-xs text-slate-500 text-center">
          v2.0.0-vue Beta
        </div>
      </div>
    </aside>

    <!-- Mobile Header -->
    <header class="md:hidden fixed top-0 left-0 right-0 h-16 glass-card rounded-none border-t-0 border-x-0 z-50 flex items-center justify-between px-6">
      <h1 class="text-xl font-bold text-gradient">See Insight</h1>
      <button @click="isMobileMenuOpen = !isMobileMenuOpen" class="p-2 text-slate-400">
        <Menu v-if="!isMobileMenuOpen" />
        <X v-else />
      </button>
    </header>

    <!-- Main Content -->
    <main class="flex-1 flex flex-col md:ml-72 min-h-screen p-4 md:p-8 mt-16 md:mt-0 transition-all duration-500">
      <slot></slot>
    </main>

    <!-- Mobile Bottom Nav -->
    <nav class="md:hidden fixed bottom-4 left-4 right-4 h-16 glass-card flex items-center justify-around px-2 z-50">
      <button
        v-for="item in navigation"
        :key="item.id"
        @click="$emit('update:activeTab', item.id)"
        :class="[
          'flex flex-col items-center gap-1 p-2 rounded-lg transition-colors',
          activeTab === item.id ? 'text-blue-400' : 'text-slate-500'
        ]"
      >
        <component :is="item.icon" :size="20" />
        <span class="text-[10px] font-medium">{{ item.name }}</span>
      </button>
    </nav>
  </div>
</template>
