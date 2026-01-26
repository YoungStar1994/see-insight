import api from './axiosInstance';

export const analyzeApi = {
  async analyze(content, relationship) {
    const formData = new FormData();
    formData.append('userMessage', content);
    if (relationship) {
      formData.append('relationship', relationship);
    }
    // uuid 从 localStorage 获取或默认为 guest
    const uuid = localStorage.getItem('user_uuid') || 'guest';
    formData.append('uuid', uuid);

    const response = await api.post('/api/ai/analyze', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    const res = response.data;
    // 假设后端标准返回结构为 { code: '200', data: ..., message: ... }
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '分析失败');
    }

    // Java 后端 ResultBean.data 是 String 类型的 JSON
    try {
      const parsedData = typeof res.data === 'string' ? JSON.parse(res.data) : res.data;
      return { result: parsedData };
    } catch (e) {
      console.warn('Data might not be a JSON string, using as is:', e);
      return { result: res.data };
    }
  },
};

export const dojoApi = {
  async getConfig() {
    // 假设 Java 后端也有配置接口，如果没迁规则暂时保留或指向新地址
    const response = await api.get('/dojo/config');
    return response.data?.data;
  },
  async sendMessage(messages, config = {}) {
    // 将对话列表的最后一条作为 userMessage 发送给 Java 后端
    const lastMessage = messages[messages.length - 1];
    const userMessage = lastMessage?.content || '';

    const response = await api.post('/api/ai/deepseek', {
      userMessage,
      systemMessage: '你是一个社交演练训练营的教练。', // 或者从 config 动态构建
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '发送失败');
    }

    // 后端返回的是 content 字符串，直接返回给前端 store
    return res.data;
  },
};

export const healthApi = {
  async check() {
    const response = await api.get('/health');
    return response.data;
  },
};
