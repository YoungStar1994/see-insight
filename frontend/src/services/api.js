import api from './axiosInstance';

export const analyzeApi = {
  async analyze(content) {
    const response = await api.post('/analyze', { content });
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
