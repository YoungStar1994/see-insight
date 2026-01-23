const API_BASE = import.meta.env.VITE_API_BASE_URL || '/insight';

const handleResponse = async (response) => {
  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: '请求失败' }));
    throw new Error(error.error?.message || error.error || '请求失败');
  }
  const json = await response.json();
  // 统一解包 data 字段
  return json.data;
};

export const analyzeApi = {
  async analyze(content) {
    const response = await fetch(`${API_BASE}/analyze`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content })
    });
    return handleResponse(response);
  }
};

export const dojoApi = {
  async sendMessage(messages) {
    const response = await fetch(`${API_BASE}/dojo/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ messages })
    });
    return handleResponse(response);
  }
};

export const healthApi = {
  async check() {
    const response = await fetch(`${API_BASE}/health`);
    return handleResponse(response);
  }
};
