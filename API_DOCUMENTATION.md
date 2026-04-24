# See Insight API 文档

## 概述

See Insight 后端服务基于 Spring Boot 3 构建，提供社交对话分析和社交演练场功能。所有 API 调用均通过 `/insight` 或 `/api` 前缀访问，支持 JSON 格式的请求和响应。

### 基础信息

- **服务器端口**: `8080` (可通过配置 `server.port` 修改)
- **API 前缀**:
  - `/insight` - 核心分析接口
  - `/api` - 用户认证和AI接口
- **请求限制**: JSON payload 最大 10MB
- **速率限制**: 每个客户端 15 分钟内最多 100 次 API 调用
- **AI 服务**: OpenRouter API / DeepSeek API (DeepSeek-V3 模型)
- **响应格式**: JSON (Content-Type: application/json)
- **API 文档**: Swagger UI at `http://localhost:8080/swagger-ui.html`

### 统一响应格式

所有 API 响应均使用 `ResultBean` 格式：

```json
{
  "code": "200",
  "message": "success",
  "data": { ... }
}
```

### 安全配置

- **CORS**: 已启用跨域请求支持 (CorsConfig.java)
- **速率限制**: Bucket4j 限流保护
- **API 密钥**: 通过环境变量配置，不暴露给前端
- **日志记录**: SLF4J + Logback 日志框架

---

## API 端点列表

---

### 1. 对话分析接口

分析用户提供的社交对话片段，返回深度见解，包括潜台词分析、情感识别、权力关系评估和策略建议。

**端点**: `POST /insight/analyze`

### 请求
- Method: POST
- Path: /insight/analyze
- Headers:
  ```http
  Content-Type: application/json
  ```

**请求体**:
```json
{
  "content": "string",
  "relationship": "string"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| content | string | 是 | 对话内容，最大 10000 字符 |
| relationship | string | 否 | 关系类型，默认为"一般人际关系" |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "result": {
      "subtext": [
        {
          "original": "原话片段",
          "intent": "背后的真实动机或潜台词"
        }
      ],
      "emotions": [
        {
          "label": "情绪名称（如攻击性）",
          "value": 75,
          "color": "red"
        }
      ],
      "powerBalance": {
        "user": 40,
        "opponent": 60,
        "status": "Low Ground | Balanced | High Ground",
        "reason": "简短的一句话理由"
      },
      "flags": [
        {
          "type": "Gaslighting | Guilt Tripping | Playing Victim | etc",
          "description": "简短识别理由"
        }
      ],
      "strategies": {
        "soft": "侧重于共情和维护关系的温和建议",
        "firm": "侧重于设立底线和自我保护的坚定建议"
      },
      "analysisSummary": "对整体局势的一句话总结"
    }
  }
}
```

**AI 参数**:
- Temperature: `0.7` (在创造性和一致性之间取得平衡)
- Response Format: `json_object` (强制返回 JSON 格式)

---

### 2. 社交演练场聊天接口

模拟社交对话场景，AI 扮演特定性格角色与用户对话，并提供实时反馈和评分。

**端点**: `POST /insight/dojo/chat`

### 请求
- Method: POST
- Path: /insight/dojo/chat
- Headers:
  ```http
  Content-Type: application/json
  ```

**请求体**:
```json
{
  "messages": [
    {
      "role": "user",
      "content": "用户消息内容"
    }
  ],
  "characterId": "string",
  "scenarioId": "string"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| messages | array | 是 | 消息历史数组，1-100 条 |
| messages[].role | string | 是 | 消息角色：`user` / `assistant` / `system` |
| messages[].content | string | 是 | 消息内容，不能为空 |
| characterId | string | 否 | 指定角色ID |
| scenarioId | string | 否 | 指定场景ID |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "reply": "AI角色回复内容",
    "feedback": {
      "score": 85,
      "analysis": "对用户回复的点评：是妥协了、反击过度了还是温和而坚定？",
      "suggestion": "如果重来一次，用户可以怎么说会更好？"
    },
    "reasoning_details": { ... }
  }
}
```

**AI 参数**:
- Temperature: `0.8` (略高，使对话更加自然和富有变化)
- Response Format: `json_object`

**反馈评分说明**:
- **score**: 0-100 分，100 分为完美设立底线
- **analysis**: 分析用户回复的质量（妥协、反击过度、温和而坚定等）
- **suggestion**: 提供改进建议

