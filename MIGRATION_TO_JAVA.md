# See Insight 后端迁移文档

> 将项目从 Node.js 后端（Express）迁移到 Java 后端（Spring Boot）

**文档版本**：2.0  
**创建日期**：2025年1月25日  
**完成日期**：2025年1月29日  
**状态**：✅ 已完成

> ⚠️ **注意**: 此迁移已完成。`backend/` 目录现在是 Spring Boot 项目，原 Node.js 后端已完全迁移至 Java。

---

## 目录

1. [概述](#1-概述)
2. [当前架构分析](#2-当前架构分析)
3. [迁移准备](#3-迁移准备)
4. [核心功能迁移](#4-核心功能迁移)
5. [基础设施迁移](#5-基础设施迁移)
6. [前端配置变更](#6-前端配置变更)
7. [移除 Node.js 后端](#7-移除-nodejs-后端)
8. [测试指南](#8-测试指南)
9. [回滚方案](#9-回滚方案)
10. [附录](#10-附录)

---

## 1. 概述

### 1.1 文档目的

本文档描述将 See Insight 项目从 Node.js 后端（`backend/` 目录）迁移到 Java 后端（`insight-java/` 目录）的完整技术方案。迁移完成后，Java 后端将承担所有 API 服务职责，包括：

- 社交对话深度分析（关系透镜）
- 社交演练场（角色扮演对话）
- 用户认证服务（手机号/微信登录）
- AI 服务封装（OpenRouter / DeepSeek）

### 1.2 迁移范围

| 迁移项 | 状态 | 说明 |
|--------|------|------|
| 分析功能（Analyze） | 待迁移 | 心理学模型对话分析 |
| 演练场功能（Dojo） | 待迁移 | 角色扮演 + 反馈评分 |
| 用户认证 | 已存在 | 手机号、微信登录等功能 |
| OCR 图片分析 | 已存在 | Tesseract OCR 集成 |
| 速率限制 | 待迁移 | 从 Express 中间件迁移 |
| 配置管理 | 需调整 | 环境变量迁移 |

### 1.3 术语定义

| 术语 | 定义 |
|------|------|
| Node.js 后端 | Express 5 应用，位于 `backend/` 目录 |
| Java 后端 | Spring Boot 应用，位于 `insight-java/` 目录 |
| OpenRouter | AI API 网关，集成 DeepSeek 模型 |
| TA 模型 | 交互分析（Transactional Analysis）心理学模型 |
| Dojo | 社交演练场功能模块 |

---

## 2. 当前架构分析

### 2.1 现有架构

```
┌─────────────────────────────────────────────────────────────┐
│                        See Insight                           │
├─────────────────────────────────────────────────────────────┤
│  前端 (Vue 3 + Vite + Tailwind CSS 4)                       │
│  ├── 关系透镜 (DecoderView)                                  │
│  ├── 社交演练场 (DojoSimulator)                              │
│  └── 数据仪表盘 (DashboardView)                              │
├─────────────────────────────────────────────────────────────┤
│  当前：双后端架构                                             │
│  ├── Node.js (backend/) - Express 5                         │
│  │   ├── /insight/analyze - 对话分析                         │
│  │   ├── /insight/dojo/* - 演练场                           │
│  │   └── /insight/health - 健康检查                         │
│  └── Java (insight-java/) - Spring Boot                     │
│      ├── /api/users/* - 用户认证                             │
│      └── /api/ai/* - AI 基础功能                             │
├─────────────────────────────────────────────────────────────┤
│  AI 引擎：OpenRouter (DeepSeek-V3)                          │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 后端对比

#### Node.js 后端（backend）

```
backend/
├── index.js                 # Express 主入口
├── package.json             # 依赖配置
├── .env                     # 环境变量
├── routes/
│   ├── analyze.js          # 分析路由
│   └── dojo.js             # 演练场路由
├── services/
│   └── openRouter.js       # OpenRouter 封装
├── middleware/
│   ├── errorHandler.js     # 错误处理
│   └── rateLimiter.js      # 速率限制
├── utils/
│   ├── response.js         # 统一响应
│   ├── validation.js       # 输入验证
│   └── prompts.js          # AI 提示词
└── data/
    └── dojoConfig.js       # 角色配置
```

**技术栈**：
- Express 5.x
- axios（HTTP 客户端）
- helmet（安全中间件）
- cors（跨域支持）
- morgan（日志）
- express-validator（输入验证）

#### Java 后端（insight-java）

```
insight-java/
├── pom.xml                  # Maven 配置
└── src/main/
    ├── java/com/insight/
    │   ├── DemoApplication.java      # Spring Boot 入口
    │   ├── controller/
    │   │   ├── AIController.java     # AI 控制器
    │   │   ├── UserController.java   # 用户控制器
    │   │   └── TestController.java   # 测试控制器
    │   ├── service/
    │   │   ├── AIService.java        # AI 服务接口
    │   │   ├── AIServiceImpl.java    # AI 服务实现
    │   │   ├── UserService.java      # 用户服务
    │   │   ├── WechatService.java    # 微信服务
    │   │   ├── SmsService.java       # 短信服务
    │   │   └── RedisService.java     # 缓存服务
    │   ├── entity/
    │   │   └── User.java             # 用户实体
    │   ├── mapper/
    │   │   └── UserMapper.java       # MyBatis 映射
    │   ├── common/
    │   │   └── ResultBean.java       # 统一响应
    │   ├── config/
    │   │   └── RedisConfig.java      # Redis 配置
    │   └── util/
    │       └── ocr/
    │           └── OCRUtil.java      # OCR 工具
    └── resources/
        ├── application.yml           # 应用配置
        ├── mappers/
        │   └── UserMapper.xml        # MyBatis XML
        └── logback-spring.xml        # 日志配置
```

**技术栈**：
- Spring Boot 3.x
- Spring Web (RestClient)
- Spring Data Redis
- MyBatis
- Tesseract OCR
- FastJSON

### 2.3 功能差异矩阵

| 功能模块 | Node.js 后端 | Java 后端 | 迁移状态 |
|----------|-------------|-----------|----------|
| **分析功能** | | | |
| 对话分析 | ✅ 完整实现 | ⚠️ 仅基础调用 | **待迁移** |
| 心理学模型 | ✅ TA/四耳/冰山 | ❌ 无 | **待迁移** |
| **演练场功能** | | | |
| 角色对话 | ✅ 6种人格 | ❌ 无 | **待迁移** |
| 剧本场景 | ✅ 2个场景 | ❌ 无 | **待迁移** |
| 反馈评分 | ✅ AI评分 | ❌ 无 | **待迁移** |
| **AI 服务** | | | |
| OpenRouter 封装 | ✅ 完整 | ⚠️ 基础 | **待增强** |
| JSON 响应解析 | ✅ 完整 | ⚠️ 基础 | **待增强** |
| Reasoning 支持 | ✅ 有 | ⚠️ 部分 | **待增强** |
| **基础设施** | | | |
| 速率限制 | ✅ 有 | ❌ 无 | **待迁移** |
| 输入验证 | ✅ 有 | ⚠️ 部分 | **待增强** |
| 错误处理 | ✅ 完整 | ⚠️ 基础 | **待增强** |
| **用户功能** | | | |
| 手机号登录 | ❌ 无 | ✅ 完整 | 保留 |
| 微信登录 | ❌ 无 | ✅ 完整 | 保留 |
| 短信验证 | ❌ 无 | ✅ 完整 | 保留 |
| OCR 识别 | ❌ 无 | ✅ 完整 | 保留 |

---

## 3. 迁移准备

### 3.1 环境要求

#### 必需软件

| 软件 | 最低版本 | 推荐版本 | 用途 |
|------|----------|----------|------|
| JDK | 17 | 21 | Java 运行时 |
| Maven | 3.8 | 3.9+ | 项目构建 |
| Node.js | 18 | 20 | 前端构建 |
| Redis | 6 | 7 | 缓存服务 |
| MySQL | 8.0 | 8.0+ | 数据库（可选） |

#### 验证命令

```bash
# 检查 Java 版本
java -version

# 检查 Maven 版本
mvn -version

# 检查 Redis（确保服务运行）
redis-cli ping
# 应返回 PONG
```

### 3.2 依赖安装

#### Java 项目依赖

```bash
cd insight-java

# 使用 Maven 管理依赖，主要依赖包括：
# - Spring Boot Starter Web
# - Spring Boot Starter Data Redis
# - MyBatis Core
# - Tesseract4J（OCR）
# - FastJSON
# - Lombok

mvn clean install
```

#### 启动 Java 服务

```bash
# 开发模式启动（热重载）
mvn spring-boot:run

# 或指定端口
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9080"
```

### 3.3 配置准备

#### 环境变量迁移

将 `backend/.env` 内容迁移到 `insight-java/src/main/resources/application.yml`：

```yaml
# 原有 .env 配置
# OPENROUTER_API_KEY=sk-xxxxx
# PORT=9080

# 迁移到 application.yml
spring:
  ai:
    openai:
      api-key: sk-xxxxx
      base-url: https://api.deepseek.com/v1

deepseek:
  api:
    key: sk-xxxxx
    url: https://api.deepseek.com

server:
  port: 9080
```

> ⚠️ **注意**：敏感 API Key 请勿提交到版本控制，使用环境变量或密钥管理服务。

#### 配置文件示例

`insight-java/src/main/resources/application.yml`：

```yaml
spring:
  ai:
    openai:
      api-key: ${DEEPSEEK_API_KEY}
      base-url: https://api.deepseek.com/v1
  mvc:
    pathmatch:
      matching-strategy: ant_path_matcher

deepseek:
  api:
    key: ${DEEPSEEK_API_KEY}
    url: https://api.deepseek.com

server:
  port: ${SERVER_PORT:9080}

logging:
  level:
    com.insight: DEBUG
```

---

## 4. 核心功能迁移

### 4.1 OpenRouter 服务封装

#### 迁移文件

`backend/services/openRouter.js` → `insight-java/service/OpenRouterService.java`

#### 迁移内容

**Node.js 原始代码**：

```javascript
// backend/services/openRouter.js
class OpenRouterService {
    constructor() {
        this.apiKey = process.env.OPENROUTER_API_KEY;
        this.baseUrl = 'https://openrouter.ai/api/v1/chat/completions';
    }

    async chatCompletion(messages, options = {}) {
        const { temperature = 1.0, maxTokens = 2000, model = 'deepseek/deepseek-chat', reasoning = false } = options;

        const requestBody = {
            model,
            messages,
            temperature,
            max_tokens: maxTokens,
            response_format: { type: 'json_object' }
        };

        if (reasoning) {
            requestBody.reasoning = { enabled: true };
        }

        const response = await axios.post(this.baseUrl, requestBody, {
            headers: {
                'Authorization': `Bearer ${this.apiKey}`
            },
            timeout: 30000
        });

        return response.data;
    }

    parseResponse(response) {
        const content = response.choices?.[0]?.message?.content;
        return JSON.parse(content);
    }
}
```

**Java 迁移代码**：

```java
package com.insight.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OpenRouterService {

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OpenRouterService() {
        this.objectMapper = new ObjectMapper();
        this.restClient = RestClient.builder()
                .baseUrl(apiUrl != null ? apiUrl : "https://openrouter.ai/api/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("HTTP-Referer", "https://github.com/jesse-yang/see-insight")
                .defaultHeader("X-Title", "See Insight (Java)")
                .build();
    }

    /**
     * 发送聊天完成请求
     * @param messages 消息列表
     * @param temperature 温度参数
     * @param maxTokens 最大令牌数
     * @param model 模型名称
     * @param reasoning 是否启用推理
     * @return API 响应
     */
    public Map<String, Object> chatCompletion(
            List<Map<String, String>> messages,
            Double temperature,
            Integer maxTokens,
            String model,
            Boolean reasoning) {

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model != null ? model : "deepseek/deepseek-chat");
        requestBody.put("messages", messages);
        requestBody.put("temperature", temperature != null ? temperature : 1.0);
        requestBody.put("max_tokens", maxTokens != null ? maxTokens : 2000);
        requestBody.put("response_format", Map.of("type", "json_object"));

        if (Boolean.TRUE.equals(reasoning)) {
            requestBody.put("reasoning", Map.of("enabled", true));
        }

        try {
            String response = restClient.post()
                    .uri("/chat/completions")
                    .body(requestBody)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        String errorBody = new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        throw new RuntimeException("API调用失败，状态码：" + res.getStatusCode() + "，响应：" + errorBody);
                    })
                    .body(String.class);

            return objectMapper.readValue(response, Map.class);
        } catch (RestClientResponseException e) {
            log.error("OpenRouter API Error: {}", e.getMessage());
            throw new RuntimeException("AI 服务请求失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("OpenRouter Request Error: {}", e.getMessage());
            throw new RuntimeException("AI 服务请求失败: " + e.getMessage());
        }
    }

    /**
     * 解析 API 响应
     * @param response API 响应对象
     * @return 解析后的 JSON 对象
     */
    public Map<String, Object> parseResponse(Map<String, Object> response) {
        try {
            Map<String, Object> choices = (Map<String, Object>) ((List<?>) response.get("choices")).get(0);
            Map<String, Object> message = (Map<String, Object>) choices.get("message");
            String content = (String) message.get("content");

            if (content == null || content.isEmpty()) {
                throw new RuntimeException("AI response is empty");
            }

            return objectMapper.readValue(content, Map.class);
        } catch (Exception e) {
            log.error("Parse Response Error: {}", e.getMessage());
            throw new RuntimeException("AI 响应解析失败: " + e.getMessage());
        }
    }
}
```

### 4.2 心理学提示词迁移

#### 迁移文件

`backend/utils/prompts.js` → `insight-java/util/prompts/Prompts.java`

#### 迁移内容

**Node.js 原始代码**（核心提示词模板）：

```javascript
const SYSTEM_PROMPT = (relationship) => `你是一名顶级的沟通心理学家和关系动力专家。你的任务是基于"${relationship}"这段关系背景，深度分析对话的心理结构。

请综合运用以下三个专业心理学模型进行多维分析：

### 1. 交互分析 (Transactional Analysis - TA) [权力与状态]
识别说话者当下的"自我状态" (Ego State)，判断权力流动...

### 2. 沟通四耳模型 (Four-Sides Model) [潜台词解码]
将核心语句拆解为四个维度...

### 3. 萨提亚冰山理论 (Satir Iceberg) [深层动机]
透过文字看到水下冰山...

请严格按照以下 JSON 格式返回分析结果：
{
  "subtext": { ... },
  "emotions": [ ... ],
  "powerBalance": { ... },
  "icebergAnalysis": { ... },
  "egoAnalysis": { ... },
  "gottmanCheck": [ ... ],
  "strategies": { ... },
  "atmosphere": "...",
  "analysisSummary": "..."
}`;
```

**Java 迁移代码**：

```java
package com.insight.util.prompts;

public class Prompts {

    /**
     * 生成分析系统提示词
     * @param relationship 关系背景
     * @return 完整的系统提示词
     */
    public static String getAnalysisSystemPrompt(String relationship) {
        return String.format("""
            你是一名顶级的沟通心理学家和关系动力专家。你的任务是基于"%s"这段关系背景，深度分析对话的心理结构。

            请综合运用以下三个专业心理学模型进行多维分析：

            ### 1. 交互分析 (Transactional Analysis - TA) [权力与状态]
            识别说话者当下的"自我状态" (Ego State)，判断权力流动：
            - **P (Parent)**:
              - *控制型父母 (Critical)*: 指责、命令、立规矩（高位）。
              - *养育型父母 (Nurturing)*: 照顾、安抚、纵容（高位）。
            - **A (Adult)**: 理性、客观、处理数据、非情绪化（平等）。
            - **C (Child)**:
              - *自由型儿童 (Free)*: 冲动、创造、直接表达需求（本能）。
              - *顺从型儿童 (Adapted)*: 讨好、道歉、看脸色（低位）。
              - *反抗型儿童 (Rebellious)*: 叛逆、顶嘴、消极对抗（低位反击）。

            ### 2. 沟通四耳模型 (Four-Sides Model) [潜台词解码]
            将核心语句拆解为四个维度：
            - **事实层面 (fact)**: 表面说了什么信息（客观复述）。
            - **自我宣示 (selfDisclosure)**: 说话者在表达什么感受或状态。
            - **关系层面 (relationship)**: 说话者如何定义与听者的关系。
            - **诉求层面 (appeal)**: 实际上希望听者做什么。

            ### 3. 萨提亚冰山理论 (Satir Iceberg) [深层动机]
            透过文字看到水下冰山：
            - **应对姿态 (copingStance)**: 指责、讨好、超理智、打岔、一致性。
            - **未被满足的期待 (expectations)**: 原本希望得到什么但没得到？
            - **渴望 (yearnings)**: 核心的心理需求（被爱、被接纳、安全感、独立）。

            ---

            请严格按照以下 JSON 格式返回分析结果（不要包含 Markdown 格式标记）：
            {
              "subtext": {
                "fact": "事实层面解读",
                "selfDisclosure": "自我宣示层面解读",
                "relationship": "关系层面解读",
                "appeal": "诉求层面解读"
              },
              "emotions": [
                {"label": "情绪标签", "value": 0-100, "color": "red|orange|safe|pink"}
              ],
              "powerBalance": {
                "trend": "User高位|User低位|平等|权力斗争中",
                "description": "权力动态描述"
              },
              "icebergAnalysis": {
                "copingStance": "指责|讨好|超理智|打岔|一致性",
                "expectations": "未满足的期待",
                "yearnings": "深层渴望"
              },
              "egoAnalysis": {
                "state": "CP|NP|A|FC|AC",
                "description": "简述判断理由"
              },
              "gottmanCheck": [
                {"label": "批评|蔑视|辩解|筑墙", "severity": "高|中|低"}
              ],
              "strategies": {
                "soft": {
                  "name": "共情连接策略",
                  "analysis": "如何满足对方冰山下的渴望",
                  "suggestion": "具体话术示例"
                },
                "firm": {
                  "name": "自我分化策略",
                  "analysis": "如何调用成人(A)状态建立边界",
                  "suggestion": "具体话术示例"
                }
              },
              "atmosphere": "sunny|cloudy|fog|storm",
              "analysisSummary": "一句话核心洞察"
            }
            """, relationship);
    }
}
```

### 4.3 角色配置迁移

#### 迁移文件

`backend/data/dojoConfig.js` → `insight-java/config/DojoConfig.java`

#### 迁移内容

**Node.js 原始配置**：

```javascript
const CHARACTERS = {
    'controller': {
        id: 'controller',
        name: '控制型人格 (The Controller)',
        description: '极度自信、喜欢指手画脚...',
        traits: ['强势', '贬低', '命令口吻', '自以为是'],
        opening: '你怎么现在才来？...'
    },
    // ... 其他角色
};

const SCENARIOS = {
    'refuse_loan': {
        id: 'refuse_loan',
        name: '拒绝借钱',
        description: '你的老同学找你借5万块钱...',
        difficulty: 'Hard',
        character_base: 'controller',
        opening: '老同学，最近手头有点紧...'
    }
};
```

**Java 迁移代码**：

```java
package com.insight.config;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Data
public class DojoConfig {

    private Map<String, Character> characters;
    private Map<String, Scenario> scenarios;

    @Data
    public static class Character {
        private String id;
        private String name;
        private String description;
        private List<String> traits;
        private String opening;
    }

    @Data
    public static class Scenario {
        private String id;
        private String name;
        private String description;
        private String difficulty;
        private String characterBase;
        private String opening;
    }

    /**
     * 初始化默认配置
     */
    @jakarta.annotation.PostConstruct
    public void initDefaultConfig() {
        if (characters == null) {
            characters = Map.of(
                "controller", new Character("controller", "控制型人格 (The Controller)",
                    "极度自信、喜欢指手画脚、贬低用户的判断力、对用户的时间和社交有强烈的掌控欲。",
                    List.of("强势", "贬低", "命令口吻", "自以为是"),
                    "你怎么现在才来？我都等你半天了，你的时间观念就这么差吗？"),
                "avoidant", new Character("avoidant", "回避型人格 (The Avoider)",
                    "总是顾左右而言他，逃避冲突，冷暴力，不正面回答问题，情感疏离。",
                    List.of("闪烁其词", "冷淡", "转移话题", "沉默"),
                    "嗯...再说吧，我现在不想聊这个，很累。"),
                "pleaser", new Character("pleaser", "讨好型人格 (The People Pleaser)",
                    "毫无底线地同意，但事后可能抱怨，或者让人觉得虚伪，害怕得罪人，没有主见。",
                    List.of("过度道歉", "随波逐流", "虚假赞同", "小心翼翼"),
                    "啊，好的好的，都听你的，我没意见，只要你开心就好。"),
                "narcissist", new Character("narcissist", "自恋型人格 (The Narcissist)",
                    "话题永远围绕自己，贬低他人成就，渴望赞美，认为自己是宇宙中心，缺乏同理心。",
                    List.of("自我吹嘘", "打断", "寻求关注", "傲慢"),
                    "你知道吗？今天所有人都在夸我刚做的那个项目，简直完美。对了，你刚才说什么来着？"),
                "mother_in_law", new Character("mother_in_law", "挑剔岳母/婆婆 (The Critic)",
                    "总是能在鸡蛋里挑骨头，言语刻薄，拿你和别人比较，对你的生活习惯指手画脚。",
                    List.of("挑剔", "比较", "唠叨", "干涉"),
                    "哎哟，这地怎么扫的？角落里全是灰。当初我就说让小李找个勤快点的..."),
                "boss", new Character("boss", "裁员老板 (The Hatchet Man)",
                    "语气冷淡，官腔，暗示性强，试图让你主动辞职或接受不公平待遇，施加职场压力。",
                    List.of("冷漠", "官方辞令", "施压", "暗示"),
                    "小王啊，最近公司的经济状况你也知道，我们可能需要对组织架构做一些\"优化\"。")
            );
        }

        if (scenarios == null) {
            scenarios = Map.of(
                "refuse_loan", new Scenario("refuse_loan", "拒绝借钱",
                    "你的老同学找你借5万块钱，理由含糊不清。你的目标是坚决拒绝，但尽量不撕破脸。",
                    "Hard", "controller",
                    "老同学，最近手头有点紧，你看咱们这关系，借我5万周转一下呗？下个月肯定还！"),
                "ask_raise", new Scenario("ask_raise", "要求加薪",
                    "你这一年业绩很好，但老板一直在画饼。你的目标是争取到至少20%的涨幅。",
                    "Hard", "boss",
                    "来，坐。最近工作表现不错，不过公司今年预算确实很紧啊...")
            );
        }
    }
}
```

### 4.4 分析功能迁移

#### 迁移文件

`backend/routes/analyze.js` → `insight-java/controller/AnalyzeController.java`

#### API 对照

| 项目 | Node.js | Java |
|------|---------|------|
| 端点 | `POST /insight/analyze` | `POST /api/analyze` |
| 请求参数 | `content`, `relationship` | 请求体 JSON |
| 响应格式 | `{ result: { ... } }` | `ResultBean` |

#### Java 迁移代码

```java
package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.service.AnalyzeService;
import com.insight.util.prompts.Prompts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analyze")
@Slf4j
@RequiredArgsConstructor
public class AnalyzeController {

    private final AnalyzeService analyzeService;

    /**
     * 社交对话深度分析
     *
     * @param request 请求体
     *               {
     *                 "content": "对话内容",
     *                 "relationship": "关系背景（可选，默认'一般人际关系'）"
     *               }
     * @return 分析结果
     */
    @PostMapping
    public ResultBean analyze(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String relationship = request.getOrDefault("relationship", "一般人际关系");

        if (content == null || content.isBlank()) {
            return new ResultBean("400", "内容不能为空", null);
        }

        if (content.length() > 10000) {
            return new ResultBean("400", "内容长度不能超过 10000 字符", null);
        }

        try {
            log.info("Analyze request - relationship: {}, content length: {}",
                relationship, content.length());

            // 生成系统提示词
            String systemPrompt = Prompts.getAnalysisSystemPrompt(relationship);

            // 调用分析服务
            Map<String, Object> result = analyzeService.analyze(
                systemPrompt,
                content
            );

            log.info("Analyze completed successfully");
            return new ResultBean("200", "success", result);

        } catch (Exception e) {
            log.error("Analyze failed: {}", e.getMessage(), e);
            return new ResultBean("500", "分析失败: " + e.getMessage(), null);
        }
    }
}
```

**AnalyzeService.java**：

```java
package com.insight.service;

import com.insight.service.OpenRouterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyzeService {

    private final OpenRouterService openRouterService;

    private static final String@Slf4j
 DEFAULT_MODEL = "deepseek/deepseek-chat";
    private static final Double DEFAULT_TEMPERATURE = 1.0;
    private static final Integer DEFAULT_MAX_TOKENS = 2000;

    /**
     * 执行对话分析
     *
     * @param systemPrompt 系统提示词
     * @param userMessage 用户消息
     * @return 分析结果
     */
    public Map<String, Object> analyze(String systemPrompt, String userMessage) {
        // 构建消息列表
        List<Map<String, String>> messages = List.of(
            Map.of("role", "system", "content", systemPrompt),
            Map.of("role", "user", "content", userMessage)
        );

        // 调用 AI 服务
        Map<String, Object> response = openRouterService.chatCompletion(
            messages,
            DEFAULT_TEMPERATURE,
            DEFAULT_MAX_TOKENS,
            DEFAULT_MODEL,
            true  // 启用 reasoning
        );

        // 解析响应
        return openRouterService.parseResponse(response);
    }
}
```

### 4.5 演练场功能迁移

#### 迁移文件

`backend/routes/dojo.js` → `insight-java/controller/DojoController.java`

#### API 对照

| 项目 | Node.js | Java |
|------|---------|------|
| 聊天端点 | `POST /insight/dojo/chat` | `POST /api/dojo/chat` |
| 配置端点 | `GET /insight/dojo/config` | `GET /api/dojo/config` |
| 请求参数 | `messages`, `characterId`, `scenarioId` | 请求体 JSON |
| 响应格式 | `{ reply, feedback: { score, analysis, suggestion } }` | `ResultBean` |

#### Java 迁移代码

```java
package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.config.DojoConfig;
import com.insight.service.DojoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dojo")
@Slf4j
@RequiredArgsConstructor
public class DojoController {

    private final DojoService dojoService;
    private final DojoConfig dojoConfig;

    /**
     * 获取演练场配置（角色和剧本列表）
     *
     * @return 配置信息
     */
    @GetMapping("/config")
    public ResultBean getConfig() {
        try {
            Map<String, Object> config = Map.of(
                "characters", dojoConfig.getCharacters(),
                "scenarios", dojoConfig.getScenarios()
            );
            return new ResultBean("200", "success", config);
        } catch (Exception e) {
            log.error("Get dojo config failed: {}", e.getMessage(), e);
            return new ResultBean("500", "获取配置失败: " + e.getMessage(), null);
        }
    }

    /**
     * 社交演练场对话
     *
     * @param request 请求体
     *               {
     *                 "messages": [
     *                   {"role": "user", "content": "消息内容", "reasoning_details": {...}}
     *                 ],
     *                 "characterId": "角色ID（可选）",
     *                 "scenarioId": "剧本ID（可选）"
     *               }
     * @return 对话结果
     */
    @PostMapping("/chat")
    public ResultBean chat(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> messages = (List<Map<String, Object>>) request.get("messages");
            String characterId = (String) request.get("characterId");
            String scenarioId = (String) request.get("scenarioId");

            if (messages == null || messages.isEmpty()) {
                return new ResultBean("400", "消息历史不能为空", null);
            }

            log.info("Dojo chat request - characterId: {}, scenarioId: {}, messages: {}",
                characterId, scenarioId, messages.size());

            // 调用演练场服务
            Map<String, Object> result = dojoService.chat(messages, characterId, scenarioId);

            log.info("Dojo chat completed successfully");
            return new ResultBean("200", "success", result);

        } catch (Exception e) {
            log.error("Dojo chat failed: {}", e.getMessage(), e);
            return new ResultBean("500", "对话失败: " + e.getMessage(), null);
        }
    }
}
```

**DojoService.java**：

```java
package com.insight.service;

import com.insight.config.DojoConfig;
import com.insight.util.prompts.DojoPrompts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class DojoService {

    private final OpenRouterService openRouterService;
    private final DojoConfig dojoConfig;

    private static final String DEFAULT_MODEL = "deepseek/deepseek-chat";
    private static final Double DEFAULT_TEMPERATURE = 0.8;
    private static final Integer DEFAULT_MAX_TOKENS = 1000;

    /**
     * 执行演练场对话
     *
     * @param messages    消息历史
     * @param characterId 角色ID
     * @param scenarioId  剧本ID
     * @return 对话结果
     */
    public Map<String, Object> chat(
            List<Map<String, Object>> messages,
            String characterId,
            String scenarioId) {

        // 获取角色配置
        DojoConfig.Character character = getCharacter(characterId, scenarioId);

        // 生成系统提示词
        String systemPrompt = DojoPrompts.getChatSystemPrompt(character, scenarioId, dojoConfig);

        // 格式化消息
        List<Map<String, String>> formattedMessages = formatMessages(messages);

        // 调用 AI 服务
        Map<String, Object> response = openRouterService.chatCompletion(
            formattedMessages,
            DEFAULT_TEMPERATURE,
            DEFAULT_MAX_TOKENS,
            DEFAULT_MODEL,
            true
        );

        // 解析响应
        Map<String, Object> result = openRouterService.parseResponse(response);

        // 提取 reasoning_details（如果有）
        extractReasoningDetails(response, result);

        return result;
    }

    private DojoConfig.Character getCharacter(String characterId, String scenarioId) {
        // 先检查剧本
        if (scenarioId != null && dojoConfig.getScenarios() != null) {
            DojoConfig.Scenario scenario = dojoConfig.getScenarios().get(scenarioId);
            if (scenario != null && scenario.getCharacterBase() != null) {
                return dojoConfig.getCharacters().get(scenario.getCharacterBase());
            }
        }
        // 再检查角色
        if (characterId != null && dojoConfig.getCharacters() != null) {
            DojoConfig.Character character = dojoConfig.getCharacters().get(characterId);
            if (character != null) {
                return character;
            }
        }
        // 默认使用 controller
        return dojoConfig.getCharacters().get("controller");
    }

    private List<Map<String, String>> formatMessages(List<Map<String, Object>> messages) {
        List<Map<String, String>> formatted = new ArrayList<>();
        for (Map<String, Object> msg : messages) {
            String role = (String) msg.get("role");
            String content = (String) msg.get("content");
            if (role != null && content != null) {
                formatted.add(Map.of("role", role, "content", content));
            }
        }
        return formatted;
    }

    @SuppressWarnings("unchecked")
    private void extractReasoningDetails(Map<String, Object> response, Map<String, Object> result) {
        try {
            Map<String, Object> choices = (Map<String, Object>) ((List<?>) response.get("choices")).get(0);
            Map<String, Object> message = (Map<String, Object>) choices.get("message");
            Object reasoningDetails = message.get("reasoning_details");
            if (reasoningDetails != null) {
                result.put("reasoning_details", reasoningDetails);
            }
        } catch (Exception e) {
            log.debug("Could not extract reasoning details: {}", e.getMessage());
        }
    }
}
```

**DojoPrompts.java**（演练场提示词）：

```java
package com.insight.util.prompts;

import com.insight.config.DojoConfig;

public class DojoPrompts {

    public static String getChatSystemPrompt(DojoConfig.Character character, String scenarioId, DojoConfig config) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你现在是一个名为\"社交演练场\"的模拟系统。你的任务是扮演一个特定的负面人格，并对用户的回复做出反应。\n\n");

        prompt.append(String.format("当前人设：【%s】\n", character.getName()));
        prompt.append(String.format("人设描述：%s\n", character.getDescription()));
        prompt.append(String.format("人设特点：%s\n", String.join("、", character.getTraits())));

        // 剧本上下文
        if (scenarioId != null && config.getScenarios() != null) {
            DojoConfig.Scenario scenario = config.getScenarios().get(scenarioId);
            if (scenario != null) {
                prompt.append(String.format("\n当前剧本：【%s】\n", scenario.getName()));
                prompt.append(String.format("剧本任务：%s\n", scenario.getDescription()));
            }
        }

        prompt.append("""
            交互规则：
            1. 你的回复必须完全符合人设，语气必须体现人设特点。
            2. 情绪压力机制：如果用户表现退缩或讨好，你必须变得更加强势和得寸进尺；如果用户表现出"温和而坚定"的底线，你可以尝试施压但最终表现出不得不接受的态度。
            3. 你必须同时提供一个"系统反馈"，分析用户刚才那句话的质量。

            请严格按照以下 JSON 格式返回：
            {
              "reply": "你作为角色给出的回复内容",
              "feedback": {
                "score": 1-100 (用户回复的得分，100为完美设立底线),
                "analysis": "对用户回复的点评",
                "suggestion": "如果重来一次，用户可以怎么说会更好？"
              }
            }

            始终使用简体中文回答。
            """);

        return prompt.toString();
    }
}
```

---

## 5. 基础设施迁移

### 5.1 速率限制

#### 迁移文件

`backend/middleware/rateLimiter.js` → `insight-java/config/RateLimitInterceptor.java`

#### Java 迁移代码

```java
package com.insight.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;

@Component
@Slf4j
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final String RATE_LIMIT_PREFIX = "ratelimit:";
    private static final int MAX_REQUESTS = 100;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final StringRedisTemplate redisTemplate;

    public RateLimitInterceptor(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String ip = getClientIp(request);
        String key = RATE_LIMIT_PREFIX + ip;

        try {
            Long currentCount = redisTemplate.opsForValue().increment(key);

            if (currentCount == null) {
                return true;
            }

            if (currentCount == 1) {
                redisTemplate.expire(key, WINDOW);
            }

            if (currentCount > MAX_REQUESTS) {
                log.warn("Rate limit exceeded for IP: {}", ip);
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"code\":\"429\",\"message\":\"请求过于频繁，请稍后再试\"}");
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("Rate limit check failed: {}", e.getMessage());
            // Redis 故障时放行
            return true;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
```

**注册拦截器**（WebConfig.java）：

```java
package com.insight.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor rateLimitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/health", "/api/users/login", "/api/users/register");
    }
}
```

### 5.2 输入验证

#### 迁移内容

使用 Spring 的 Bean Validation 注解替代 express-validator。

**Node.js 原始验证**：

```javascript
// backend/routes/analyze.js
router.post('/',
    body('content')
        .notEmpty().withMessage('内容不能为空')
        .isLength({ max: 10000 }).withMessage('内容长度不能超过 10000 字符'),
    body('relationship').optional().isString(),
    validateRequest,
    asyncHandler(async (req, res) => { ... })
);
```

**Java 迁移**：

```java
// 使用 @Valid 注解 + DTO 类

@Data
public class AnalyzeRequest {
    @NotBlank(message = "内容不能为空")
    @Size(max = 10000, message = "内容长度不能超过 10000 字符")
    private String content;

    @Size(max = 100, message = "关系描述不能超过 100 字符")
    private String relationship;
}

@PostMapping
public ResultBean analyze(@Valid @RequestBody AnalyzeRequest request, BindingResult result) {
    if (result.hasErrors()) {
        String message = result.getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return new ResultBean("400", message, null);
    }
    // ...
}
```

### 5.3 错误处理

#### 迁移文件

`backend/middleware/errorHandler.js` → `insight-java/exception/GlobalExceptionHandler.java`

#### Java 迁移代码

```java
package com.insight.exception;

import com.insight.common.ResultBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 通用业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResultBean handleBusinessException(BusinessException e) {
        log.warn("Business exception: {}", e.getMessage());
        return new ResultBean("400", e.getMessage(), null);
    }

    /**
     * 参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultBean handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        log.warn("Validation error: {}", message);
        return new ResultBean("400", message, null);
    }

    /**
     * 404 异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResultBean handleNotFoundException(NoHandlerFoundException e) {
        log.warn("Resource not found: {}", e.getRequestURL());
        return new ResultBean("404", "请求的资源未找到", null);
    }

    /**
     * AI 服务异常
     */
    @ExceptionHandler(AiServiceException.class)
    public ResultBean handleAiServiceException(AiServiceException e) {
        log.error("AI service error: {}", e.getMessage());
        return new ResultBean("500", "AI 服务暂时不可用，请稍后再试", null);
    }

    /**
     * 其他未捕获异常
     */
    @ExceptionHandler(Exception.class)
    public ResultBean handleGenericException(Exception e) {
        log.error("Unexpected error: {}", e.getMessage(), e);
        return new ResultBean("500", "服务器内部错误，请稍后再试", null);
    }

    /**
     * 自定义业务异常
     */
    public static class BusinessException extends RuntimeException {
        public BusinessException(String message) {
            super(message);
        }
    }

    /**
     * AI 服务异常
     */
    public static class AiServiceException extends RuntimeException {
        public AiServiceException(String message) {
            super(message);
        }
    }
}
```

---

## 6. 前端配置变更

### 6.1 API baseURL 修改

#### 文件位置

`frontend/src/services/axiosInstance.js`

#### 修改前

```javascript
const baseURL = import.meta.env.VITE_API_BASE_URL || '/insight';
```

#### 修改后

```javascript
// 迁移到 Java 后端
const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:9080/api';
```

### 6.2 代理配置更新

#### 文件位置

`frontend/vite.config.js`

#### 添加代理配置

```javascript
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:9080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
});
```

### 6.3 API 端点映射

| 功能 | Node.js 端点 | Java 端点 |
|------|-------------|-----------|
| 对话分析 | `POST /insight/analyze` | `POST /api/analyze` |
| 演练对话 | `POST /insight/dojo/chat` | `POST /api/dojo/chat` |
| 演练配置 | `GET /insight/dojo/config` | `GET /api/dojo/config` |
| 健康检查 | `GET /insight/health` | `GET /api/health` |

### 6.4 验证步骤

1. **启动 Java 服务**
   ```bash
   cd insight-java
   mvn spring-boot:run
   ```

2. **测试 API 端点**
   ```bash
   # 健康检查
   curl http://localhost:9080/api/health

   # 分析功能
   curl -X POST http://localhost:9080/api/analyze \
     -H "Content-Type: application/json" \
     -d '{"content": "测试消息", "relationship": "同事"}'

   # 演练配置
   curl http://localhost:9080/api/dojo/config
   ```

3. **更新前端环境变量**
   ```bash
   # frontend/.env.local
   VITE_API_BASE_URL=http://localhost:9080/api
   ```

---

## 7. 移除 Node.js 后端

### 7.1 目录删除

```bash
# 删除 backend 目录
rm -rf backend/

# 确认删除
ls -la
# 应不再显示 backend/ 目录
```

### 7.2 npm 脚本更新

#### 修改 `package.json`

```json
{
  "scripts": {
    "dev:frontend": "cd frontend && npm run dev",
    "dev:backend": "cd insight-java && mvn spring-boot:run",
    "dev": "concurrently \"npm run dev:frontend\" \"npm run dev:backend\"",
    "install:all": "npm install && cd frontend && npm install",
    "build": "cd frontend && npm run build"
  }
}
```

### 7.3 文档更新

| 文档 | 更新内容 |
|------|----------|
| `README.md` | 移除 Node.js 后端描述，更新技术架构图 |
| `AGENTS.md` | 更新后端相关说明 |
| `API_DOCUMENTATION.md` | 迁移 API 端点文档 |

### 7.4 README.md 更新示例

```markdown
## 🛠 技术架构

- **前端框架**：Vue 3 + Vite + Tailwind CSS 4
- **后端框架**：Spring Boot 3.x (Java 17+)
- **状态管理**：Pinia
- **路由系统**：Vue Router 4
- **AI 引擎**：OpenRouter (DeepSeek-V3)
- **移动端**：Capacitor (Android)

## 📁 项目结构

```
See/
├── frontend/                # Vue 3 前端应用
│   └── src/
├── insight-java/           # Spring Boot 后端
│   └── src/main/
├── android/                 # Capacitor Android 项目
└── package.json
```
```

---

## 8. 测试指南

### 8.1 单元测试

#### 分析服务测试

```java
package com.insight.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AnalyzeServiceTest {

    @Autowired
    private AnalyzeService analyzeService;

    @Test
    void testAnalyze() {
        String systemPrompt = "你是一个智能助手";
        String userMessage = "你好，我想了解这个产品的功能";

        assertDoesNotThrow(() -> {
            Map<String, Object> result = analyzeService.analyze(systemPrompt, userMessage);
            assertNotNull(result);
        });
    }
}
```

#### 演练场服务测试

```java
package com.insight.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DojoServiceTest {

    @Autowired
    private DojoService dojoService;

    @Test
    void testChat() {
        List<Map<String, Object>> messages = List.of(
            Map.of("role", "user", "content", "你好")
        );

        assertDoesNotThrow(() -> {
            Map<String, Object> result = dojoService.chat(messages, "controller", null);
            assertNotNull(result);
            assertNotNull(result.get("reply"));
            assertNotNull(result.get("feedback"));
        });
    }
}
```

### 8.2 集成测试

#### API 端点测试

```java
package com.insight.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("200"));
    }

    @Test
    void testAnalyzeEndpoint() throws Exception {
        String requestBody = """
            {
                "content": "测试消息",
                "relationship": "同事"
            }
            """;

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("200"))
            .andExpect(jsonPath("$.data").exists());
    }
}
```

### 8.3 端到端测试

使用前端测试框架验证完整流程：

```javascript
// frontend/__tests__/api.spec.js
import { describe, it, expect } from 'vitest';

