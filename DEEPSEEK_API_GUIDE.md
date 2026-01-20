# DeepSeek API 接入说明文档

本文档旨在为 **See Insight** 项目提供 DeepSeek API 的接入指南，确保 API 调用的稳定性与高效性。

## 1. 概述

DeepSeek 是一款强大的大语言模型，本项目主要利用其：
- **语义透镜 (Analyze)**: 分析对话中的潜台词、情绪和权力动态。
- **社交演练场 (Dojo)**: 模拟特定人格进行对抗性对话练习。

目前项目中通过 [OpenRouter](https://openrouter.ai/) 代理接入 DeepSeek API，以获得更好的兼容性和支付灵活性。

---

## 2. 准备工作

### 2.1 获取 API Key
由于目前使用 OpenRouter，请按以下步骤操作：
1. 访问 [OpenRouter 官网](https://openrouter.ai/) 并注册。
2. 在 `Keys` 页面创建一个新的 API Key。
3. 确保你的账户中有足够的额度（DeepSeek V3 价格极低，几美分即可支持大量测试）。

### 2.2 环境变量配置
在项目根目录的 `.env` 文件中配置以下变量：
```env
# OpenRouter API Key
VITE_OPENROUTER_API_KEY=your_openrouter_api_key_here
```

---

## 3. 技术实现细节

### 3.1 核心调用参数
- **Base URL**: `https://openrouter.ai/api/v1`
- **Model**: `deepseek/deepseek-chat` (对应 DeepSeek V3)
- **Response Format**: 强制使用 `json_object` 以确保后端可以稳定解析。

### 3.2 代码示例 (Node.js + Axios)
后端集成逻辑位于 [backend/index.js](file:///Users/yangxing/vscode_project/See/backend/index.js)。以下是标准调用模板：

```javascript
const response = await axios.post('https://openrouter.ai/api/v1/chat/completions', {
    model: 'deepseek/deepseek-chat',
    messages: [
        { role: 'system', content: '你的系统提示词' },
        { role: 'user', content: '用户输入' }
    ],
    response_format: { type: 'json_object' },
    temperature: 0.7, // 洞察分析建议 0.7，演练场建议 0.8-0.9
    max_tokens: 2000
}, {
    headers: {
        'Authorization': `Bearer ${process.env.VITE_OPENROUTER_API_KEY}`,
        'HTTP-Referer': 'https://github.com/jesse-yang/see-insight', // 必填，用于 OpenRouter
        'X-Title': 'See Insight'
    }
});
```

---

## 4. 提示词 (Prompt) 规范

为了保证结果的“稳定性”，项目中采用了严格的 JSON 输出约束：

### 4.1 语义透镜分析
**System Prompt 核心要求**:
- 必须返回有效的 JSON。
- 包含 `subtext` (原话 vs 意图)、`emotions` (数值化情绪)、`powerBalance` (权力平衡) 等字段。

### 4.2 社交演练场
**System Prompt 核心要求**:
- 扮演特定负面人格（如控制型、Gaslighting 等）。
- 每次回复必须包含 `reply` (人设对话) 和 `feedback` (对用户的技巧评分)。

---

## 5. 常见问题与错误处理

| 现象 | 可能原因 | 解决方法 |
| :--- | :--- | :--- |
| **API 返回 401** | API Key 无效或过期 | 检查 `.env` 文件中的 Key 是否正确。 |
| **解析 JSON 失败** | 模型输出非纯 JSON 或截断 | 调大 `max_tokens`，并确保 `response_format` 设置正确。 |
| **响应速度慢** | OpenRouter 或直连服务器繁忙 | 考虑在 OpenRouter 中配置备用模型或排队策略。 |

---

## 6. 安全建议
- **不要将 .env 提交到 Git**: 确保 `.gitignore` 中包含 `.env` 文件。
- **后端中转**: 所有的 API 调用都应通过后端 (Express) 代理，避免在前端泄露 API Key。