---

### 3. 演练场配置接口

获取演练场可用的角色和场景列表。

**端点**: `GET /insight/dojo/config`

### 请求
- Method: GET
- Path: /insight/dojo/config
- Headers: 无特殊要求

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "characters": [
      {
        "id": "string",
        "name": "string",
        "description": "string",
        "traits": ["string"]
      }
    ],
    "scenarios": [
      {
        "id": "string",
        "name": "string",
        "description": "string",
        "characterBase": "string"
      }
    ]
  }
}
```

---

### 4. 分析历史接口

#### 4.1 获取分析历史列表

分页查询用户的分析历史记录。

**端点**: `GET /insight/history/list`

### 请求
- Method: GET
- Path: /insight/history/list
- Headers:
  ```http
  Authorization: Bearer <token>
  ```
- Query Parameters:
  | 参数 | 类型 | 必填 | 默认值 | 说明 |
  |------|------|------|--------|------|
  | page | int | 否 | 1 | 页码 |
  | size | int | 否 | 10 | 每页大小 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "list": [
      {
        "id": "long",
        "conversationText": "string",
        "relationship": "string",
        "subtext": "string",
        "emotions": "string",
        "powerBalance": "string",
        "flags": "string",
        "strategies": "string",
        "analysisSummary": "string",
        "createTime": "datetime"
      }
    ],
    "total": "int",
    "page": "int",
    "size": "int"
  }
}
```

#### 4.2 保存分析历史

保存用户的对话分析历史记录。

**端点**: `POST /insight/history/save`

### 请求
- Method: POST
- Path: /insight/history/save
- Headers:
  ```http
  Content-Type: application/json
  Authorization: Bearer <token>
  ```

**请求体**:
```json
{
  "conversationText": "string",
  "relationship": "string",
  "subtext": "string",
  "emotions": "string",
  "powerBalance": "string",
  "flags": "string",
  "strategies": "string",
  "analysisSummary": "string"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| conversationText | string | 是 | 对话文本 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "id": "long"
  }
}
```

---

### 5. 演练场历史接口

#### 5.1 保存演练场对话

保存用户的演练场对话记录。

**端点**: `POST /insight/dojo/history/save`

### 请求
- Method: POST
- Path: /insight/dojo/history/save
- Headers:
  ```http
  Content-Type: application/json
  Authorization: Bearer <token>
  ```

**请求体**:
```json
{
  "sessionId": "string",
  "characterId": "string",
  "scenarioId": "string",
  "messages": "string",
  "feedbackScore": "int",
  "feedbackAnalysis": "string",
  "feedbackSuggestion": "string"
}
```

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "id": "long"
  }
}
```

#### 5.2 获取演练场历史列表

分页查询用户的演练场对话记录。

**端点**: `GET /insight/dojo/history/list`

### 请求
- Method: GET
- Path: /insight/dojo/history/list
- Headers:
  ```http
  Authorization: Bearer <token>
  ```
- Query Parameters:
  | 参数 | 类型 | 必填 | 默认值 | 说明 |
  |------|------|------|--------|------|
  | page | int | 否 | 1 | 页码 |
  | size | int | 否 | 10 | 每页大小 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "list": [
      {
        "id": "long",
        "sessionId": "string",
        "characterId": "string",
        "scenarioId": "string",
        "messages": "string",
        "feedbackScore": "int",
        "feedbackAnalysis": "string",
        "feedbackSuggestion": "string",
        "createTime": "datetime"
      }
    ],
    "total": "int",
    "page": "int",
    "size": "int"
  }
}
```

---

### 6. 数据仪表盘接口

#### 6.1 Dashboard 统计数据

获取用户分析次数、演练次数等统计数据。

**端点**: `GET /insight/dashboard/stats`

### 请求
- Method: GET
- Path: /insight/dashboard/stats
- Headers:
  ```http
  Authorization: Bearer <token>
  ```

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "analysisCount": "int",
    "dojoCount": "int",
    "wisdomScore": "double"
  }
}
```

#### 6.2 成长曲线数据

获取用户指定天数内的分析趋势数据。

**端点**: `GET /insight/dashboard/trends`

### 请求
- Method: GET
- Path: /insight/dashboard/trends
- Headers:
  ```http
  Authorization: Bearer <token>
  ```
- Query Parameters:
  | 参数 | 类型 | 必填 | 默认值 | 说明 |
  |------|------|------|--------|------|
  | days | int | 否 | 30 | 查询天数 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "trends": [
      {
        "date": "string",
        "count": "int"
      }
    ],
    "days": "int"
  }
}
```

