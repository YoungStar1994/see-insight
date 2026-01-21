import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useDojoStore = defineStore('dojo', () => {
  const messages = ref([
    {
      role: 'assistant',
      content: '你怎么又不接我电话？我不是说了吗，我有急事找你，你现在做事怎么一点交代都没有？',
      feedback: null
    }
  ]);
  const isTyping = ref(false);
  const userInput = ref('');

  const addMessage = (message) => {
    messages.value.push(message);
  };

  const setTyping = (value) => {
    isTyping.value = value;
  };

  const setUserInput = (value) => {
    userInput.value = value;
  };

  const clearMessages = () => {
    messages.value = [
      {
        role: 'assistant',
        content: '你怎么又不接我电话？我不是说了吗，我有急事找你，你现在做事怎么一点交代都没有？',
        feedback: null
      }
    ];
    userInput.value = '';
  };

  const resetDojo = () => {
    clearMessages();
    isTyping.value = false;
  };

  return {
    messages,
    isTyping,
    userInput,
    addMessage,
    setTyping,
    setUserInput,
    clearMessages,
    resetDojo
  };
});
