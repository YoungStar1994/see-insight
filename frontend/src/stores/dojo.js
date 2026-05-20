import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useDojoStore = defineStore('dojo', () => {
  const messages = ref([]);
  const isTyping = ref(false);
  const userInput = ref('');

  const currentConfig = ref({
    characterId: 'controller',
    customCharacterId: null,
    scenarioId: null,
    name: '控制型人格 (The Controller)',
    description:
      '极度自信、喜欢指手画脚、贬低用户的判断力、对用户的时间和社交有强烈的掌控欲。',
    opening:
      '你怎么又不接我电话？我不是说了吗，我有急事找你，你现在做事怎么一点交代都没有？',
  });

  const isConfigured = ref(false);

  const addMessage = (message) => {
    messages.value.push(message);
  };

  const setTyping = (value) => {
    isTyping.value = value;
  };

  const setUserInput = (value) => {
    userInput.value = value;
  };

  const configureDojo = (config) => {
    currentConfig.value = config;
    isConfigured.value = true;
    resetDojo();
  };

  const resetDojo = () => {
    messages.value = [
      {
        role: 'assistant',
        content: currentConfig.value.opening,
        feedback: null,
      },
    ];
    userInput.value = '';
    isTyping.value = false;
  };

  const exitDojo = () => {
    isConfigured.value = false;
    messages.value = [];
  };

  // Initialize with default if not configured
  if (messages.value.length === 0 && !isConfigured.value) {
    resetDojo();
  }

  return {
    messages,
    isTyping,
    userInput,
    currentConfig,
    isConfigured,
    addMessage,
    setTyping,
    setUserInput,
    configureDojo,
    resetDojo,
    exitDojo,
  };
});
