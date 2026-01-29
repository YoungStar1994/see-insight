# See Insight - 详细开发指南

本文档为 See Insight 项目提供全面的开发指导，涵盖项目结构、开发流程、代码规范、API 集成和部署等各个方面。无论您是刚加入项目的新成员，还是需要复习开发细节的资深开发者，本指南都将为您提供必要的参考信息。

## 项目概述与背景

See Insight 是一款 AI 驱动的社交关系深度分析与演练平台，致力于帮助用户解码社交对话背后的潜台词，并在安全的虚拟环境中进行社交口才演练。项目采用前后端分离架构，前端使用 Vue 3 + Vite 构建现代化的响应式界面，后端使用 Spring Boot 3 + Java 21 提供企业级 API 服务，AI 能力通过 OpenRouter API 集成 DeepSeek-V3 模型实现。

项目的核心价值在于将复杂的人工智能分析能力与用户友好的界面相结合，让普通用户也能轻松获得专业的社交分析服务。通过关系透镜功能，用户可以输入对话文本，获得深度分析结果，包括情感识别、意图推断、权力关系评估和风险预警。社交演练场功能则提供了角色扮演式的对话练习环境，AI 会扮演不同性格特征的角色（控制型、回避型、讨好型、自恋型、挑剔岳母、裁员老板）与用户进行实时互动，并给予评分和反馈。数据仪表盘功能追踪使用记录，帮助用户可视化社交能力提升过程。

后端采用 Spring Boot 3 构建，使用 Java 21，集成 MySQL 8.0 数据库和 Redis 缓存。支持用户注册登录（手机号、微信）、短信验证码、图形验证码、OCR 图像识别等功能。AI 调用通过 OpenRouter 或 DeepSeek API 实现。

项目采用 MIT 开源许可证，欢迎社区贡献。

## 项目结构详解

项目的目录结构经过精心设计，以确保代码的组织性和可维护性。理解这个结构是高效开发的第一步。

### 根目录结构

项目的根目录包含了多个重要的配置文件和子目录。`frontend/` 目录包含 Vue 3 前端应用的完整源代码。`backend/` 目录包含 Express 后端服务的代码。`dist/` 目录是前端构建输出的目标位置。`AGENTS.md` 文件为 AI 代理提供开发指导。`.env` 文件用于存储敏感的环境变量。`package.json` 是 npm 项目的根配置文件，定义了跨前后端的脚本命令。

### 前端目录结构

前端应用采用模块化的目录结构，将不同类型的代码组织在对应的目录中。`frontend/src/` 是源代码的主目录，包含了所有应用代码。

`frontend/src/features/` 目录是功能模块的核心区域，采用特性驱动的组织方式。每个功能模块（如 dashboard、decoder、dojo）都有自己的子目录，包含视图组件、子组件目录和 API 服务文件。这种组织方式使得相关代码保持紧密耦合，便于维护和理解。例如，`decoder/` 目录下包含 `DecoderView.vue` 视图文件、`components/` 子组件目录和 API 调用逻辑。

`frontend/src/views/` 目录存放通用页面，如 `LoginView.vue`。

`frontend/src/router/` 目录存放 Vue Router 路由配置，定义了应用的路由结构和导航逻辑。

`frontend/src/stores/` 目录存放 Pinia 状态管理文件，包括应用状态、解码器状态和演练场状态等。

`frontend/src/services/` 目录存放统一管理的 API 服务层，封装了与后端的所有 HTTP 通信。

`frontend/src/components/` 目录存放可复用的 UI 组件，这些组件遵循单一职责原则。组件使用 Vue 3 的 `<script setup>` 语法，这是官方推荐的 Composition API 写法。

`frontend/src/layouts/` 目录存放页面布局组件，使用 `MainLayout.vue` 作为主布局，包含侧边栏、顶部导航和移动端底部导航等通用 UI 元素。

`frontend/src/utils/` 目录存放工具函数，这些函数应该是纯函数，可以在项目的任何地方复用。

`frontend/src/assets/` 目录存放静态资源，如图片、字体等。

`frontend/android/` 目录是通过 Capacitor 生成的原生 Android 项目，用于将 Web 应用打包为移动端应用。

### 后端目录结构

后端服务采用 Spring Boot 分层架构，将不同职责的代码组织在对应的目录中。

`backend/src/main/java/com/insight/DemoApplication.java` 是应用的入口文件，负责启动 Spring Boot 应用。

`controller/` 目录存放 REST API 控制器，按功能模块划分：
- `InsightController.java` - 对话分析和社交演练场接口
- `UserController.java` - 用户认证和管理接口
- `AIController.java` - AI 通用接口

`service/` 目录存放业务逻辑服务：
- `AIService.java` - AI 对话和分析服务
- `UserService.java` - 用户业务逻辑
- `RedisService.java` - 缓存服务
- `SmsService.java` - 短信服务
- `WechatService.java` - 微信登录服务

`config/` 目录存放配置类：
- `CorsConfig.java` - 跨域配置
- `RateLimitConfig.java` - 速率限制配置
- `RedisConfig.java` - Redis 配置
- `DojoConfig.java` - 演练场角色和场景配置

`entity/` 目录存放 JPA 实体类，如 `User.java`。

`mapper/` 目录存放 MyBatis 映射接口和 XML 文件。

`util/` 目录存放工具类：
- `Prompts.java` - AI 提示词生成
- `OCRUtil.java` - OCR 图像识别

`common/` 目录存放通用类：
- `ResultBean.java` - 统一 API 响应封装

`exception/` 目录存放异常处理：
- `GlobalExceptionHandler.java` - 全局异常处理器

`src/test/` 目录存放测试文件，使用 JUnit 5 编写单元测试和集成测试。

## 开发环境搭建

