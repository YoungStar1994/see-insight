# See Insight API 文档

## 概述

See Insight 后端服务基于 Spring Boot 3 构建，提供社交对话分析和社交演练场功能。所有 API 调用均通过 `/insight` 前缀访问，支持 JSON 格式的请求和响应。

### 基础信息

- **服务器端口**: `8080` (可通过配置 `server.port` 修改)
- **API 前缀**: `/insight` (所有 API 调用需通过此前缀访问)
- **请求限制**: JSON payload 最大 10MB
- **速率限制**: 每个客户端 15 分钟内最多 100 次 API 调用
- **AI 服务**: OpenRouter API / DeepSeek API (DeepSeek-V3 模型)
- **响应格式**: JSON (Content-Type: application/json)
- **API 文档**: Swagger UI at `http://localhost:8080/swagger-ui.html`

### 安全配置

- **CORS**: 已启用跨域请求支持 (CorsConfig.java)
- **速率限制**: Bucket4j 限流保护
- **API 密钥**: 通过环境变量配置，不暴露给前端
- **日志记录**: SLF4J + Logback 日志框架

---

## API 端点列表

### 1. 对话分析接口

分析用户提供的社交对话片段，返回深度见解，包括潜台词分析、情感识别、权力关系评估和策略建议。

**端点**: `POST /insight/analyze`

**请求头**:
```http
Content-Type: application/json
```

**请求体**:
```json
{
  "content": "string"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| content | string | 是 | 对话内容，最大 10000 字符 |

**响应示例**:
```json
{
  "success": true,
  "timestamp": "2024-01-21T10:00:00.000Z",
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

**错误响应**:
```json
{
  "success": false,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "error": {
    "message": "内容不能为空",
    "code": "VALIDATION_ERROR"
  }
}
```

---

### 2. 社交演练场聊天接口

模拟社交对话场景，AI 扮演特定性格角色与用户对话，并提供实时反馈和评分。

**端点**: `POST /insight/dojo/chat`

**请求头**:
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
  ]
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| messages | array | 是 | 消息历史数组，1-100 条 |
| messages[].role | string | 是 | 消息角色：`user` / `assistant` / `system` |
| messages[].content | string | 是 | 消息内容，不能为空 |

**响应示例**:
```json
{
  "success": true,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "data": {
    "reply": "AI角色回复内容",
    "feedback": {
      "score": 85,
      "analysis": "对用户回复的点评：是妥协了、反击过度了还是温和而坚定？",
      "suggestion": "如果重来一次，用户可以怎么说会更好？"
    }
  }
}
```

**AI 参数**:
- Temperature: `0.8` (略高，使对话更加自然和富有变化)
- Response Format: `json_object`
- System Prompt: 定义 AI 角色为"控制型人格"

**反馈评分说明**:
- **score**: 0-100 分，100 分为完美设立底线
- **analysis**: 分析用户回复的质量（妥协、反击过度、温和而坚定等）
- **suggestion**: 提供改进建议

**错误响应**:
```json
{
  "success": false,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "error": {
    "message": "消息历史必须是 1-100 条的数组",
    "code": "VALIDATION_ERROR"
  }
}
```

---

### 3. 认证接口

提供用户注册、登录及验证码服务。

**基础路径**: `/insight/auth`

> ⚠️ **计划中**: 认证接口当前尚未实现，属于未来规划功能。

#### 3.1 获取图形验证码

获取用于短信发送前的图形验证码，防止恶意刷短信。

**端点**: `GET /insight/auth/captcha`

> 🚧 **此接口尚未实现**

#### 3.2 发送短信验证码

**端点**: `POST /insight/auth/send-code`

> 🚧 **此接口尚未实现**

#### 3.3 手机号登录/注册

**端点**: `POST /insight/auth/login`

> 🚧 **此接口尚未实现**

#### 3.4 微信登录

**端点**: `POST /insight/auth/wechat-login`

> 🚧 **此接口尚未实现**

#### 3.5 游客登录

**端点**: `POST /insight/auth/guest-login`

> 🚧 **此接口尚未实现**

---

### 4. 健康检查接口

检查服务的运行状态，用于负载均衡器和容器编排系统验证服务可用性。

**端点**: `GET /insight/health`

**请求头**: 无特殊要求

**响应示例**:
```json
{
  "success": true,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "data": {
    "status": "ok",
    "time": "2024-01-21T10:00:00.000Z"
  }
}
```

