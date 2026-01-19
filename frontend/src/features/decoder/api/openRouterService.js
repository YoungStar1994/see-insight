/**
 * 现在的 API 服务。
 * 在前后端分离架构中，前端不再直接携带 API Key 访问 OpenRouter，
 * 而是通过本地后端代理访问，确保 Key 的安全性。
 */
export const analyzeDialogue = async (content) => {
    try {
        const response = await fetch('/api/analyze', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ content })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData?.details || errorData?.error || `请求失败: ${response.status}`);
        }

        const data = await response.json();
        return data.result;
    } catch (err) {
        console.error('Frontend API Error:', err);
        throw err;
    }
};