### 系统要求

开发 See Insight 项目需要安装以下软件：

Node.js 版本应在 18.0 以上，推荐使用 20.x LTS 版本以获得最佳兼容性。项目已配置使用 npm 作为包管理器，同时也支持使用 yarn 或 pnpm。macOS 用户推荐使用 Homebrew 管理 Node.js 版本，Windows 用户可以从 Node.js 官网下载安装包，Linux 用户可以使用包管理器或 NodeSource 仓库进行安装。

Git 版本控制工具是必需的，用于代码版本管理和团队协作。建议使用 Git 2.0 以上版本。代码编辑器方面，推荐使用 VS Code，并安装官方推荐的 Vue 扩展、Tailwind CSS IntelliSense 和 ESLint 扩展，这些扩展能够提供智能代码补全、语法高亮和实时错误检查。

### 依赖安装

项目提供了便捷的脚本来安装所有依赖。在项目根目录运行以下命令：

```bash
npm run install:all
```

这个命令会依次安装根目录、前端和后端的依赖。如果需要分别安装某个部分的依赖，可以进入对应目录运行 `npm install`。前端依赖包括 Vue 3 框架、Vite 构建工具、Tailwind CSS 样式库、Lucide 图标库等。后端依赖包括 Express Web 框架、Axios HTTP 客户端、Helmet 安全中间件、CORS 跨域中间件和 Morgan HTTP 日志中间件。

### 环境变量配置

**后端配置** (`backend/src/main/resources/application.yml`):

```yaml
# OpenRouter API 配置
openrouter:
  api:
    key: ${OPENROUTER_API_KEY:your_key_here}
    url: https://openrouter.ai/api/v1
  model: deepseek/deepseek-chat

# DeepSeek API 配置（可选备用）
deepseek:
  api:
    key: ${DEEPSEEK_API_KEY:your_key_here}
    url: https://api.deepseek.com

# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/insight
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:password}
  # Redis 缓存配置
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}

# 服务器端口
server:
  port: 8080
```

请确保敏感信息（API 密钥、数据库密码）使用环境变量占位符 `${}`，并在服务器上设置实际值。生产环境的 `application.yml` 不应提交到版本控制。

### 前端环境变量配置

在 `frontend` 目录下，您可以创建 `.env.development` 文件来配置开发环境：

```env
# API 基础地址（Android 开发时需改为本机局域网 IP）
VITE_API_BASE_URL=http://localhost:9080/insight

# 是否使用模拟数据（true: 使用前端 Mock，不依赖后端；false: 连接真实后端）
VITE_USE_MOCK=true
```

### 启动开发服务器

开发时需要同时运行前端和后端服务器。项目提供了便捷的命令来同时启动两者：

```bash
npm run dev
```

这个命令使用 `concurrently` 工具并行启动两个开发服务器。前端服务器运行在 `http://localhost:5173`，后端服务器运行在 `http://localhost:9080`。前端开发服务器支持热模块替换（HMR），修改代码后会自动刷新浏览器，无需手动刷新。

如果只需要运行前端或后端，可以使用单独的命令：

```bash
npm run dev:frontend   # 仅前端
npm run dev:backend    # 仅后端
```

前端开发服务器还配置了代理，将 `/insight` 请求转发到后端服务器，解决了跨域问题。这意味着在开发时，前端代码中可以直接使用相对路径如 `/insight/analyze` 来调用后端 API。

## 前端开发指南

### Vue 3 组件开发规范

项目强制使用 `<script setup>` 语法编写 Vue 组件，这是 Vue 3 推荐的写法，相比传统的 Options API 更加简洁和直观。使用 `<script setup>` 时，组件的顶层变量和方法会自动暴露给模板，无需显式返回。Props 使用 `defineProps` 宏定义，事件使用 `defineEmits` 宏定义，响应式状态使用 `ref` 或 `reactive` 创建。

组件文件应该遵循单一职责原则，每个组件只负责一个明确的功能。UI 展示组件应该专注于视觉呈现，业务逻辑应该抽取到 composables 或 API 服务中。这种分离使得代码更易于测试和维护。

组件的命名采用 PascalCase 风格，如 `UserProfile.vue`、`ChatMessage.vue`、`AnalysisResult.vue`。文件名应该清晰表达组件的用途，避免使用缩写或模糊的命名。

### 组合式函数（Composables）

项目使用组合式函数来封装和复用组件逻辑。Composables 是使用 Vue 3 Composition API 创建的可复用函数，通常以 `use` 前缀命名，如 `useChatApi.js`、`useAnalysis.js`。这些函数封装了特定的业务逻辑和状态，可以在多个组件之间共享。

Composables 应该遵循以下设计原则：保持函数的小型和专注，每个 composable 只负责一个特定的功能；使用具名的导出函数，便于 IDE 自动补全和类型推断；处理异步操作时返回 Promise 或使用回调模式；妥善处理错误情况，不要静默失败。

### 样式与 Tailwind CSS

项目使用 Tailwind CSS 4 作为样式框架，配合 `@tailwindcss/vite` 插件使用。Tailwind CSS 提供了大量的实用工具类，可以直接在 HTML 中组合使用，无需编写自定义 CSS。

项目还使用了 `clsx` 和 `tailwind-merge` 两个工具库来处理动态类名。`clsx` 用于根据条件组合类名，`tailwind-merge` 用于合并具有相同属性的类名，确保后定义的类名优先级更高。

Glassmorphism（毛玻璃）效果是项目的标志性设计风格，通过 Tailwind 的 `backdrop-blur` 和 `bg-opacity` 工具类实现。例如，一个典型的毛玻璃卡片使用以下类名组合：`glass-card`（自定义类名，定义背景和边框）、`backdrop-blur-xl`（强模糊效果）、`bg-white/5`（半透明白色背景）。

