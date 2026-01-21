# 贡献指南

感谢您对 See Insight 项目的关注！我们欢迎所有形式的贡献，包括但不限于修复 Bug、增加新功能、优化文档、改进用户体验等。

## 贡献方式

### 报告 Bug

如果您发现了 Bug，请：

1. 搜索现有的 Issues，确认问题尚未被报告
2. 创建新的 Issue，使用 Bug Report 模板
3. 提供详细的复现步骤、预期行为和实际行为
4. 包含相关的环境信息（操作系统、浏览器版本、Node.js 版本等）
5. 如果可能，附上错误日志或截图

### 提出新功能

如果您想提出新功能：

1. 搜索现有的 Issues，确认功能未被建议
2. 创建新的 Issue，使用 Feature Request 模板
3. 清晰描述功能需求和期望的使用场景
4. 说明为什么这个功能对项目有价值
5. 如果愿意实现该功能，请说明

### 提交代码

#### 开发流程

1. **Fork 项目**：在 GitHub 上 Fork 本项目到您的账号
2. **创建分支**：从 `main` 分支创建您的功能分支
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **进行开发**：按照开发指南进行代码修改
4. **编写测试**：为新功能或修改添加测试
5. **运行测试**：确保所有测试通过
   ```bash
   npm run test:frontend
   npm run test:backend
   ```
6. **构建验证**：确保构建成功
   ```bash
   npm run build
   ```
7. **提交代码**：使用清晰的提交信息
   ```bash
   git add .
   git commit -m "feat: add new feature description"
   ```
8. **推送到 Fork**：将代码推送到您的 Fork
   ```bash
   git push origin feature/your-feature-name
   ```
9. **创建 Pull Request**：在 GitHub 上创建 PR
10. **等待审查**：维护者会审查您的代码并提供反馈

#### 提交信息规范

使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

```
<type>(<scope>): <subject>

<body>

<footer>
```

**类型 (type)**：
- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `style`: 代码格式（不影响功能）
- `refactor`: 重构（既不是新功能也不是 Bug 修复）
- `perf`: 性能优化
- `test`: 添加或修改测试
- `chore`: 构建过程或辅助工具的变动

**示例**：
```
feat(analyze): add emotion detection for social analysis

Implement emotion detection API integration with OpenRouter.
Added emotion parsing logic to the analyze service.

Closes #123
```

#### 代码审查

创建 Pull Request 后，请：

1. 描述您的更改内容和原因
2. 关联相关的 Issue（使用 `Closes #123` 或 `Fixes #123`）
3. 确保所有 CI 检查通过
4. 响应维护者的审查意见
5. 根据反馈进行必要的修改

## 开发规范

### 代码风格

请遵循项目现有的代码风格：

- **Vue 组件**：使用 `<script setup>` 语法和 Composition API
- **JavaScript**：使用 camelCase 命名变量和函数，PascalCase 命名类和组件
- **命名规范**：遵循项目文档中的命名约定
- **注释**：为复杂逻辑添加清晰的注释

### 文档更新

如果您的更改影响项目功能或 API：

1. 更新相关的 API 文档
2. 如果添加新功能，更新 README.md
3. 如果修改现有功能，更新 DEVELOPMENT_GUIDE.md
4. 确保文档与代码保持同步

### 测试要求

- **新功能**：必须包含单元测试和集成测试
- **Bug 修复**：添加回归测试防止问题再次出现
- **测试覆盖率**：确保不低于项目现有的覆盖率标准

### Git 工作流

```bash
# 1. 保持 main 分支最新
git checkout main
git pull upstream main

# 2. 创建新分支
git checkout -b feature/your-feature-name

# 3. 进行开发
# ... 编写代码 ...

# 4. 提交更改
git add .
git commit -m "type(scope): description"

# 5. 推送到您的 Fork
git push origin feature/your-feature-name

# 6. 创建 Pull Request
```

## 项目结构

请参考以下项目结构组织您的代码：

```
frontend/
├── src/
│├── features/       # 功能模块（按功能组织）
│├── components/      # 可复用组件
│├── layouts/         # 布局组件
│├── stores/          # Pinia 状态管理
│├── services/        # API 服务
│├── utils/           # 工具函数
│└── __tests__/       # 测试文件
backend/
├── routes/           # 路由处理
├── services/         # 业务逻辑
├── middleware/       # 中间件
├── utils/            # 工具函数
└── __tests__/        # 测试文件
```

## 开发资源

- [开发指南](DEVELOPMENT_GUIDE.md) - 详细的开发流程说明
- [API 文档](API_DOCUMENTATION.md) - API 接口文档
- [AGENTS.md](AGENTS.md) - AI 代理开发规范

## 行为准则

### 我们的承诺

为了营造开放和友好的环境，我们承诺尊重所有贡献者，无论其经验水平、性别、性别认同和表达、性取向、残疾、个人外貌、体型、种族、民族、年龄、宗教或国籍。

### 我们的标准

积极行为包括：

- 使用包容和友好的语言
- 尊重不同的观点和经验
- 优雅地接受建设性批评
- 专注于对社区最有利的事情
- 对其他社区成员表示同理心

不可接受的行为包括：

- 使用性化语言或图像，以及不受欢迎的性关注或性骚扰
- 恶意评论、人身攻击或侮辱性攻击
- 公开或私下骚扰
- 未经许可发布他人的私人信息
- 其他在专业场合可能被认为不适当的行为

## 获取帮助

如果您在贡献过程中遇到问题：

1. 查看项目文档和现有代码
2. 在 GitHub Issues 中搜索相关问题
3. 创建新的 Issue 请求帮助
4. 加入项目讨论区（如果有）

## 许可证

通过向本项目贡献代码，您同意您的贡献将使用与项目相同的 [MIT 许可证](LICENSE)。

---

再次感谢您的贡献！让我们一起让 See Insight 变得更好。
