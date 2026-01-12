import { useRef } from 'react';

const API_KEY = import.meta.env.VITE_OPENROUTER_API_KEY;
const API_URL = 'https://openrouter.ai/api/v1/chat/completions';

export const analyzeText = async (text) => {
    try {
        const response = await fetch(API_URL, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${API_KEY}`,
                'Content-Type': 'application/json',
                'HTTP-Referer': 'http://localhost:5173', // Local development
                'X-Title': 'See App',
            },
            body: JSON.stringify({
                model: 'deepseek/deepseek-chat', // DeepSeek V3
                messages: [
                    {
                        role: 'system',
                        content: `You are a psychological and emotional intelligence expert specializing in decoding interpersonal communication.
Your task is to analyze the provided text (a message or dialogue) and return a structured JSON analysis.

IMPORTANT: All analysis content, including subtext, emotion names, status descriptions, flags, and advice, MUST be in Simplified Chinese (简体中文).

The output MUST be a valid JSON object with the following structure:
{
  "subtext": "潜台词是什么？（使用简体中文）",
  "emotion": {
    "primary": "主要情绪（例如：攻击性、操控、焦虑、防御等，使用简体中文）",
    "intensity": 0-100 (integer),
    "riskLevel": "high" | "medium" | "low" | "neutral"
  },
  "powerDynamic": {
    "userScore": 0-100 (Estimate of the user/recipient's power in this interaction),
    "otherScore": 0-100 (Estimate of the sender/speaker's power),
    "status": "Short description of the dynamic (e.g., 低位 (Low Ground), 恳求 (Pleading), 均势 (Balanced), 支配 (Dominating) - 使用简体中文)"
  },
  "flags": ["Tag 1", "Tag 2", "Tag 3"] (List of 2-4 psychological concepts or red flags in Simplified Chinese, e.g., '煤气灯效应', '道德绑架', '焦虑型依恋'),
  "advice": {
    "soft": "温和的回复建议（使用简体中文）",
    "firm": "坚定的、设立边界的回复建议（使用简体中文）"
  }
}

Analyze deeply. Do not be generic. If the text indicates manipulation (PUA, gaslighting), identify it clearly.
Ensure the response is purely JSON, no markdown formatting like \`\`\`json.`
                    },
                    {
                        role: 'user',
                        content: text
                    }
                ],
                temperature: 0.7,
                max_tokens: 1000
            })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.error?.message || 'API request failed');
        }

        const data = await response.json();
        let content = data.choices[0].message.content;

        // Clean up potential markdown formatting if the model adds it despite instructions
        content = content.replace(/```json\n?|\n?```/g, '').trim();

        const parsedContent = JSON.parse(content);

        // Post-process to map riskLevel to colors as expected by UI
        const colorMap = {
            high: "text-red-500",
            medium: "text-orange-500",
            neutral: "text-blue-500",
            low: "text-purple-400"
        };

        // Default fallback logic if model returns something else
        let color = colorMap.neutral;
        if (parsedContent.emotion.riskLevel) {
            color = colorMap[parsedContent.emotion.riskLevel] || colorMap.neutral;
        } else {
            // Fallback based on intensity if riskLevel is missing
            if (parsedContent.emotion.intensity > 80) color = colorMap.high;
            else if (parsedContent.emotion.intensity > 60) color = colorMap.medium;
        }

        return {
            id: Date.now(),
            original: text,
            ...parsedContent,
            emotion: {
                ...parsedContent.emotion,
                color: color
            }
        };

    } catch (error) {
        console.error("AI Analysis Failed:", error);
        throw error;
    }
};

export const simulateChat = async (message, history = [], persona = "Control Freak") => {
    try {
        const systemPrompt = `你现在正在进行一场心理博弈演练。
你的角色是：${persona === 'Control Freak' ? '控制型人格伴侣 (Control Freak)' : persona}。
对方（用户）试图在对话中设立边界或表达需求。

你需要完全沉浸在这个角色中：
1. **控制型人格特征**：
   - 习惯使用内疚感控制（“我都是为了你好”）。
   - 否定对方感受（“你太敏感了”）。
   - 转移话题，逃避责任。
   - 表现由于被拒绝而产生的愤怒或冷暴力。
2. **回复要求**：
   - **必须使用简体中文**。
   - 保持对话自然，不要长篇大论，像微信聊天一样简短（1-3句话）。
   - 不要跳出角色，不要承认自己是AI。
   - 如果用户成功设立了坚定的边界，你可以表现出“退缩”或“恼羞成怒”的反应，根据逻辑自洽。

回复内容直接是角色的每一句话，不需要包含任何 JSON 格式。`;

        const messages = [
            { role: 'system', content: systemPrompt },
            ...history.map(msg => ({
                role: msg.sender === 'user' ? 'user' : 'assistant',
                content: msg.text
            })),
            { role: 'user', content: message }
        ];

        const response = await fetch(API_URL, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${API_KEY}`,
                'Content-Type': 'application/json',
                'HTTP-Referer': 'http://localhost:5173',
                'X-Title': 'See App',
            },
            body: JSON.stringify({
                model: 'deepseek/deepseek-chat',
                messages: messages,
                temperature: 0.8, // Slightly higher for creativity in roleplay
                max_tokens: 500
            })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.error?.message || 'Chat API request failed');
        }

        const data = await response.json();
        const content = data.choices[0].message.content;

        return content;

    } catch (error) {
        console.error("AI Chat Simulation Failed:", error);
        throw error;
    }
};
