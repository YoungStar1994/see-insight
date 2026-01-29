# See Insight - 洞察社交真相

`See Insight` 是一款基于 AI 驱动的社交关系深度分析与演练平台。它旨在通过先进的大语言模型技术（DeepSeek-V3），帮助用户解码社交对话背后的潜台词，并在安全的虚拟环境中进行社交口才演练。

![Project Banner](https://img.shields.io/badge/Status-Beta-blue?style=for-the-badge)
![Vue](https://img.shields.io/badge/Vue-3-41B883?style=for-the-badge&logo=vuedotjs)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?style=for-the-badge&logo=vite)
![Tailwind](https://img.shields.io/badge/Tailwind-4-06B6D4?style=for-the-badge&logo=tailwindcss)
![Capacitor](https://img.shields.io/badge/Capacitor-Android-000?style=for-the-badge&logo=android)

---

## 🌟 核心功能

### 1. 关系透镜 (DecoderView)
通过 AI 深度解析社交对话，打破信息差：
- **深度分析**：识别对话中的情感、意图、权力动态及潜在风险。
- **神回复建议**：根据当前的社交语境，提供多种风格（幽默、严谨、得体）的回应方案。
- **思维拆解**：可视化对话逻辑，帮助用户看透对方的"潜台词"。

### 2. 社交演练场 (DojoSimulator)
一个低风险的社交实验场：
- **角色扮演**：模拟与不同性格、背景的角色（如：严格的上司、挑剔的亲戚、暗恋的对象）进行对话。
- **实时反馈**：AI 会根据你的表现给予即时反馈和评分。
- **剧本模拟**：针对特定场景（如求职面试、表白、商务谈判）进行针对性训练。

### 3. 数据仪表盘 (DashboardView)
追踪你的社交成长：
- **社交概览**：统计分析记录，展示社交能力的成长轨迹。
- **关键词云**：识别对话中出现的高频词汇和核心主题。

---

## 🛠 技术架构

- **前端框架**：[Vue 3](https://vuejs.org/) + [Vite 7](https://vite.dev/) (Composition API + `<script setup>`)
- **后端框架**：[Spring Boot 3.4](https://spring.io/projects/spring-boot) (Java 21)
- **状态管理**：[Pinia](https://pinia.vuejs.org/) (Vue 官方推荐)
- **路由系统**：[Vue Router 4](https://router.vuejs.org/)
- **样式系统**：[Tailwind CSS 4](https://tailwindcss.com/) (含 Glassmorphism 毛玻璃特效)
- **图标库**：[Lucide Vue Next](https://lucide.dev/)
- **AI 引擎**：[OpenRouter](https://openrouter.ai/) / [DeepSeek](https://deepseek.com/) (集成 **DeepSeek-V3** 模型)
- **数据库**：[MySQL 8.0](https://www.mysql.com/)
- **缓存**：[Redis](https://redis.io/)
- **移动端**：[Capacitor](https://capacitorjs.com/) (Android 原生打包)
- **测试框架**：Vitest (前端) + JUnit (后端)

---

## 📁 项目结构

```
See/
├── frontend/                    # Vue 3 前端应用
│   ├── src/
│   │   ├── features/           # 功能模块
│   │   │   ├── decoder/        # 关系透镜
│   │   │   │   ├── components/ # 子组件 (InputPanel, ResultPanel, HistoryPanel)
│   │   │   │   └── DecoderView.vue
│   │   │   ├── dojo/           # 社交演练场
│   │   │   └── dashboard/      # 数据仪表盘
│   │   ├── router/             # Vue Router 配置
│   │   ├── stores/             # Pinia 状态管理
│   │   ├── services/           # API 服务层
│   │   ├── layouts/            # 页面布局
│   │   ├── components/         # 公共组件
│   │   └── utils/              # 工具函数
│   ├── android/                # Capacitor Android 项目
│   └── __tests__/              # 前端测试文件
├── backend/                    # Spring Boot 3 后端 (Java)
│   ├── src/main/java/com/insight/
│   │   ├── controller/         # REST API 控制器
│   │   ├── service/            # 业务逻辑服务
│   │   ├── config/             # 配置类
│   │   ├── entity/             # 实体类
│   │   ├── mapper/             # MyBatis 映射
│   │   └── util/               # 工具类
│   └── src/main/resources/
│       ├── application.yml     # 应用配置
│       └── mappers/            # MyBatis XML
├── AGENTS.md                   # AI 代理开发指南
├── DEVELOPMENT_GUIDE.md        # 详细开发文档
└── package.json                # 根目录脚本
```

---

## 🚀 快速开始

### 1. 克隆项目
```bash
git clone https://github.com/jesse-yang/see-insight.git
cd see-insight
```

### 2. 环境配置

**后端配置** (`backend/src/main/resources/application.yml`):
```yaml
openrouter:
  api:
    key: ${OPENROUTER_API_KEY:your_key}
    url: https://openrouter.ai/api/v1
  model: deepseek/deepseek-chat

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/insight
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:password}
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}

server:
  port: 8080
```

**前端配置** (`frontend/.env.development`):
```env
VITE_API_BASE_URL=http://localhost:8080/insight
VITE_USE_MOCK=false
```

### 3. 安装依赖
```bash
npm run install:all
```

### 4. 启动开发服务器
```bash
npm run dev
```

访问 `http://localhost:5173` 查看应用。

---

## 📱 Android 移动端

项目使用 Capacitor 将 Web 应用打包为 Android 原生应用。

### 初始设置
```bash
cd frontend
npm install @capacitor/core @capacitor/cli @capacitor/android
npx cap init "See Insight" com.see.insight --web-dir dist
npx cap add android
```

### 开发工作流
```bash
# 1. 修改 Vue 代码
npm run dev

# 2. 构建生产版本
npm run build

# 3. 同步到 Android
npx cap sync

# 4. 在 Android Studio 中打开
npx cap open android
```

---

## 🧪 测试

### 前端测试 (Vitest)
```bash
cd frontend
npm run test              # 监听模式
npm run test:run          # 运行一次
```

### 后端测试 (JUnit)
```bash
cd backend
mvn test                  # 运行所有测试
mvn test -Dtest=ClassName # 运行指定测试类
```

---

## 🛠 开发命令

| 命令 | 描述 |
|------|------|
| `npm run dev` | 启动前后端开发服务器 |
| `npm run dev:frontend` | 仅前端开发服务器 |
| `npm run dev:backend` | 仅后端服务器 (Spring Boot) |
| `npm run build` | 构建前端生产版本 |
| `npm run install:all` | 安装所有依赖 |

**Java 后端命令:**
```bash
cd backend
mvn spring-boot:run       # 开发模式启动
mvn clean package         # 构建 JAR
java -jar target/insight-java-0.0.1-SNAPSHOT.jar  # 运行生产包
```

---

## 🎨 设计哲学

`See Insight` 采用现代的 **Glassmorphism (毛玻璃)** 设计风格：
- **响应式布局**：完美适配桌面端与移动端浏览器
- **动效体验**：集成精细的交互动效
- **暗色模式优化**：默认深色背景

---

## 📄 许可证

项目遵循 MIT 许可证。

---

## 📚 文档

- [开发指南](DEVELOPMENT_GUIDE.md) - 详细的开发流程说明
- [API 文档](API_DOCUMENTATION.md) - 完整的 API 接口文档
- [AGENTS.md](AGENTS.md) - AI 代理开发规范
- [API 接入说明](DEEPSEEK_API_GUIDE.md) - DeepSeek API 配置

---

*由 [Antigravity](https://github.com/google-deepmind) 参与完成*
