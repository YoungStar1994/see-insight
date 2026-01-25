import { defineStore } from 'pinia';
import { ref, watch } from 'vue';

export const useAppStore = defineStore('app', () => {
  const activeTab = ref(
    localStorage.getItem('see_insight_activeTab') || 'decoder'
  );
  const theme = ref(localStorage.getItem('see_insight_theme') || 'system');

  watch(activeTab, (val) => {
    localStorage.setItem('see_insight_activeTab', val);
  });

  watch(theme, (val) => {
    localStorage.setItem('see_insight_theme', val);
    updateTheme(val);
  });

  const setTab = (tab) => {
    activeTab.value = tab;
  };

  const setTheme = (newTheme) => {
    theme.value = newTheme;
  };

  return { activeTab, setTab, theme, setTheme };
});

// Helper to apply theme
function updateTheme(preference) {
  const isDark =
    preference === 'dark' ||
    (preference === 'system' &&
      window.matchMedia('(prefers-color-scheme: dark)').matches);

  if (isDark) {
    document.documentElement.classList.add('dark');
  } else {
    document.documentElement.classList.remove('dark');
  }
}

// Initialize theme on load
updateTheme(localStorage.getItem('see_insight_theme') || 'system');

// Listen for system changes
window
  .matchMedia('(prefers-color-scheme: dark)')
  .addEventListener('change', (e) => {
    if (localStorage.getItem('see_insight_theme') === 'system') {
      if (e.matches) {
        document.documentElement.classList.add('dark');
      } else {
        document.documentElement.classList.remove('dark');
      }
    }
  });