### 响应式设计

项目需要同时支持桌面端和移动端设备。Tailwind CSS 的响应式前缀（如 `md:`、`lg:`）用于在不同屏幕尺寸下应用不同的样式。项目的断点设置遵循标准：默认样式面向移动设备，`md:` 对应平板设备（768px 以上），`lg:` 对应桌面设备（1024px 以上），`xl:` 对应大屏设备（1280px 以上）。

移动端特有的 UI 元素，如底部导航栏，使用 `hidden md:hidden` 和 `md:hidden` 类名组合来控制显示逻辑。底部导航栏在移动设备上显示，在桌面设备上隐藏（因为桌面端使用侧边栏）。

### 状态管理（Pinia）

项目使用 Pinia 作为状态管理解决方案。Pinia 是 Vue 官方推荐的状态管理库，相比 Vuex 更加简洁和类型友好。

项目的状态存储位于 `frontend/src/stores/` 目录，包含以下 store：
- `app.js` - 管理应用级状态，如当前激活的 Tab
- `decoder.js` - 管理关系透镜功能的状态，包括分析历史、当前结果
- `dojo.js` - 管理社交演练场的状态，包括聊天消息、用户输入

Pinia store 使用 defineStore 函数定义，支持使用 Vue 3 的 Composition API 风格的写法。每个 store 应该专注于一个特定的功能域，状态应该具有清晰的更新逻辑。

状态持久化通过 watch 函数实现自动同步到 localStorage，确保用户在刷新页面后状态不会丢失。

### 路由系统（Vue Router）

项目使用 Vue Router 4 进行客户端路由管理。路由配置位于 `frontend/src/router/index.js` 文件。

路由定义遵循以下规范：
- 使用懒加载语法（动态导入）按需加载页面组件，减少首屏加载时间
- 路由路径使用 kebab-case 风格，如 `/decoder`、`/dojo`、`/dashboard`
- 路由命名使用 camelCase，与路径对应，如 `decoder`、`dojo`、`dashboard`

页面组件通过 RouterView 组件渲染，布局组件（如 MainLayout）包裹 RouterView 提供统一的页面结构。

### 认证与授权

前端实现了完整的认证流程，包括：
- **手机号登录**：集成图形验证码校验，防止恶意请求。
- **第三方登录**：支持微信登录（目前为模拟）。
- **游客模式**：允许用户以游客身份快速体验。

认证状态通过 `stores/user.js` 管理，Token 持久化存储在 localStorage 中。API 请求会自动携带 Token（需在 axios 拦截器中配置）。

### API 服务封装

前端通过统一的服务层与后端通信。所有 API 调用封装在 `frontend/src/services/api.js` 文件中。这种封装使得 API 逻辑与 UI 逻辑分离，便于维护和测试。

API 服务使用 `fetch` 库发送 HTTP 请求。请求应该包含适当的错误处理，将错误信息转换为用户友好的消息或结构化的错误对象。

API 服务文件的命名采用 camelCase 风格，如 `api.js`。导出的函数应该清晰命名，如 `analyzeApi.analyze()`、`dojoApi.sendMessage()`。

## 后端开发指南

### Express 5 基础

后端使用 Spring Boot 3 框架，这是一个基于 Java 的企业级应用开发框架。Spring Boot 的核心概念包括控制器（Controller）、服务（Service）、数据访问层（Repository/Mapper）和配置类（Configuration）。

项目的入口文件 `backend/src/main/java/com/insight/DemoApplication.java` 负责启动 Spring Boot 应用。应用采用分层架构：
- **Controller 层**: 处理 HTTP 请求和响应
- **Service 层**: 实现业务逻辑
- **Mapper/Repository 层**: 数据访问
- **Config 层**: 配置类（跨域、限流、Redis 等）
- **Util 层**: 工具类（提示词、OCR 等）

### 路由设计

项目的 API 路由遵循 RESTful 设计原则。主要端点实现在 `InsightController.java` 中：

`POST /insight/analyze` 端点接收对话内容，返回深度分析结果。使用 `Prompts.getAnalysisSystemPrompt()` 生成系统提示词，调用 `AIService.analyzeText()` 进行处理。

`POST /insight/dojo/chat` 端点是社交演练场的聊天接口。根据 characterId 或 scenarioId 加载角色配置，生成系统提示词，调用 AI 服务获取角色回复和反馈。

`GET /insight/dojo/config` 端点返回演练场配置（角色和场景列表）。

`GET /insight/health` 端点是健康检查接口，返回服务状态和时间戳。

其他端点：
- `/api/users/*` - 用户认证相关（注册、登录、验证码）
- `/api/ai/chat` - AI 聊天补全

### 错误处理

后端实现了统一的错误处理机制。使用 `@RestControllerAdvice` 实现全局异常处理 (`GlobalExceptionHandler.java`)，捕获所有异常并转换为统一的 `ResultBean` 响应格式。

HTTP 状态码的使用遵循标准规范：400 表示客户端请求错误，401 表示未授权访问，403 表示禁止访问，404 表示资源不存在，500 表示服务器内部错误。日志记录使用 SLF4J + Logback，通过 `@Slf4j` 注解在类中注入日志实例。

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

### AI API 集成

后端通过 OpenRouter API 或 DeepSeek API 调用 AI 模型进行分析。所有 AI 相关请求都通过后端代理，确保 API 密钥不会暴露给前端。请求使用 `response_format: { type: "json_object" }` 参数，确保 AI 返回有效的 JSON 格式。

