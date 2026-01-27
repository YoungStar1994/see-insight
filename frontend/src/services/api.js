import api from './axiosInstance';

export const analyzeApi = {
  async analyze(content, relationship) {
    // 使用新的 /insight/analyze 端点（JSON 格式）
    const response = await api.post('/insight/analyze', {
      content,
      relationship: relationship || '一般人际关系',
    });

    const res = response.data;
    // 后端标准返回结构为 { code: '200', data: { result: {...} }, message: ... }
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '分析失败');
    }

    // Java 后端现在返回 Object 类型的 data
    // data 结构为 { result: {...} }
    return res.data;
  },
};

export const dojoApi = {
  async getConfig() {
    // 使用新的 /insight/dojo/config 端点
    const response = await api.get('/insight/dojo/config');
    const res = response.data;

    if (res.code && res.code !== '200') {
      throw new Error(res.message || '获取配置失败');
    }

    return res.data;
  },

  async sendMessage(messages, config = {}) {
    const { characterId, scenarioId } = config;

    // 使用新的 /insight/dojo/chat 端点
    const response = await api.post('/insight/dojo/chat', {
      messages,
      characterId,
      scenarioId,
    });

    const res = response.data;
    if (res.code && res.code !== '200') {
      throw new Error(res.message || '发送失败');
    }

    // 返回包含 reply 和 feedback 的响应
    return res.data;
  },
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

