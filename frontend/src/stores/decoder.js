import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useDecoderStore = defineStore('decoder', () => {
  const history = ref(
    JSON.parse(localStorage.getItem('see_insight_history') || '[]')
  );
  const currentResult = ref(null);
  const isAnalyzing = ref(false);
  const error = ref(null);

  const syncToLocalStorage = () => {
    localStorage.setItem('see_insight_history', JSON.stringify(history.value));
  };

  const addToHistory = (result) => {
    const item = {
      id: Date.now(),
      content: result.originalContent,
      result: result,
      timestamp: new Date().toISOString(),
    };
    history.value.unshift(item);
    currentResult.value = result;
    syncToLocalStorage();
  };

  const setHistory = (newList) => {
    history.value = newList;
    syncToLocalStorage();
  };

  const clearHistory = () => {
    history.value = [];
    currentResult.value = null;
    syncToLocalStorage();
  };

  const clearResult = () => {
    currentResult.value = null;
  };

  const setAnalyzing = (value) => {
    isAnalyzing.value = value;
  };

  const setError = (err) => {
    error.value = err;
  };

  return {
    history,
    currentResult,
    isAnalyzing,
    error,
    addToHistory,
    setHistory,
    clearHistory,
    clearResult,
    setAnalyzing,
    setError,
  };
});