与 AI API 的交互流程：
1. **输入验证**: Controller 层验证请求参数
2. **构建请求**: Service 层构建包含系统提示和用户消息的请求体
3. **调用 AI**: 使用 `RestClient` 发送 POST 请求到 OpenRouter/DeepSeek API
4. **解析响应**: 使用 `ObjectMapper` 解析 JSON 响应
5. **返回结果**: 包装为 `ResultBean` 返回给前端

系统提示词定义在 `Prompts.java` 中，包括：
- **analyze**: 心理学分析提示词（TA 模型、四耳模型、冰山理论）
- **dojo**: 角色扮演提示词（控制型、回避型、讨好型等 6 种人格）

## API 集成说明

### OpenRouter/DeepSeek API 配置

项目支持两种 AI 服务提供商：
1. **OpenRouter**: 聚合多个 AI 模型的平台，支持 DeepSeek-V3
2. **DeepSeek**: 官方直连 API

API 密钥配置在 `backend/src/main/resources/application.yml`：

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

API 请求通过 `AIService.java` 封装，使用 Spring 的 `RestClient` 发送 HTTP 请求。完整示例请参见 `DEEPSEEK_API_GUIDE.md`。

### 对话分析 API

`POST /insight/analyze` 接口是对话分析功能的核心。请求需要包含对话历史，格式为消息数组，每个消息包含 `role`（"user" 或 "assistant"）和 `content`（消息内容）。响应包含以下字段：`subtext`（潜文本分析）、`emotions`（检测到的情感列表）、`powerBalance`（权力关系分析）、`flags`（风险标志列表）、`strategies`（建议策略）、`analysisSummary`（综合分析摘要）。

这个接口的温度参数设置为 0.7，在创造性和一致性之间取得平衡。温度值越高，输出越随机和创造性；温度值越低，输出越确定和一致。

### 社交演练场 API

`POST /insight/dojo/chat` 接口支持社交演练场的实时对话功能。与分析接口类似，请求包含对话历史。响应包含 `reply`（AI 角色的回复）和 `feedback`（即时反馈）。反馈对象包含 `score`（评分，0-100）、`analysis`（分析文本）和 `suggestion`（改进建议）。

这个接口的温度参数设置为 0.8，略高于分析接口，使对话更加自然和富有变化。AI 角色根据系统提示中定义的人格特征进行回复，模拟真实社交场景中的不同性格类型。

## 移动端开发

### Capacitor 集成

项目使用 Capacitor 将 Vue Web 应用打包为原生 Android 应用。Capacitor 是 Ionic 团队开发的跨平台框架，提供 Web 到原生的桥接能力。与其他方案相比，Capacitor 的优势在于保持了 Web 开发的灵活性，同时提供了原生应用的体验。

Capacitor 项目通过以下命令初始化：

```bash
cd frontend
npm install @capacitor/core @capacitor/cli @capacitor/android
npx cap init "See Insight" com.see.insight --web-dir dist
npx cap add android
```

初始化后，每次更新 Web 代码都需要执行构建和同步操作：

```bash
npm run build
npx cap sync
```

### Android 开发工作流

开发移动端功能时的工作流程如下：首先在开发服务器上开发和测试 Vue 代码；然后构建生产版本并同步到 Android 项目；在 Android Studio 中打开项目进行测试；完成测试后，构建 APK 文件进行分发。

构建调试 APK 的步骤：在 Android Studio 中连接设备或启动模拟器；点击工具栏的绿色运行按钮（▶️）安装调试 APK；查看 logcat 输出进行调试。构建正式版 APK 的步骤：选择菜单 Build → Generate Signed Bundle/APK...；选择 APK 选项；创建或选择签名密钥库；选择 release 变体；等待构建完成并在指定位置获取 APK 文件。

### 移动端适配注意事项

将 Web 应用打包为 Android 应用时，需要注意一些适配问题。屏幕尺寸和分辨率差异需要在 CSS 中使用响应式类名处理。触摸交互需要确保点击目标足够大（至少 44x44 像素）。输入框在移动端可能需要特殊处理，如防止自动缩放和调整软键盘弹出行为。原生导航栏的处理需要为底部固定元素留出空间。

项目已经对社交演练场等页面进行了移动端适配优化，包括调整内边距、字体大小、隐藏不必要的元素等。如果发现新的适配问题，可以按照以下思路解决：检查元素是否使用 `flex-shrink-0` 防止被压缩；检查容器是否正确使用 `flex-1` 填充剩余空间；检查固定定位的元素是否正确处理安全区域。

### Android 网络配置

在真机或模拟器上调试时，`localhost` 指向的是 Android 设备本身，而不是您的开发电脑。因此，无法直接使用 `http://localhost:3001` 访问后端 API。

**解决方案：**
1. 获取开发电脑的局域网 IP 地址（例如 `192.168.1.100`）。
2. 修改 `frontend/.env.development` 文件：
   ```env
   VITE_API_BASE_URL=http://192.168.1.100:9080/insight
   VITE_USE_MOCK=false
   ```
3. 重新运行 `npm run dev`（前端服务需要监听 0.0.0.0 或指定 Host）。

## 构建与部署

### 前端构建

前端生产构建使用以下命令：

```bash
npm run build
```

这个命令会调用 Vite 的构建功能，生成优化的静态文件。构建产物输出到 `frontend/dist/` 目录，包含压缩后的 JavaScript 和 CSS 文件、优化的图片资源，以及 `index.html` 入口文件。构建过程会自动处理代码分割、Tree Shaking 和资源内联等优化。

构建完成后，可以预览构建结果：

```bash
npm run preview
```

预览服务器会在本地启动，模拟生产环境的静态文件服务，用于最终验证构建结果。

## 代码规范与质量

### 代码风格指南

项目遵循一致的代码风格规范，以确保代码的可读性和可维护性。Vue 组件使用 `<script setup>` 语法和 Composition API。JavaScript 代码使用 camelCase 命名变量和函数，使用 PascalCase 命名组件和类，使用 UPPER_SNAKE_CASE 命名常量。