describe('API Integration', () => {
  it('should analyze conversation', async () => {
    const response = await fetch('http://localhost:9080/api/analyze', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        content: '测试消息',
        relationship: '同事'
      })
    });

    expect(response.ok).toBe(true);
    const data = await response.json();
    expect(data.code).toBe('200');
  });
});
```

---

## 9. 回滚方案

### 9.1 回滚触发条件

- Java 后端 API 响应错误率超过 10%
- 核心功能（分析、演练）无法正常使用
- 性能下降超过 50%

### 9.2 回滚步骤

1. **恢复前端配置**
   ```bash
   # 还原 axiosInstance.js
   git checkout frontend/src/services/axiosInstance.js

   # 还原 vite.config.js
   git checkout frontend/vite.config.js
   ```

2. **恢复 Node.js 后端**
   ```bash
   # 恢复 backend 目录
   git checkout backend/

   # 更新 npm 依赖
   cd backend && npm install
   ```

3. **更新 package.json**
   ```json
   {
     "scripts": {
       "dev:backend": "cd backend && node index.js"
     }
   }
   ```

4. **验证回滚**
   ```bash
   npm run dev
   # 确认前端能正常调用 /insight/* 端点
   ```

### 9.3 备份策略

迁移前执行：

```bash
# 备份当前状态
git tag migration-backup-$(date +%Y%m%d)

