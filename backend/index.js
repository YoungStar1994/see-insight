require('dotenv').config({ path: '../.env' });
const express = require('express');
const cors = require('cors');
const axios = require('axios');
const helmet = require('helmet');
const morgan = require('morgan');

const app = express();
const PORT = process.env.PORT || 3001;

// 安全与基础中间件
app.use(helmet());
app.use(morgan('dev'));
app.use(cors());
app.use(express.json());

// 路由：对话分析
app.post('/api/analyze', async (req, res) => {
    const { content } = req.body;

    if (!content) {
        return res.status(400).json({ error: '内容不能为空' });
    }

    const apiKey = process.env.VITE_OPENROUTER_API_KEY;

    if (!apiKey) {
        console.error('SERVER_ERROR: API Key is missing');
        return res.status(500).json({ error: '后端未配置 API Key' });
    }

    try {
        const response = await axios.post('https://openrouter.ai/api/v1/chat/completions', {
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
        }, {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${apiKey}`,
                'HTTP-Referer': 'https://github.com/jesse-yang/see-insight',
                'X-Title': 'See Insight (Backend)'
            }
        });

        const analysis = response.data.choices[0].message.content;
        res.json({ result: analysis });
    } catch (err) {
        console.error('AI Analysis Error:', err.response?.data || err.message);
        res.status(err.response?.status || 500).json({
            error: 'AI 分析请求失败',
            details: err.response?.data?.error?.message || err.message
        });
    }
});

// 健康检查
app.get('/health', (req, res) => {
    res.json({ status: 'ok', time: new Date().toISOString() });
});

app.listen(PORT, () => {
    console.log(`Backend server is running on http://localhost:${PORT}`);
});