导入语句按以下顺序组织：首先导入 Node.js 内置模块，然后导入第三方包，最后导入本地相对路径模块。这种顺序使得导入关系一目了然，便于理解代码的依赖关系。

文件命名采用描述性的名称，使用适当的命名风格：组件文件使用 PascalCase（如 `UserProfile.vue`），JavaScript 文件使用 camelCase（如 `openRouterService.js`），配置文件使用 kebab-case（如 `vite.config.js`）。

### 错误处理规范

所有异步操作都必须包含适当的错误处理。使用 try-catch 块捕获异步函数中的异常，将错误信息记录到日志并返回用户友好的错误响应。错误响应不应该暴露敏感信息，如 API 密钥、文件路径或内部实现细节。

输入验证应该在处理函数的开头进行。验证所有必要参数的存在和格式，拒绝不合法的请求并返回 400 状态码和错误描述。这种防御性编程实践能够及早发现错误，减少调试时间。

### API 安全

API 密钥和其他敏感信息必须存储在环境变量中，绝不应该硬编码在源代码中。所有包含敏感信息的文件（如 `.env`）必须添加到 `.gitignore` 中，防止提交到版本控制。

AI API 调用必须通过后端代理，前端代码不能直接调用 OpenRouter API。这种架构设计确保了 API 密钥的安全，因为密钥只存在于后端服务器，不会传输到客户端。

## 测试指南

### 测试框架

项目已配置完整的测试框架：

**前端测试 (Vitest)**
- 测试框架：Vitest
- DOM 模拟：happy-dom
- 组件测试：@vue/test-utils
- 配置文件：`vite.config.js` 中的 test 配置

**后端测试 (JUnit)**

- 测试框架：JUnit 5 (Jupiter)
- 集成测试：Spring Boot Test
- 配置文件：`pom.xml` 中的测试依赖

```java
@SpringBootTest
class InsightControllerTest {
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testAnalyzeEndpoint() throws Exception {
        mockMvc.perform(post("/insight/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"测试内容\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("200"));
    }
}
```

**运行测试**：
```bash
cd backend
mvn test                      # 运行所有测试
mvn test -Dtest=ClassName     # 运行指定测试类
mvn test -Dtest=ClassName#method  # 运行指定测试方法
```

### 推荐的测试策略

测试应该覆盖项目的关键一次
```

**功能。对话分析功能的测试应该验证各种输入格式的处理、AI 响应的解析、错误情况的处理。API 端点的测试应该验证请求验证、响应格式、状态码返回。组件的测试应该验证渲染结果、交互响应和状态更新。

测试应该包含单元测试和集成测试。单元测试验证单个函数或组件的行为，集成测试验证多个组件或模块的协作。

## 开发工具与效率

### VS Code 配置

项目推荐使用 VS Code 作为开发编辑器。推荐的扩展包括：Vue - Official (Volar)，提供 Vue 组件的语法高亮、代码补全和类型支持；Tailwind CSS IntelliSense，提供 Tailwind CSS 类名的自动补全和预览；ESLint，实时检测代码质量问题并提供修复建议。

项目根目录的 `.vscode/extensions.json` 文件列出了推荐的扩展，VS Code 会提示安装这些扩展。`.vscode/settings.json` 可以配置编辑器的行为，如格式化规则、保存时自动修复等。

### Git 工作流

项目使用 Git 进行版本控制。建议的工作流程是：从主分支创建功能分支；在功能分支上进行开发，定期提交有意义的提交信息；完成开发后创建 Pull Request 进行代码审查；审查通过后合并到主分支。

提交信息应该清晰描述变更的内容和原因。遵循 conventional commits 规范，使用 `feat:` 表示新功能、`fix:` 表示修复 bug、`docs:` 表示文档更新、`refactor:` 表示代码重构等前缀。

### 常用开发命令

以下是开发过程中常用的命令总结：

安装依赖：`npm run install:all`

启动开发服务器：`npm run dev` 或分别使用 `npm run dev:frontend` 和 `npm run dev:backend`

构建生产版本：`npm run build`

同步到 Android：`cd frontend && npx cap sync`

在 Android Studio 中打开：`cd frontend && npx cap open android`

清理构建产物：`rm -rf frontend/dist`

## 常见问题解答

### API 调用失败

如果遇到 API 调用失败的问题，首先检查 `.env` 文件中的 `OPENROUTER_API_KEY` 是否正确且未过期。然后检查网络连接是否能够访问 OpenRouter API。查看后端服务器的日志输出，获取详细的错误信息。常见的错误原因包括 API 密钥无效、网络超时、请求格式错误等。

### 构建失败

如果前端构建失败，检查 Node.js 版本是否符合要求（18.0 以上）。清理 node_modules 目录并重新安装依赖：`rm -rf frontend/node_modules && cd frontend && npm install`。查看构建输出的错误信息，定位具体的失败原因。常见的错误包括依赖版本冲突、语法错误、导入路径错误等。

### 移动端显示问题

如果在 Android 应用中发现显示问题，首先确认已经执行了 `npm run build && npx cap sync` 来同步最新的 Web 资源。检查 CSS 中的响应式类名是否正确应用。在 Android Studio 中查看 logcat 输出，检查是否有 JavaScript 错误。Capacitor 提供了一些原生插件来处理移动端特有的问题，如状态栏颜色、软键盘处理等。

### 性能优化建议

如果应用运行缓慢，可以考虑以下优化措施：使用 Chrome DevTools 的 Performance 面板分析性能瓶颈；检查是否有不必要的重新渲染，使用 Vue 的 `computed` 和 `watch` 优化状态管理；图片资源进行压缩和懒加载；构建时启用代码分割，按路由或功能模块拆分 bundle；对于复杂的计算，考虑使用 Web Worker 在后台线程执行。

## 性能优化

### 前端性能优化

#### 1. 代码分割与懒加载

**路由懒加载**：
项目已配置路由懒加载，使用动态导入语法：

```javascript
const routes = [
  {
    path: '/decoder',
    name: 'decoder',
    component: () => import('@/features/decoder/DecoderView.vue')
  }
]
```

**按需导入组件**：
对于大型组件，使用异步组件：

```javascript
import { defineAsyncComponent } from 'vue'

