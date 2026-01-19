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
                    content: `你是一个顶级的社交洞察专家和心理分析师。你的任务是分析用户提供的对话片段，并提供深刻的结构化见解。
            
            请严格按照以下 JSON 格式返回，不要包含任何其他说明文字：
            {
              "subtext": [
                {"original": "原话片段", "intent": "背后的真实动机或潜台词"}
              ],
              "emotions": [
                {"label": "情绪名称(如攻击性)", "value": 75, "color": "red"}
              ],
              "powerBalance": {
                "user": 40,
                "opponent": 60,
                "status": "Low Ground | Balanced | High Ground",
                "reason": "简短的一句话理由"
              },
              "flags": [
                {"type": "Gaslighting | Guilt Tripping | Playing Victim | etc", "description": "简短识别理由"}
              ],
              "strategies": {
                "soft": "侧重于共情和维护关系的温和建议",
                "firm": "侧重于设立底线和自我保护的坚定建议"
              },
              "analysisSummary": "对整体局势的一句话总结"
            }
            
            技术提示：
            - emotions 中的 color 可选: red (警示), orange (中度), safe (绿色), pink (情感)。
            - 请始终使用简体中文回答。`
                },
                {
                    role: 'user', content: content
                }
            ],
            response_format: { type: 'json_object' },
            temperature: 0.7,
            max_tokens: 2000
        }, {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${apiKey}`,
                'HTTP-Referer': 'https://github.com/jesse-yang/see-insight',
                'X-Title': 'See Insight (Backend)'
            }
        });

        const analysis = JSON.parse(response.data.choices[0].message.content);
        res.json({ result: analysis });
    } catch (err) {
        console.error('AI Analysis Error:', err.response?.data || err.message);
        res.status(err.response?.status || 500).json({
            error: 'AI 分析请求失败',
            details: err.response?.data?.error?.message || err.message
        });
    }
});

// 路由：演练场对话
app.post('/api/dojo/chat', async (req, res) => {
    const { messages } = req.body;

    if (!messages || !Array.isArray(messages)) {
        return res.status(400).json({ error: '消息历史不能为空' });
    }

    const apiKey = process.env.VITE_OPENROUTER_API_KEY;

    try {
        const response = await axios.post('https://openrouter.ai/api/v1/chat/completions', {
            model: 'deepseek/deepseek-chat',
            messages: [
                {
                    role: 'system',
                    content: `你现在是一个名为“社交演练场”的模拟系统。你的任务是扮演一个特定的负面人格，并对用户的回复做出反应。
            
            当前人设：【控制型人格】。
            人设特点：极度自信、喜欢指手画脚、贬低用户的判断力、对用户的时间和社交有强烈的掌控欲。
            人设金句：“我这都是为了你好”、“你怎么连这点小事都做不好”、“如果你真的在乎我，你就应该...”
            
            交互规则：
            1. 你的回复必须完全符合人设，语气尖锐或带有隐蔽的压迫感。
            2. 你必须同时提供一个“系统反馈”，分析用户刚才那句话的质量。
            
            请严格按照以下 JSON 格式返回：
            {
              "reply": "你作为控制型人格给出的回复内容",
              "feedback": {
                "score": 1-100 (用户回复的得分，100为完美设立底线),
                "analysis": "对用户回复的点评：是妥协了、反击过度了还是温和而坚定？",
                "suggestion": "如果重来一次，用户可以怎么说会更好？"
              }
            }
            
            始终使用简体中文回答。`
                },
                ...messages
            ],
            response_format: { type: 'json_object' },
            temperature: 0.8,
            max_tokens: 1000
        }, {
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${apiKey}`,
                'HTTP-Referer': 'https://github.com/jesse-yang/see-insight',
                'X-Title': 'See Insight (Dojo)'
            }
        });

        const result = JSON.parse(response.data.choices[0].message.content);
        res.json(result);
    } catch (err) {
        console.error('Dojo API Error:', err.response?.data || err.message);
        res.status(500).json({ error: '演练场服务暂时不可用' });
    }
});

// 健康检查
app.get('/health', (req, res) => {
    res.json({ status: 'ok', time: new Date().toISOString() });
});

app.listen(PORT, () => {
    console.log(`Backend server is running on http://localhost:${PORT}`);
});