---

### 7. 健康检查接口

检查服务的运行状态，用于负载均衡器和容器编排系统验证服务可用性。

**端点**: `GET /insight/health`

### 请求
- Method: GET
- Path: /insight/health
- Headers: 无特殊要求

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "status": "ok",
    "time": "2024-01-21T10:00:00.000Z",
    "service": "insight-java"
  }
}
```

---

### 8. 用户认证接口

**基础路径**: `/api/users`

提供用户注册、登录、验证码及登出服务。

#### 8.1 生成图形验证码

获取用于短信发送前的图形验证码，防止恶意刷短信。

**端点**: `POST /api/users/captcha/generate`

### 请求
- Method: POST
- Path: /api/users/captcha/generate
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | deviceId | string | 是 | 设备唯一标识 |
  | phone | string | 是 | 手机号 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true,
    "key": "string",
    "image": "base64编码的图片",
    "message": "验证码生成成功"
  }
}
```

#### 8.2 发送短信验证码

**端点**: `POST /api/users/sms/send`

### 请求
- Method: POST
- Path: /api/users/sms/send
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | phone | string | 是 | 手机号 |
  | deviceId | string | 是 | 设备唯一标识 |
  | captchaKey | string | 是 | 图形验证码 Redis key |
  | captcha | string | 是 | 用户输入的图形验证码 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true,
    "message": "短信验证码发送成功"
  }
}
```

#### 8.3 手机号注册

**端点**: `POST /api/users/register`

### 请求
- Method: POST
- Path: /api/users/register
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | phone | string | 是 | 手机号 |
  | code | string | 是 | 短信验证码 |
  | password | string | 是 | 密码 |
  | name | string | 是 | 用户名 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true,
    "user": { ... },
    "token": "string"
  }
}
```

#### 8.4 手机号登录

**端点**: `POST /api/users/login`

### 请求
- Method: POST
- Path: /api/users/login
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | phone | string | 是 | 手机号 |
  | password | string | 是 | 密码 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true,
    "user": { ... },
    "token": "string"
  }
}
```

#### 8.5 短信验证码登录

用户未注册则自动注册并登录，已注册则直接登录。

**端点**: `POST /api/users/login/by-code`

### 请求
- Method: POST
- Path: /api/users/login/by-code
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | phone | string | 是 | 手机号 |
  | code | string | 是 | 短信验证码 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true,
    "user": { ... },
    "token": "string"
  }
}
```

#### 8.6 重置密码

根据短信验证码重置密码。

**端点**: `POST /api/users/reset-password`

### 请求
- Method: POST
- Path: /api/users/reset-password
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | phone | string | 是 | 手机号 |
  | code | string | 是 | 短信验证码 |
  | newPassword | string | 是 | 新密码 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true
  }
}
```

#### 8.7 微信登录

**端点**: `POST /api/users/wechat/login`

### 请求
- Method: POST
- Path: /api/users/wechat/login
- Query Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | code | string | 否 | 微信登录临时凭证 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "success": true,
    "user": { ... },
    "token": "string"
  }
}
```

#### 8.8 游客登录

无需注册，直接以游客身份登录。

**端点**: `POST /api/users/guest/login`

### 请求
- Method: POST
- Path: /api/users/guest/login
- Headers: 无特殊要求

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "user": {
      "id": 0,
      "uuid": "guest-xxxxxxxx",
      "name": "游客xxxx",
      "nickname": "游客xxxx",
      "phone": "",
      "isGuest": true
    },
    "token": "guest-xxxxxxxx"
  }
}
```

---

### 9. AI 接口

**基础路径**: `/api/ai`

#### 9.1 DeepSeek 对话

向 DeepSeek API 发送请求并获取响应。

**端点**: `POST /api/ai/deepseek`

### 请求
- Method: POST
- Path: /api/ai/deepseek
- Headers:
  ```http
  Content-Type: application/json
  ```

**请求体**:
```json
{
  "systemMessage": "string",
  "userMessage": "string"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userMessage | string | 是 | 用户消息 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": "DeepSeek响应内容"
}
```

#### 9.2 智能分析

根据用户上传的图片和文字内容进行分析。

**端点**: `POST /api/ai/analyze`

### 请求
- Method: POST
- Path: /api/ai/analyze
- Content-Type: multipart/form-data
- Form Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | files | file[] | 否 | 上传的图片文件 |
  | uuid | string | 是 | 用户UUID |
  | userMessage | string | 是 | 用户文字内容 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": "分析结果内容"
}
```