const HeavyComponent = defineAsyncComponent(() =>
  import('@/components/HeavyComponent.vue')
)
```

#### 2. 资源优化

**图片优化**：
- 使用现代图片格式（WebP, AVIF）
- 实现图片懒加载
- 使用 `loading="lazy"` 属性

```vue
<img
  src="/api/image.jpg"
  alt="描述"
  loading="lazy"
  decoding="async"
/>
```

**字体优化**：
- 使用 `font-display: swap` 防止闪烁
- 仅加载实际使用的字符集

#### 3. 状态管理优化

**计算属性缓存**：
使用 `computed` 替代方法调用，Vue 会自动缓存结果：

```javascript
// 不好 - 每次调用都重新计算
const getFilteredItems = () => {
  return items.value.filter(item => item.active)
}

// 好 - 自动缓存
const filteredItems = computed(() => {
  return items.value.filter(item => item.active)
})
```

**响应式数据优化**：
- 避免深层响应式，使用 `shallowRef` 或 `shallowReactive`
- 对于大型列表，使用虚拟滚动

#### 4. 构建优化

Vite 自动执行以下优化：
- Tree Shaking - 移除未使用的代码
- Code Splitting - 自动代码分割
- Minification - 代码压缩
- CSS 优化 - 移除未使用的 CSS

**自定义构建配置**：
```javascript
// vite.config.js
export default defineConfig({
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          'ui-vendor': ['lucide-vue-next']
        }
      }
    },
    chunkSizeWarningLimit: 1000
  }
})
```

### 后端性能优化

#### 1. API 响应优化

**请求超时配置**：
```javascript
const axios = require('axios');

const apiClient = axios.create({
  baseURL: process.env.OPENROUTER_API_BASE_URL,
  timeout: 30000,  // 30 秒超时
  headers: {
    'Authorization': `Bearer ${process.env.OPENROUTER_API_KEY}`
  }
});
```

**并发请求控制**：
使用限制器控制并发请求数量：

```javascript
const pLimit = require('p-limit');

const limit = pLimit(5);  // 最多 5 个并发请求

async function batchRequests(requests) {
  return Promise.all(
    requests.map(request => limit(() => makeRequest(request)))
  );
}
```

#### 2. 缓存策略

**内存缓存**：
对于不经常变化的数据，使用内存缓存：

```javascript
const NodeCache = require('node-cache');
const cache = new NodeCache({ stdTTL: 600 });  // 10 分钟缓存

async function getCachedAnalysis(content) {
  const cacheKey = `analysis:${hash(content)}`;
  const cached = cache.get(cacheKey);

  if (cached) {
    return cached;
  }

  const result = await performAnalysis(content);
  cache.set(cacheKey, result);
  return result;
}
```

**响应头缓存**：
设置 HTTP 缓存头：

```javascript
app.use(express.static('dist', {
  maxAge: '1y',  // 静态资源缓存 1 年
  etag: true,
  lastModified: true
}));
```

#### 3. 日志优化

**生产环境日志配置**：
```javascript
if (process.env.NODE_ENV === 'production') {
  app.use(morgan('combined', {
    skip: (req, res) => res.statusCode < 400  // 仅记录错误请求
  }));
}
```

### 性能监控

#### 1. 前端性能监控

使用 Web Vitals 监控核心指标：

```javascript
import { onCLS, onFID, onLCP } from 'web-vitals';

onCLS(console.log);  // Cumulative Layout Shift
onFID(console.log);  // First Input Delay
onLCP(console.log);  // Largest Contentful Paint
```

#### 2. 后端性能监控

记录 API 响应时间：

```javascript
app.use((req, res, next) => {
  const start = Date.now();

  res.on('finish', () => {
    const duration = Date.now() - start;
    console.log(`${req.method} ${req.path} - ${res.statusCode} (${duration}ms)`);
  });

  next();
});
```

---

## 部署指南

### 前端部署

#### 1. 静态托管部署

**构建生产版本**：
```bash
npm run build
```

**部署到 Vercel**：
```bash
npm install -g vercel
vercel --prod
```

**部署到 Netlify**：
```bash
npm install -g netlify-cli
netlify deploy --prod --dir=frontend/dist
```

**部署到 GitHub Pages**：
```bash
# vite.config.js 中配置 base
base: '/repository-name/'

npm run build

# 将 frontend/dist 目录推送到 gh-pages 分支
```

#### 2. Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    root /var/www/see-insight/frontend/dist;
    index index.html;

    # SPA 路由支持
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # Gzip 压缩
    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;

    # 代理 API 请求
    location /api/ {
        proxy_pass http://localhost:3001;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}
```

### 后端部署

#### 1. Maven 构建

**构建 JAR 包**：
```bash
cd backend
mvn clean package -DskipTests
```

生成的 JAR 文件位于 `target/insight-java-0.0.1-SNAPSHOT.jar`

**运行 JAR 包**：
```bash
java -jar target/insight-java-0.0.1-SNAPSHOT.jar
# 或指定配置文件
java -jar target/insight-java-0.0.1-SNAPSHOT.jar --spring.config.location=/path/to/application.yml
```

#### 2. Docker 部署