**使用场景**:
- Kubernetes / Docker 健康检查
- 负载均衡器心跳检测
- 监控系统集成

---

## 错误处理

### 统一错误响应格式

所有错误响应都遵循以下结构：

```json
{
  "success": false,
  "timestamp": "ISO 8601 格式时间戳",
  "error": {
    "message": "人类可读的错误描述",
    "code": "错误代码"
  }
}
```

### 错误类型及状态码

| HTTP 状态码 | 错误代码 | 说明 |
|-------------|----------|------|
| `400 Bad Request` | `VALIDATION_ERROR` | 请求参数验证失败 |
| `404 Not Found` | `NOT_FOUND` | 请求的资源不存在 |
| `429 Too Many Requests` | `RATE_LIMIT_EXCEEDED` | 请求过于频繁 |
| `500 Internal Server Error` | `INTERNAL_ERROR` | 服务器内部错误 |
| `500 Internal Server Error` | `AI_SERVICE_ERROR` | OpenRouter API 调用失败 |

### 常见错误场景

#### 1. 参数验证失败 (400)

**触发条件**:
- 缺少必填参数
- 参数格式不正确
- 参数长度超出限制

**示例**:
```json
{
  "success": false,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "error": {
    "message": "内容不能为空",
    "code": "VALIDATION_ERROR"
  }
}
```

#### 2. 速率限制 (429)

**触发条件**:
- 单个客户端在 15 分钟内请求超过 100 次

**示例**:
```json
{
  "success": false,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "error": {
    "message": "请求过于频繁，请稍后再试",
    "code": "RATE_LIMIT_EXCEEDED"
  }
}
```

**Retry-After 响应头**: 900 (秒)

#### 3. AI 服务错误 (500)

**触发条件**:
- OpenRouter API 调用失败
- API 密钥无效或过期
- 网络超时
- AI 服务返回无效 JSON

**示例**:
```json
{
  "success": false,
  "timestamp": "2024-01-21T10:00:00.000Z",
  "error": {
    "message": "AI 服务调用失败，请稍后重试",
    "code": "AI_SERVICE_ERROR"
  }
}
```

---

## 认证与授权

### 当前状态

**版本**: v1.0

当前 API **不需要** 用户身份认证。依赖以下机制保证安全：

1. **环境变量配置**: API 密钥仅存储在后端服务器
2. **速率限制**: 防止 API 滥用
3. **代理架构**: 前端不直接调用 AI API

### 未来计划

- 添加 API Key 或 Token 认证机制
- 实现用户会话管理
- 添加请求签名验证

---

## API 版本管理

### 当前版本

**版本号**: v1 (隐式，无版本前缀)

所有接口均为 v1 版本，无版本前缀路径。

### 版本控制策略

**建议**: 为未来的 API 变更添加版本控制：

```
/insight/v1/analyze
/insight/v1/dojo/chat
/insight/v2/analyze  (新版本)
```

### 版本兼容性

当前版本承诺向后兼容，但保留在不破坏现有功能的前提下添加新字段的权利。

---

## 数据验证

### 验证机制

项目使用 Spring Validation 进行请求体验证：

1. **参数验证**: Controller 层直接验证请求参数
2. **全局异常处理**: `GlobalExceptionHandler` 统一处理验证错误
3. **响应格式**: 验证失败时返回 400 错误码

### 验证规则详解

#### analyze 接口验证

```java
@PostMapping("/analyze")
public ResultBean analyze(@RequestBody Map<String, String> request) {
    String content = request.get("content");
    if (content == null || content.isBlank()) {
        return ResultBean.badRequest("内容不能为空");
    }
    if (content.length() > 10000) {
        return ResultBean.badRequest("内容长度不能超过 10000 字符");
    }
    // ...
}
```

#### dojo/chat 接口验证

```java
@PostMapping("/dojo/chat")
public ResultBean dojoChat(@RequestBody Map<String, Object> request) {
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> messages = (List<Map<String, Object>>) request.get("messages");
    
    if (messages == null || messages.isEmpty()) {
        return ResultBean.badRequest("消息列表不能为空");
    }
    if (messages.size() > 100) {
        return ResultBean.badRequest("消息历史最多 100 条");
    }
    // ...
}
```

---

## 中间件配置