#### 9.3 多模态智能分析

使用 Vision 模型分析图片对话内容（直接处理图片）。

**端点**: `POST /api/ai/analyze-multimodal`

### 请求
- Method: POST
- Path: /api/ai/analyze-multimodal
- Content-Type: multipart/form-data
- Form Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | file | file | 是 | 上传的图片文件 |
  | relationship | string | 否 | 关系类型 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "result": { ... }
  }
}
```

#### 9.4 语音智能分析

使用 Whisper 模型识别语音并分析对话内容。

**端点**: `POST /api/ai/analyze-audio`

### 请求
- Method: POST
- Path: /api/ai/analyze-audio
- Content-Type: multipart/form-data
- Form Parameters:
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | file | file | 是 | 上传的语音文件 |
  | relationship | string | 否 | 关系类型 |

### 响应
```json
{
  "code": "200",
  "message": "success",
  "data": {
    "result": { ... }
  }
}
```

---

## 错误处理

### 统一错误响应格式

所有错误响应都遵循以下结构：

```json
{
  "code": "400",
  "message": "错误描述",
  "data": null
}
```

### 错误类型及状态码

| HTTP 状态码 | 错误代码 | 说明 |
|-------------|----------|------|
| `400` | `VALIDATION_ERROR` | 请求参数验证失败 |
| `401` | `UNAUTHORIZED` | 未登录或token无效 |
| `404` | `NOT_FOUND` | 请求的资源不存在 |
| `429` | `RATE_LIMIT_EXCEEDED` | 请求过于频繁 |
| `500` | `INTERNAL_ERROR` | 服务器内部错误 |
| `500` | `AI_SERVICE_ERROR` | OpenRouter API 调用失败 |

### 常见错误响应示例

#### 1. 参数验证失败 (400)

```json
{
  "code": "400",
  "message": "内容不能为空",
  "data": null
}
```

#### 2. 未登录 (401)

```json
{
  "code": "401",
  "message": "未登录或token无效",
  "data": null
}
```

#### 3. 速率限制 (429)

```json
{
  "code": "429",
  "message": "请求过于频繁，请稍后再试",
  "data": null
}
```

#### 4. AI 服务错误 (500)

```json
{
  "code": "500",
  "message": "AI 服务调用失败，请稍后重试",
  "data": null
}
```

---

## 认证与授权

### 当前状态

**版本**: v1.0

认证采用 Token 机制：

1. **登录获取 Token**: 用户通过手机号/微信/游客登录后获取 token
2. **请求携带 Token**: 在请求头中携带 `Authorization: Bearer <token>`
3. **Token 验证**: 拦截器验证 token 有效性并提取用户ID

### Token 格式

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### 游客用户

游客用户拥有特殊的 token 格式（`guest-<uuid>`），id 为 0，不持久化到数据库。

---

## API 版本管理

### 当前版本

**版本号**: v1 (隐式，无版本前缀)

所有接口均为 v1 版本。

---

## 使用示例

### cURL 示例

#### 对话分析

```bash
curl -X POST http://localhost:8080/insight/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "content": "你从来不听我说话，总是自己做决定。"
  }'
```

#### 社交演练场

```bash
curl -X POST http://localhost:8080/insight/dojo/chat \
  -H "Content-Type: application/json" \
  -d '{
    "messages": [
      { "role": "user", "content": "我想周末去朋友家聚会" }
    ]
  }'