**创建 Dockerfile**：
```dockerfile
FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# 复制 JAR 文件
COPY target/insight-java-0.0.1-SNAPSHOT.jar app.jar

# 暴露端口
EXPOSE 8080

# 运行应用
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**创建 docker-compose.yml**：
```yaml
version: '3.8'

services:
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    environment:
      - OPENROUTER_API_KEY=${OPENROUTER_API_KEY}
      - DB_USERNAME=${DB_USERNAME}
      - DB_PASSWORD=${DB_PASSWORD}
      - REDIS_HOST=${REDIS_HOST}
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/insight/health"]
      interval: 30s
      timeout: 10s
      retries: 3
```

**创建 docker-compose.yml**：
```yaml
version: '3.8'

services:
  backend:
    build:
      context: .
      dockerfile: Dockerfile
    ports:
      - "3001:3001"
    environment:
      - NODE_ENV=production
      - PORT=3001
      - OPENROUTER_API_KEY=${OPENROUTER_API_KEY}
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:3001/health"]
      interval: 30s
      timeout: 10s
      retries: 3
```

**构建和运行**：
```bash
docker-compose up -d
```

#### 2. Systemd 服务管理

**创建服务文件** `/etc/systemd/system/see-insight.service`：
```ini
[Unit]
Description=See Insight Backend
After=network.target mysql.service redis.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/var/www/see-insight/backend
ExecStart=/usr/bin/java -jar target/insight-java-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10
Environment="OPENROUTER_API_KEY=your_key"
Environment="DB_USERNAME=your_username"
Environment="DB_PASSWORD=your_password"

[Install]
WantedBy=multi-user.target
```

**启动服务**：
```bash
sudo systemctl daemon-reload
sudo systemctl enable see-insight
sudo systemctl start see-insight
sudo systemctl status see-insight
```

#### 3. 环境变量配置

**生产环境 application.yml**：
```yaml
server:
  port: 8080

openrouter:
  api:
    key: ${OPENROUTER_API_KEY}
    url: https://openrouter.ai/api/v1
  model: deepseek/deepseek-chat

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/insight
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}

logging:
  level:
    com.insight: INFO
  file:
    name: /var/log/see-insight/app.log
