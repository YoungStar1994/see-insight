const axios = require('axios');

class OpenRouterService {
    constructor() {
        this.apiKey = process.env.OPENROUTER_API_KEY;
        this.baseUrl = 'https://openrouter.ai/api/v1/chat/completions';
        this.defaultHeaders = {
            'Content-Type': 'application/json',
            'HTTP-Referer': 'https://github.com/jesse-yang/see-insight',
            'X-Title': 'See Insight (Backend)'
        };
    }

    async chatCompletion(messages, options = {}) {
        const { temperature = 1.0, maxTokens = 2000, model = 'deepseek/deepseek-chat', reasoning = false } = options;

        if (!this.apiKey) {
            throw new Error('API Key is not configured. Please set OPENROUTER_API_KEY in .env file');
        }

        const requestBody = {
            model,
            messages,
            temperature,
            max_tokens: maxTokens,
            response_format: { type: 'json_object' }
        };

        if (reasoning) {
            // DeepSeek specific parameter for reasoning
            requestBody.reasoning = { enabled: true };
        }

        try {
            const response = await axios.post(this.baseUrl, requestBody, {
                headers: {
                    ...this.defaultHeaders,
                    'Authorization': `Bearer ${this.apiKey}`
                },
                timeout: 30000
            });

            return response.data;
        } catch (error) {
            const errorMessage = error.response?.data?.error?.message || error.message;
            console.error('[OpenRouter] API Error:', errorMessage);
            throw new Error(`AI 服务请求失败: ${errorMessage}`);
        }
    }

    parseResponse(response) {
        try {
            const content = response.choices?.[0]?.message?.content;
            if (!content) {
                throw new Error('AI response is empty');
            }
            return JSON.parse(content);
        } catch (error) {
            console.error('[OpenRouter] Parse Error:', error.message);
            throw new Error('AI 响应解析失败，请重试');
        }
    }
}

module.exports = new OpenRouterService();
