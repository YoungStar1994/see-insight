const express = require('express');
const { body, validationResult } = require('express-validator');
const router = express.Router();
const openRouterService = require('../services/openRouter');
const { sendError, sendSuccess } = require('../utils/response');
const { asyncHandler } = require('../middleware/errorHandler');
const { validateRequest } = require('../utils/validation');

const SYSTEM_PROMPT = `你是一个顶级的社交洞察专家和心理分析师。你的任务是分析用户提供的对话片段，并提供深刻的结构化见解。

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
- 请始终使用简体中文回答。`;

router.post('/analyze',
    body('content')
        .notEmpty().withMessage('内容不能为空')
        .isLength({ max: 10000 }).withMessage('内容长度不能超过 10000 字符'),
    validateRequest,
    asyncHandler(async (req, res) => {
        const { content } = req.body;

        const response = await openRouterService.chatCompletion([
            { role: 'system', content: SYSTEM_PROMPT },
            { role: 'user', content }
        ], { temperature: 0.7 });

        const analysis = openRouterService.parseResponse(response);
        return sendSuccess(res, { result: analysis }, '分析完成');
    })
);

module.exports = router;