```

#### 4. 反向代理配置

**Nginx 配置**：
```nginx
upstream backend {
    server 127.0.0.1:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    # API 请求代理
    location /insight/ {
        proxy_pass http://backend;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 健康检查
    location /insight/health {
        proxy_pass http://backend;
        access_log off;
    }
}
```

#### 5. SSL/HTTPS 配置

**使用 Let's Encrypt**：
```bash
sudo apt-get install certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com
```

**自动续期**：
```bash
sudo certbot renew --dry-run
```

### 持续集成/持续部署 (CI/CD)

#### GitHub Actions 配置示例

**创建 .github/workflows/deploy.yml**：
```yaml
name: Deploy to Production

on:
  push:
    branches: [main]

jobs:
  test-frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '20'
      - name: Install dependencies
        run: cd frontend && npm install
      - name: Run tests
        run: cd frontend && npm run test:run

  test-backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Setup Java
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
      - name: Run tests
        run: cd backend && mvn test

  deploy:
    needs: [test-frontend, test-backend]
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '20'
      - name: Build frontend
        run: |
          cd frontend
          npm install
          npm run build
      
      - name: Setup Java
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
      - name: Build backend
        run: cd backend && mvn clean package -DskipTests
      
      - name: Deploy to server
        uses: appleboy/ssh-action@master
        with:
          host: ${{ secrets.SERVER_HOST }}
          username: ${{ secrets.SERVER_USER }}
          key: ${{ secrets.SSH_PRIVATE_KEY }}
          script: |
            cd /var/www/see-insight
            git pull origin main
            cd frontend && npm install && npm run build
            cd ../backend && mvn clean package -DskipTests
            sudo systemctl restart see-insight
```

### 监控和日志

#### 1. 应用监控

**Spring Boot Actuator** (可选):
添加依赖到 `pom.xml`：
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

访问监控端点：
- `/actuator/health` - 健康检查
- `/actuator/info` - 应用信息
- `/actuator/metrics` - 指标数据

#### 2. 日志管理

**日志配置** (`application.yml`):
```yaml
logging:
  level:
    com.insight: INFO
    org.springframework.web: WARN
  file:
    name: /var/log/see-insight/app.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

**日志轮转** (`/etc/logrotate.d/see-insight`):
```
/var/log/see-insight/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 0644 www-data www-data
    postrotate
        /bin/kill -HUP `cat /var/run/syslogd.pid 2> /dev/null` 2> /dev/null || true
    endscript
}
```

**查看日志**:
```bash
# 实时查看日志
tail -f /var/log/see-insight/app.log

# 查看最后 100 行
tail -n 100 /var/log/see-insight/app.log

# 查看服务状态
sudo systemctl status see-insight
```

#### 3. 错误追踪

考虑集成错误追踪服务：
- Sentry: https://sentry.io/ (支持 Java SDK)
- Rollbar: https://rollbar.com/
- Spring Boot Admin: https://codecentric.github.io/spring-boot-admin/

---

## 测试指南

### 测试框架配置

#### 前端测试 (Vitest)

**已配置的测试框架**：
- Vitest: 测试运行器
- happy-dom: DOM 模拟环境
- @vue/test-utils: Vue 组件测试工具

**配置文件** (vite.config.js):
```javascript
test: {
  environment: 'happy-dom',
  include: ['src/**/*.test.{js,ts}'],
  coverage: {
    provider: 'v8',
    reporter: ['text', 'json', 'html']
  }
}
```

**运行测试**：
```bash
cd frontend
npm run test              # 监听模式
npm run test:run          # 运行一次
npm run test:coverage     # 生成覆盖率报告
```

#### 后端测试 (Jest)

**已配置的测试框架**：
- Jest: 测试运行器
- supertest: HTTP 测试工具

**配置文件** (backend/jest.config.js):
```javascript
module.exports = {
  testEnvironment: 'node',
  testMatch: ['**/*.test.js'],
  collectCoverageFrom: [
    '**/*.js',
    '!**/node_modules/**',
    '!**/dist/**'
  ],
  coverageDirectory: 'coverage',
  verbose: true
};
```

**运行测试**：
```bash
cd backend
npm test                  # 运行所有测试
npm run test:watch         # 监听模式
npm run test:coverage      # 生成覆盖率报告
```

### 测试最佳实践

#### 1. 单元测试

**测试纯函数和工具函数**：
```javascript
// utils/formatDate.test.js
import { formatDate } from './formatDate';

describe('formatDate', () => {
  it('应该正确格式化日期', () => {
    const date = new Date('2024-01-21');
    expect(formatDate(date)).toBe('2024-01-21');
  });

  it('应该处理无效输入', () => {
    expect(formatDate(null)).toBe('Invalid Date');
  });
});
```

#### 2. 组件测试

**测试 Vue 组件**：
```javascript
// components/Button.test.js
import { mount } from '@vue/test-utils';
import Button from './Button.vue';

describe('Button', () => {
  it('应该正确渲染', () => {
    const wrapper = mount(Button, {
      props: { label: 'Click me' }
    });
    expect(wrapper.text()).toContain('Click me');
  });

  it('应该触发点击事件', async () => {
    const wrapper = mount(Button);
    await wrapper.trigger('click');
    expect(wrapper.emitted('click')).toBeTruthy();
  });
});
```

#### 3. 集成测试

**测试 API 端点**：
```javascript
// __tests__/api.test.js
const request = require('supertest');
const app = require('../index');

describe('POST /insight/analyze', () => {
  it('应该返回有效的分析结果', async () => {
    const response = await request(app)
      .post('/insight/analyze')
      .send({ content: '测试对话内容' })
      .expect('Content-Type', /json/)
      .expect(200);

    expect(response.body.success).toBe(true);
    expect(response.body.data.result).toBeDefined();
  });

  it('应该拒绝空内容', async () => {
    const response = await request(app)
      .post('/insight/analyze')
      .send({ content: '' })
      .expect(400);

    expect(response.body.success).toBe(false);
    expect(response.body.error.code).toBe('VALIDATION_ERROR');
  });
});
```

#### 4. 测试覆盖率目标

**建议的覆盖率标准**：
- 语句覆盖率: > 80%
- 分支覆盖率: > 75%
- 函数覆盖率: > 85%
- 行覆盖率: > 80%

**生成覆盖率报告**：
```bash
# 前端
cd frontend && npm run test:coverage

# 后端
cd backend && npm run test:coverage
```

### 测试工具和技巧

#### 1. Mock 外部依赖

**Mock API 调用**：
```javascript
// Vitest 中使用 vi.fn()
import { vi } from 'vitest';

vi.mock('@/services/api', () => ({
  analyze: vi.fn(() => Promise.resolve({ data: { result: {} } }))
}));
```

**Mock 模块**：
```javascript
// Jest 中使用 jest.mock()
jest.mock('../services/openRouter', () => ({
  chatCompletion: jest.fn().mockResolvedValue({ data: {} })
}));
```

#### 2. 异步测试

**处理异步操作**：
```javascript
it('应该正确处理异步操作', async () => {
  const result = await fetchData();
  expect(result).toBeDefined();
});
```

**使用回调**：
```javascript
it('应该调用回调', (done) => {
  fetchData((data) => {
    expect(data).toBeDefined();
    done();
  });
});
```

#### 3. 测试快照

**组件快照测试**：
```javascript
it('应该匹配快照', () => {
  const wrapper = mount(Component);
  expect(wrapper.html()).toMatchSnapshot();
});
```

### 持续集成测试

**在 CI 中自动运行测试**：
```yaml
# .github/workflows/test.yml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '20'
      - name: Install dependencies
        run: npm run install:all
      - name: Run frontend tests
        run: cd frontend && npm run test:run
      - name: Run backend tests
        run: cd backend && npm test
      - name: Upload coverage
        uses: codecov/codecov-action@v3
```

---

## 资源链接

以下是开发过程中可能需要参考的官方文档和资源：

- Vue 3 官方文档（中文）: https://cn.vuejs.org/
- Vite 官方文档: https://vite.dev/
- Tailwind CSS 4 官方文档: https://tailwindcss.com/
- Spring Boot 官方文档: https://spring.io/projects/spring-boot
- MyBatis 官方文档: https://mybatis.org/mybatis-3/
- OpenRouter API 文档: https://openrouter.ai/docs
- DeepSeek API 文档: https://platform.deepseek.com/
- Capacitor 官方文档: https://capacitorjs.com/docs
- DeepSeek API 接入说明: 项目根目录的 `DEEPSEEK_API_GUIDE.md` 文件
- AGENTS.md: 项目根目录的 `AGENTS.md` 文件，为 AI 代理提供开发指导
- API 文档: 项目根目录的 `API_DOCUMENTATION.md` 文件

---

## 结语

See Insight 是一个功能完整的全栈项目，涵盖了前端界面、后端服务、AI 集成、移动端打包和部署等多个方面。通过遵循本指南中的规范和流程，您可以高效地参与项目开发，产出高质量的代码。

如果您在开发过程中遇到本文档未涵盖的问题，欢迎查看项目现有的代码寻找参考，或在 GitHub 上提交 Issue 寻求帮助。项目的成功离不开社区的贡献，期待您的参与！

