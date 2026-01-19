export const analyzeDialogue = async (content, apiKey) => {
    if (!apiKey) {
        throw new Error('API Key is missing. Please check your .env file.');
    }

    try {
        const response = await fetch('https://openrouter.ai/api/v1/chat/completions', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${apiKey}`,
                'HTTP-Referer': 'https://github.com/jesse-yang/see-insight',
                'X-Title': 'See Insight'
            },
            body: JSON.stringify({
                model: 'deepseek/deepseek-chat',
                messages: [
                    {
                        role: 'system',
                        content: `你是一个顶级的社交洞察专家和心理分析师。你的任务是分析用户提供的对话片段，并提供深刻的见解。
            你的分析必须包含以下部分：
            1. **核心动机**：对方说话背后的真实心理动机。
            2. **权力动态**：对话双方谁处于主导地位，这种平衡是如何维持或被打破的。
            3. **潜台词解码**：将关键语句翻译成“大白话”。
            4. **神回复建议**：提供3个不同风格的回应方案（幽默、稳重、反击）。
            
            请始终使用简体中文回答，并使用清晰的 Markdown 格式。`
                    },
                    {
                        role: 'user', content: content
                    }
                ],
                temperature: 0.7,
                max_tokens: 1500
            })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData?.error?.message || `API Request failed with status ${response.status}`);
        }

        const data = await response.json();
        return data.choices[0].message.content;
    } catch (err) {
        console.error('AI Analysis Error:', err);
        throw err;
    }
};
