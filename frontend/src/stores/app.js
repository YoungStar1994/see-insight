import { defineStore } from 'pinia';
import { ref, watch } from 'vue';

export const useAppStore = defineStore('app', () => {
  const activeTab = ref(
    localStorage.getItem('see_insight_activeTab') || 'decoder'
  );

  watch(activeTab, (val) => {
    localStorage.setItem('see_insight_activeTab', val);
  });

  const setTab = (tab) => {
    activeTab.value = tab;
  };

  return { activeTab, setTab };
});

