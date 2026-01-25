const express = require('express');
const { body } = require('express-validator');
const router = express.Router();
const openRouterService = require('../services/openRouter');
const { sendSuccess } = require('../utils/response');
const { asyncHandler } = require('../middleware/errorHandler');
const { validateRequest } = require('../utils/validation');
const { CHARACTERS, SCENARIOS } = require('../data/dojoConfig');

router.post('/chat',
    body('messages')
        .isArray({ min: 1, max: 100 }).withMessage('消息历史必须是 1-100 条的数组'),
    body('messages.*.role')
        .isIn(['user', 'assistant', 'system']).withMessage('消息角色无效'),
    body('messages.*.content')
        .notEmpty().isString().withMessage('消息内容不能为空'),
    body('messages.*.reasoning_details').optional().isObject(),
    body('characterId').optional().isString(),
    body('scenarioId').optional().isString(),
    validateRequest,
    asyncHandler(async (req, res) => {
        const { messages, characterId, scenarioId } = req.body;

        let character = CHARACTERS['controller'];
        let contextPrompt = '';

        if (scenarioId && SCENARIOS[scenarioId]) {
            const scenario = SCENARIOS[scenarioId];
            character = CHARACTERS[scenario.character_base] || character;
            contextPrompt = `\n当前剧本：【${scenario.name}】\n剧本任务：${scenario.description}\n`;
        } else if (characterId && CHARACTERS[characterId]) {
            character = CHARACTERS[characterId];
        }

        const SYSTEM_PROMPT = `你现在是一个名为"社交演练场"的模拟系统。你的任务是扮演一个特定的负面人格，并对用户的回复做出反应。

当前人设：【${character.name}】
人设描述：${character.description}
人设特点：${character.traits.join('、')}
${contextPrompt}
交互规则：
1. 你的回复必须完全符合人设，语气必须体现"${character.traits[0]}"等特点。
2. 情绪压力机制：如果用户表现退缩或讨好，你必须变得更加强势和得寸进尺；如果用户表现出"温和而坚定"的底线，你可以尝试施压但最终表现出不得不接受的态度（不要立刻认输）。
3. 你必须同时提供一个"系统反馈"，分析用户刚才那句话的质量。

请严格按照以下 JSON 格式返回：
{
  "reply": "你作为角色给出的回复内容",
  "feedback": {
    "score": 1-100 (用户回复的得分，100为完美设立底线),
    "analysis": "对用户回复的点评：识别用户的情绪状态，指出是妥协了、反击过度了还是温和而坚定？",
    "suggestion": "如果重来一次，用户可以怎么说会更好？给出具体的改进话术。"
  }
}

始终使用简体中文回答。`;

        const formattedMessages = messages.map(m => {
            const msg = {
                role: m.role,
                content: m.content
            };
            if (m.reasoning_details) {
                msg.reasoning_details = m.reasoning_details;
            }
            return msg;
        });

        // Use a model that supports reasoning if available, or update configuration
        // Assuming current model supports it or we switch to one that does
        // For demonstration based on user request, we enable reasoning
        const response = await openRouterService.chatCompletion([
            { role: 'system', content: SYSTEM_PROMPT },
            ...formattedMessages
        ], { temperature: 0.8, maxTokens: 1000, reasoning: true });

        const result = openRouterService.parseResponse(response);

        // Extract reasoning details from the raw response if available
        // Note: openRouterService.parseResponse currently only returns JSON content.
        // We need to access the full message to get reasoning_details.
        // However, parseResponse implementation needs to be checked/updated or we do it here. 
        // openRouterService currently returns response.data from chatCompletion (which is the full object)
        // BUT parseResponse takes that full object and returns JSON.parse(content).
        // So we need to modify how we get reasoning_details.

        const rawMessage = response.choices?.[0]?.message;
        const reasoningDetails = rawMessage?.reasoning_details;

        // Attach reasoning_details to the result if it exists so key frontend can save it
        if (reasoningDetails) {
            result.reasoning_details = reasoningDetails;
        }

        return sendSuccess(res, result, '对话完成');
    })
);

router.get('/config',
    asyncHandler(async (req, res) => {
        return sendSuccess(res, {
            characters: CHARACTERS,
            scenarios: SCENARIOS
        }, '获取配置成功');
    })
);

module.exports = router;
