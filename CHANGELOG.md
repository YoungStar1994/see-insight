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

## [2.0.0] - 2025-01-29

### 重大变更
- **后端架构升级**: 从 Express.js (Node.js) 迁移到 Spring Boot 3.4 (Java 21)
  - 新的后端技术栈: Spring Boot + MyBatis + MySQL + Redis
  - Maven 构建系统替代 npm
  - JUnit 测试框架替代 Jest
  - SLF4J/Logback 日志框架

### 新增
- **Java 后端功能**
  - RESTful API 控制器 (InsightController, UserController, AIController)
  - 业务服务层 (AIService, UserService, RedisService, SmsService, WechatService)
  - 数据访问层 (MyBatis mappers)
  - 统一响应封装 (ResultBean)
  - 全局异常处理
  - Bucket4j 速率限制
  - OCR 图像识别 (Tess4J)
  - Swagger/OpenAPI 文档

- **用户认证**
  - 手机号注册/登录
  - 短信验证码
  - 图形验证码
  - 微信小程序登录
  - JWT Token 认证

- **数据存储**
  - MySQL 8.0 数据库支持
  - Redis 缓存服务
  - 用户表结构和实体类

### 技术改进
- **后端**: 类型安全、更好的并发处理、企业级架构
- **性能**: 连接池管理、缓存支持、更好的资源利用
- **可维护性**: 分层架构、依赖注入、面向接口编程

### 文档更新
- 更新 AGENTS.md 反映 Java 技术栈
- 更新 README.md 项目结构描述
- 更新 API_DOCUMENTATION.md 后端技术描述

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
