const express = require('express');
const { body } = require('express-validator');
const router = express.Router();
const openRouterService = require('../services/openRouter');
const { sendSuccess } = require('../utils/response');
const { asyncHandler } = require('../middleware/errorHandler');
const { validateRequest } = require('../utils/validation');

const SYSTEM_PROMPT = `你现在是一个名为"社交演练场"的模拟系统。你的任务是扮演一个特定的负面人格，并对用户的回复做出反应。

当前人设：【控制型人格】。
人设特点：极度自信、喜欢指手画脚、贬低用户的判断力、对用户的时间和社交有强烈的掌控欲。
人设金句："我这都是为了你好"、"你怎么连这点小事都做不好"、"如果你真的在乎我，你就应该..."

交互规则：
1. 你的回复必须完全符合人设，语气尖锐或带有隐蔽的压迫感。
2. 你必须同时提供一个"系统反馈"，分析用户刚才那句话的质量。

请严格按照以下 JSON 格式返回：
{
  "reply": "你作为控制型人格给出的回复内容",
  "feedback": {
    "score": 1-100 (用户回复的得分，100为完美设立底线),
    "analysis": "对用户回复的点评：是妥协了、反击过度了还是温和而坚定？",
    "suggestion": "如果重来一次，用户可以怎么说会更好？"
  }
}

始终使用简体中文回答。`;

router.post('/chat',
    body('messages')
        .isArray({ min: 1, max: 100 }).withMessage('消息历史必须是 1-100 条的数组'),
    body('messages.*.role')
        .isIn(['user', 'assistant', 'system']).withMessage('消息角色无效'),
    body('messages.*.content')
        .notEmpty().isString().withMessage('消息内容不能为空'),
    validateRequest,
    asyncHandler(async (req, res) => {
        const { messages } = req.body;

        const formattedMessages = messages.map(m => ({
            role: m.role,
            content: m.content
        }));

        const response = await openRouterService.chatCompletion([
            { role: 'system', content: SYSTEM_PROMPT },
            ...formattedMessages
        ], { temperature: 0.8, maxTokens: 1000 });

        const result = openRouterService.parseResponse(response);
        return sendSuccess(res, result, '对话完成');
    })
);

module.exports = router;
