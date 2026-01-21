# 更新日志

本文档记录了 See Insight 项目的所有重要变更。

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [未发布]

### 计划中
- 添加用户认证系统
- 实现数据持久化（数据库集成）
- 添加 API 版本控制
- 实现更多 AI 人格类型

## [1.0.0] - 2024-01-21

### 新增
- **关系透镜功能**
  - AI 驱动的社交对话深度分析
  - 潜台词识别和意图推断
  - 情感分析和情感可视化
  - 权力关系动态评估
  - 风险标志识别（Gaslighting、Guilt Tripping 等）
  - 多种回应策略建议（温和、坚定）

- **社交演练场功能**
  - AI 角色扮演模拟系统
  - 控制型人格初始人设
  - 实时对话反馈系统
  - 评分机制（0-100 分）
  - 个性化改进建议

- **数据仪表盘**
  - 社交活动统计概览
  - 关键词云分析
  - 成长轨迹可视化

- **技术架构**
  - 前端：Vue 3 + Vite 7 + Tailwind CSS 4
  - 后端：Express 5 + OpenRouter API 集成
  - 状态管理：Pinia
  - 路由：Vue Router 4
  - 移动端：Capacitor Android 支持

- **开发工具**
  - Vitest 前端测试框架
  - Jest 后端测试框架
  - 完整的 API 文档
  - 详细的开发指南
  - 贡献指南

### 变更
- 采用 Glassmorphism（毛玻璃）设计风格
- 实现响应式布局，支持桌面和移动端
- 统一的 API 错误处理机制
- 速率限制保护（15 分钟 100 次请求）

### 安全
- Helmet 安全头配置
- CORS 跨域支持
- API 密钥通过环境变量管理
- 输入验证使用 express-validator

### 文档
- README.md - 项目概述和快速开始
- DEVELOPMENT_GUIDE.md - 详细开发指南（400+ 行）
- API_DOCUMENTATION.md - 完整 API 文档
- AGENTS.md - AI 代理开发规范
- DEEPSEEK_API_GUIDE.md - DeepSeek API 配置
- CONTRIBUTING.md - 贡献指南
- CHANGELOG.md - 版本变更日志

### 性能
- 路由懒加载
- Vite 构建优化
- API 响应缓存支持
- 代码分割和 Tree Shaking

## 版本说明

### [未发布]
- 当前开发版本，可能包含不稳定的功能

### [1.0.0]
- 首个稳定版本发布
- 所有核心功能已实现并经过测试

---

## 变更类型

- **新增** - 新增的功能
- **变更** - 功能的变更
- **弃用** - 即将移除的功能
- **移除** - 已移除的功能
- **修复** - Bug 修复
- **安全** - 安全相关变更