# 备份 Node.js 后端（如果需要保留）
cp -r backend backend-backup-$(date +%Y%m%d)
```

---

## 10. 附录

### A. API 对照表

#### 分析功能

| 项目 | Node.js | Java |
|------|---------|------|
| 端点 | `POST /insight/analyze` | `POST /api/analyze` |
| 请求头 | Content-Type: application/json | Content-Type: application/json |
| 请求体 | `{ "content": "...", "relationship": "..." }` | `{ "content": "...", "relationship": "..." }` |
| 成功响应 | `{ "code": "200", "message": "分析完成", "result": {...} }` | `{ "code": "200", "message": "success", "data": {...} }` |
| 错误响应 | `{ "code": "400", "message": "..." }` | `{ "code": "400", "message": "..." }` |

#### 演练场功能

| 项目 | Node.js | Java |
|------|---------|------|
| 聊天端点 | `POST /insight/dojo/chat` | `POST /api/dojo/chat` |
| 配置端点 | `GET /insight/dojo/config` | `GET /api/dojo/config` |
| 请求体 | `{ "messages": [...], "characterId": "...", "scenarioId": "..." }` | `{ "messages": [...], "characterId": "...", "scenarioId": "..." }` |
| 响应格式 | `{ "reply": "...", "feedback": {...} }` | `{ "reply": "...", "feedback": {...} }` |

### B. 配置文件示例

#### application.yml（Java）

```yaml
spring:
  ai:
    openai:
      api-key: ${DEEPSEEK_API_KEY}
      base-url: https://api.deepseek.com/v1
  mvc:
    pathmatch:
      matching-strategy: ant_path_matcher

