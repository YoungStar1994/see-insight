import api from './axiosInstance';

export const analyzeApi = {
  async analyze(content) {
    const response = await api.post('/analyze', { content });
    // Backend standard response: { data: { ... } } or { ... }
    // Our old code expected keys directly or inside data.
    // The previous handleResponse did: return json.data
    // So we should return response.data.data assuming backend follows formatSuccessResponse({ ... })
    // If backend returns { data: { result: ... } }, then we return { result: ... }
    return response.data.data;
  }
};

export const dojoApi = {
  async sendMessage(messages) {
    const response = await api.post('/dojo/chat', { messages });
    return response.data.data;
  }
};

export const healthApi = {
  async check() {
    const response = await api.get('/health');
    return response.data;
  }
};