### 拦截器执行顺序 (Spring Boot)

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)  // 1. 速率限制
                .addPathPatterns("/insight/**");
    }
}
```

### 核心组件

#### 1. 全局异常处理 (`GlobalExceptionHandler`)

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResultBean handleException(Exception e) {
        log.error("Error: {}", e.getMessage(), e);
        return ResultBean.error("服务器内部错误");
    }
}
```

#### 2. 速率限制 (`RateLimitInterceptor`)

- 基于 Bucket4j 实现
- 15 分钟时间窗口
- 最多 100 次请求

#### 3. 跨域配置 (`CorsConfig`)

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
```

---

## AI 集成规范

### OpenRouter/DeepSeek 配置

**配置位置**: `backend/src/main/resources/application.yml`

```yaml
openrouter:
  api:
    key: ${OPENROUTER_API_KEY}
    url: https://openrouter.ai/api/v1
  model: deepseek/deepseek-chat

deepseek:
  api:
    key: ${DEEPSEEK_API_KEY}
    url: https://api.deepseek.com
```

### 请求参数标准

```java
public Map<String, Object> chatCompletion(
    List<Map<String, Object>> messages,
    Double temperature,
    Integer maxTokens,
    Boolean reasoning) {
    
    Map<String, Object> requestBody = new HashMap<>();
    requestBody.put("model", "deepseek/deepseek-chat");
    requestBody.put("messages", messages);
    requestBody.put("temperature", temperature != null ? temperature : 0.7);
    requestBody.put("max_tokens", maxTokens != null ? maxTokens : 2000);
    requestBody.put("response_format", Map.of("type", "json_object"));
    
    // ... 调用 AI 服务
}
```

### 系统提示词设计

**提示词位置**: `backend/src/main/java/com/insight/util/prompts/Prompts.java`

#### analyze 接口系统提示

定义 AI 为"顶级的社交洞察专家和心理分析师"，要求：
- 严格遵循 JSON 格式返回
- 综合运用 TA 模型、四耳模型、冰山理论
- 分析潜台词、情感、权力关系、风险标志
- 提供软性和坚定两种策略建议

#### dojo/chat 接口系统提示

定义 AI 为虚拟角色模拟系统，要求：
- 模拟特定负面人格特征（控制型、回避型等）
- 同时提供系统反馈（评分、分析、建议）
- 严格遵循 JSON 格式返回

---

## 使用示例

### cURL 示例

#### 对话分析

```bash
curl -X POST http://localhost:9080/insight/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "content": "你从来不听我说话，总是自己做决定。"
  }'
```

#### 社交演练场

```bash
curl -X POST http://localhost:9080/insight/dojo/chat \
  -H "Content-Type: application/json" \
  -d '{
    "messages": [
      { "role": "user", "content": "我想周末去朋友家聚会" }
    ]
  }'
```

#### 健康检查

```bash
curl http://localhost:9080/insight/health
```

### JavaScript/Fetch 示例

#### 对话分析

```javascript
async function analyzeConversation(content) {
  const response = await fetch('/insight/analyze', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ content })
  });

  if (!response.ok) {
    const error = await response.json();
    throw new Error(error.error.message);
  }

  return response.json();
}

// 使用示例
const result = await analyzeConversation('你好，最近怎么样？');
console.log(result.data.result);
```

#### 社交演练场

```javascript
async function sendDojoMessage(messages) {
  const response = await fetch('/insight/dojo/chat', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ messages })
  });

  if (!response.ok) {
    const error = await response.json();
    throw new Error(error.error.message);
  }

  return response.json();
}

// 使用示例
const result = await sendDojoMessage([
  { role: 'user', content: '我想和朋友出去玩' }
]);
console.log(result.data.reply);
console.log(result.data.feedback.score);
```

---

## 最佳实践

### 前端集成建议

1. **错误处理**: 始终检查 `response.ok` 并处理错误响应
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

## 联系与支持

如有 API 相关问题或建议，请通过以下方式联系：

- **GitHub Issues**: https://github.com/jesse-yang/see-insight/issues
- **OpenRouter 文档**: https://openrouter.ai/docs

---

## 变更日志

### v1.0.0 (2024-01-21)

- 初始版本发布
- 实现对话分析接口 (`/insight/analyze`)
- 实现社交演练场接口 (`/insight/dojo/chat`)
- 添加健康检查接口 (`/insight/health`)