deepseek:
  api:
    key: ${DEEPSEEK_API_KEY}
    url: https://api.deepseek.com

server:
  port: ${SERVER_PORT:9080}

logging:
  level:
    com.insight: DEBUG
```

#### vite.config.js（前端）

```javascript
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:9080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
});
```

### C. 常见问题

#### Q1: Java 后端启动失败？

**A**: 检查以下配置：
- JDK 版本是否为 17+
- Redis 服务是否运行
- application.yml 中 API Key 是否正确
- 端口 9080 是否被占用

```bash
# 检查端口占用
lsof -i :9080

# 检查 Redis
redis-cli ping
```

#### Q2: AI 响应为空？

**A**: 可能原因：
- API Key 无效或余额不足
- 网络连接问题
- 请求格式错误

```bash
# 测试 API Key
curl https://api.deepseek.com/v1/chat/completions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_API_KEY" \
  -d '{"model":"deepseek-chat","messages":[{"role":"user","content":"hello"}]}'
```

#### Q3: 前端请求 404？

**A**: 检查：
- Java 服务是否启动
- 代理配置是否正确
- 端点路径是否匹配（`/api/analyze` vs `/insight/analyze`）

#### Q4: 速率限制误拦截？

**A**: 检查 Redis 连接和拦截器配置。开发环境可暂时禁用：

```java
// WebConfig.java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    // 开发环境禁用速率限制
    if (!"production".equals(System.getenv("ENV"))) {
        return;
    }
    registry.addInterceptor(rateLimitInterceptor)...
}
```

### D. 迁移检查清单

- [ ] Java 环境配置完成（JDK、Maven、Redis）
- [ ] OpenRouter 服务封装完成
- [ ] 心理学提示词迁移完成
- [ ] 角色配置迁移完成
- [ ] AnalyzeController 实现并测试
- [ ] DojoController 实现并测试
- [ ] 速率限制实现
- [ ] 全局异常处理配置
- [ ] 前端 axios baseURL 更新
- [ ] 前端代理配置更新
- [ ] package.json 脚本更新
- [ ] 文档更新（README、API 文档）
- [ ] backend 目录删除
- [ ] 完整端到端测试通过
- [ ] 回滚方案测试通过

---

**文档结束**

如有问题，请联系项目维护团队或提交 Issue。