```

#### 生成图形验证码

```bash
curl -X POST "http://localhost:8080/api/users/captcha/generate?deviceId=test-device-001&phone=13800138000"
```

#### 发送短信验证码

```bash
curl -X POST "http://localhost:8080/api/users/sms/send?phone=13800138000&deviceId=test-device-001&captchaKey=xxx&captcha=123456"
```

#### 手机号注册

```bash
curl -X POST "http://localhost:8080/api/users/register?phone=13800138000&code=123456&password=Test123456&name=测试用户"
```

#### 手机号登录

```bash
curl -X POST "http://localhost:8080/api/users/login?phone=13800138000&password=Test123456"
```

#### 健康检查

```bash
curl http://localhost:8080/insight/health
```

### JavaScript/Fetch 示例

#### 对话分析

```javascript
async function analyzeConversation(content, relationship = '一般人际关系') {
  const response = await fetch('/insight/analyze', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ content, relationship })
  });

  const result = await response.json();
  if (result.code !== '200') {
    throw new Error(result.message);
  }
  return result.data;
}

// 使用示例
const result = await analyzeConversation('你好，最近怎么样？');
console.log(result.result);
```

#### 社交演练场

```javascript
async function sendDojoMessage(messages, characterId = null, scenarioId = null) {
  const response = await fetch('/insight/dojo/chat', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ messages, characterId, scenarioId })
  });

  const result = await response.json();
  if (result.code !== '200') {
    throw new Error(result.message);
  }
  return result.data;
}

// 使用示例
const result = await sendDojoMessage([
  { role: 'user', content: '我想和朋友出去玩' }
]);
console.log(result.reply);
console.log(result.feedback.score);
```

---

## 最佳实践

### 前端集成建议

1. **错误处理**: 始终检查 `result.code === '200'` 并处理错误响应
2. **Loading 状态**: 在 API 调用期间显示加载指示器
3. **缓存策略**: 对于相同的对话分析，考虑实现客户端缓存
4. **重试机制**: 对于 `AI_SERVICE_ERROR`，实现指数退避重试
5. **防抖处理**: 对于用户输入，使用防抖避免频繁 API 调用

### 性能优化

1. **请求合并**: 如果可能，批量处理多个分析请求
2. **超时设置**: 前端设置合理的请求超时（如 30 秒）
3. **取消请求**: 用户快速切换场景时取消未完成的请求
4. **预加载**: 预加载可能的用户输入的分析结果

### 安全建议

1. **输入清理**: 前端应清理用户输入，防止 XSS 攻击
2. **内容长度**: 严格限制输入内容长度
3. **敏感信息**: 不要在对话内容中包含真实的个人敏感信息
4. **Token 安全**: 妥善保管 token，不要泄露

---

## 故障排除

### 常见问题

#### Q: API 调用返回 500 错误

**可能原因**:
1. OpenRouter/DeepSeek API 密钥未配置或无效
2. 网络连接问题
3. AI 服务暂时不可用
4. MySQL/Redis 连接失败

**解决方法**:
1. 检查 `backend/src/main/resources/application.yml` 中的 API 密钥配置
2. 查看后端日志 (`backend/logs/`) 获取详细错误信息
3. 验证网络连接和 AI 服务状态
4. 检查数据库和缓存服务是否正常运行

#### Q: 请求频繁，返回 429 错误

**解决方法**:
1. 实现客户端请求队列
2. 添加请求限流逻辑
3. 提示用户稍后重试

#### Q: AI 返回的 JSON 解析失败

**可能原因**:
1. AI 模型返回了非 JSON 格式的内容
2. JSON 格式损坏

**解决方法**:
1. 查看 AI 原始响应
2. 调整系统提示词，强调 JSON 格式要求
3. 添加更严格的 JSON 验证逻辑

---

## 变更日志

### v1.1.0 (2025-04-07)

- 更新 API 文档与代码实现同步
- 认证接口路径从 `/insight/auth` 调整为 `/api/users`
- 补充缺失的端点文档：
  - 演练场配置接口 (`GET /insight/dojo/config`)
  - 分析历史接口 (`/insight/history/*`)
  - 演练场历史接口 (`/insight/dojo/history/*`)
  - 数据仪表盘接口 (`/insight/dashboard/*`)
  - AI 接口 (`/api/ai/*`)
- 修正响应格式为统一的 ResultBean 格式

### v1.0.0 (2024-01-21)

- 初始版本发布
- 实现对话分析接口 (`/insight/analyze`)
- 实现社交演练场接口 (`/insight/dojo/chat`)
- 添加健康检查接口 (`/insight/health`)
