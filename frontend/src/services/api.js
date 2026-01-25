import api from './axiosInstance';

export const analyzeApi = {
  async analyze(content, relationship) {
    const response = await api.post('/analyze', { content, relationship });
    return response.data?.data;
  },
};

export const dojoApi = {
  async getConfig() {
    const response = await api.get('/dojo/config');
    return response.data?.data;
  },
  async sendMessage(messages, config = {}) {
    const response = await api.post('/dojo/chat', {
      messages,
      characterId: config.characterId,
      scenarioId: config.scenarioId,
    });
    return response.data?.data;
  },
};

export const healthApi = {
  async check() {
    const response = await api.get('/health');
    return response.data;
  },
};
