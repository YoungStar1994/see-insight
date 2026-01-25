const express = require('express');
const { body, validationResult } = require('express-validator');
const router = express.Router();
const openRouterService = require('../services/openRouter');
const { sendError, sendSuccess } = require('../utils/response');
const { asyncHandler } = require('../middleware/errorHandler');
const { validateRequest } = require('../utils/validation');
const SYSTEM_PROMPT = require('../utils/prompts');

router.post('/',
  body('content')
    .notEmpty().withMessage('内容不能为空')
    .isLength({ max: 10000 }).withMessage('内容长度不能超过 10000 字符'),
  body('relationship').optional().isString(),
  validateRequest,
  asyncHandler(async (req, res) => {
    const { content, relationship = '一般人际关系' } = req.body;

    const response = await openRouterService.chatCompletion([
      { role: 'system', content: SYSTEM_PROMPT(relationship) },
      { role: 'user', content }
    ], { temperature: 1.0, reasoning: true });

    const analysis = openRouterService.parseResponse(response);
    return sendSuccess(res, { result: analysis }, '分析完成');
  })
);

module.exports = router;
