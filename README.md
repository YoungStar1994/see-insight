# See Insight - 洞察社交真相

`See Insight` 是一款基于 AI 驱动的社交关系深度分析与演练平台。它旨在通过先进的大语言模型技术（DeepSeek-V3），帮助用户解码社交对话背后的潜台词，并在安全的虚拟环境中进行社交口才演练。

![Project Banner](https://img.shields.io/badge/Status-Beta-blue?style=for-the-badge)
![Vue](https://img.shields.io/badge/Vue-3-41B883?style=for-the-badge&logo=vuedotjs)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?style=for-the-badge&logo=vite)
![Tailwind](https://img.shields.io/badge/Tailwind-4-06B6D4?style=for-the-badge&logo=tailwindcss)

---

## 🌟 核心功能

### 1. 关系透镜 (DecoderView)
通过 AI 深度解析社交对话，打破信息差：
- **深度分析**：识别对话中的情感、意图、权力动态及潜在风险。
- **神回复建议**：根据当前的社交语境，提供多种风格（幽默、严谨、得体）的回应方案。
- **思维拆解**：可视化对话逻辑，帮助用户看透对方的“潜台词”。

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

- **前端框架**：[Vue 3](https://vuejs.org/) + [Vite 7](https://vite.dev/) (Composition API)
- **样式系统**：[Tailwind CSS 4](https://tailwindcss.com/) (含 Glassmorphism 毛玻璃特效)
- **图标库**：[Lucide Vue Next](https://lucide.dev/)
- **AI 引擎**：[OpenRouter](https://openrouter.ai/) (集成 **DeepSeek-V3** 模型)
- **文档说明**：[DeepSeek API 接入说明](file:///Users/yangxing/vscode_project/See/DEEPSEEK_API_GUIDE.md)
- **部署**：Docker + Nginx

---

## 🚀 快速开始

### 1. 克隆项目
```bash
git clone https://github.com/jesse-yang/see-insight.git
cd see-insight
```

### 2. 环境配置
在根目录下创建 `.env` 文件，并填写你的 OpenRouter API Key：
```env
VITE_OPENROUTER_API_KEY=你的API密钥
```

### 3. 安装依赖
```bash
npm install
```

### 4. 启动开发服务器
```bash
npm run dev
```

---

## 🐳 部署说明

项目支持使用 Docker 进行一键部署：

### 构建镜像
```bash
docker build -t see-insight .
```

### 运行容器
```bash
docker run -d -p 8080:80 --name see-app see-insight
```
访问 `http://localhost:8080` 即可查看应用。

---

## 🎨 设计哲学

`See Insight` 采用现代的 **Glassmorphism (毛玻璃)** 设计风格，旨在创造一种极简、通透且充满未来感的交互体验：
- **响应式布局**：完美适配桌面端与移动端浏览器。
- **动效体验**：集成精细的交互动效，让每一次点击都富有反馈感。
- **暗色模式优化**：默认深色背景，减少长时间使用的视觉疲劳。

---

## 📄 许可证

项目遵循 MIT 许可证。详情请参阅 [LICENSE](LICENSE) 文件。

---

## 🤝 贡献指南

我们欢迎任何形式的贡献！无论是修复 Bug、增加功能还是优化文档，请提交 Pull Request 或 Issue。

---

*由 [Antigravity](https://github.com/google-deepmind) 参与完成*
