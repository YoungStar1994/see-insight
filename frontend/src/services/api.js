import api from './axiosInstance';

export const analyzeApi = {
  async analyze(content, relationship) {
    // 修正路径冗余
    const response = await api.post('/insight/analyze', {
      content,
      relationship: relationship || '一般人际关系',
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '分析失败');
    }

    return res.data;
  },
};

export const dojoApi = {
  async getConfig() {
    const response = await api.get('/insight/dojo/config');
    const res = response.data;

    if (res.code && res.code !== '200') {
      throw new Error(res.message || '获取配置失败');
    }

    return res.data;
  },

  async sendMessage(messages, config = {}) {
    const { characterId, scenarioId } = config;

    const response = await api.post('/insight/dojo/chat', {
      messages,
      characterId,
      scenarioId,
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '发送失败');
    }

    return res.data;
  },
};

export const aiApi = {
  /**
   * 智能分析接口 (支持图片+文字)
   * 后端接口: /api/ai/analyze (MultipartForm)
   */
  async analyze(files, uuid, userMessage) {
    const formData = new FormData();
    if (files && files.length > 0) {
      for (let i = 0; i < files.length; i++) {
        formData.append('files', files[i]);
      }
    }
    formData.append('uuid', uuid);
    formData.append('userMessage', userMessage);

    const response = await api.post('/api/ai/analyze', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || 'AI 分析失败');
    }
    return res.data;
  },

  /**
   * DeepSeek 直接对话接口
   */
  async deepseek(userMessage, systemMessage) {
    const response = await api.post('/api/ai/deepseek', {
      userMessage,
      systemMessage
    });
    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || 'DeepSeek 调用失败');
    }
    return res.data;
  },

  /**
   * 多模态图片分析接口 (直接处理图片文件)
   * 后端接口: /api/ai/analyze-multimodal
   */
  async analyzeImage(file, relationship) {
    const formData = new FormData();
    formData.append('file', file);
    if (relationship) {
      formData.append('relationship', relationship);
    }

    const response = await api.post('/api/ai/analyze-multimodal', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '图片分析失败');
    }
    return res.data;
  },

  /**
   * 语音分析接口 (语音识别 + 深度分析)
   * 后端接口: /api/ai/analyze-audio
   */
  async analyzeAudio(file, relationship) {
    const formData = new FormData();
    formData.append('file', file);
    if (relationship) {
      formData.append('relationship', relationship);
    }

    const response = await api.post('/api/ai/analyze-audio', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '语音分析失败');
    }
    return res.data;
  }
};

export const healthApi = {
  async check() {
    const response = await api.get('/insight/health');
    const res = response.data;

    if (res.code && res.code !== '200') {
      throw new Error(res.message || '健康检查失败');
    }

    return res.data;
  },
};



export const historyApi = {
  /**
   * 保存分析历史记录
   * @param {Object} historyData - 历史记录数据
   * @returns {Promise<Object>}
   */
  async saveAnalysisHistory(historyData) {
    const response = await api.post('/insight/history/save', historyData);
    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '保存历史记录失败');
    }
    return res.data;
  },

  /**
   * 获取分析历史记录列表
   * @param {number} page - 页码，默认1
   * @param {number} size - 每页大小，默认10
   * @returns {Promise<Object>}
   */
  async getHistoryList(page = 1, size = 10) {
    const response = await api.get('/insight/history/list', {
      params: { page, size }
    });
    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '获取历史记录失败');
    }
    return res.data;
  },

  /**
   * 保存演练场对话历史
   * @param {Object} conversationData - 对话数据
   * @returns {Promise<Object>}
   */
  async saveDojoHistory(conversationData) {
    const response = await api.post('/insight/dojo/history/save', conversationData);
    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '保存对话历史失败');
    }
    return res.data;
  },

  /**
   * 获取演练场对话历史记录列表
   * @param {number} page - 页码，默认1
   * @param {number} size - 每页大小，默认10
   * @returns {Promise<Object>}
   */
  async getDojoHistoryList(page = 1, size = 10) {
    const response = await api.get('/insight/dojo/history/list', {
      params: { page, size }
    });
    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '获取演练场历史记录失败');
    }
    return res.data;
  }
};

