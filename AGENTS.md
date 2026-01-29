# See Insight - Agent Development Guide

## Project Overview

AI-powered social insight analysis platform with frontend (Vue 3 + Vite) and backend (Spring Boot 3 + Java 21).

## Tech Stack

- **Frontend**: Vue 3 (Composition API), Vite, Tailwind CSS 4, Vitest
- **Backend**: Spring Boot 3.4.1, Java 21, Maven
- **Database**: MySQL 8.0
- **Cache**: Redis
- **AI Integration**: OpenRouter API (deepseek/deepseek-chat) / DeepSeek API
- **Icons**: lucide-vue-next

## Build & Development Commands

### Installation

```bash
npm run install:all
```

### Development

```bash
npm run dev                    # Run both frontend and backend
npm run dev:frontend           # Frontend only: http://localhost:5173
npm run dev:backend            # Backend only: http://localhost:8080
```

**Backend Development (Java):**
```bash
cd backend
mvn spring-boot:run           # Start Spring Boot with hot reload
mvn clean install             # Build project
mvn test                      # Run tests
```

### Production Build

```bash
npm run build                  # Build frontend to dist/
```

**Backend Production Build:**
```bash
cd backend
mvn clean package             # Build JAR file
java -jar target/insight-java-0.0.1-SNAPSHOT.jar  # Run JAR
```

### Testing

**Frontend (Vitest):**
```bash
cd frontend
npm run test                   # Watch mode
npm run test:run               # Run once
npm run test:coverage          # Generate coverage
npm run test -- filename.spec.js  # Single test file
```

**Backend (JUnit):**
```bash
cd backend
mvn test                       # Run all tests
mvn test -Dtest=ClassName      # Run specific test class
```

### Linting & Formatting

```bash
cd frontend
npm run lint                   # ESLint with auto-fix
npm run format                 # Prettier format
```

## Code Style Guidelines

### Vue Components

- Use `<script setup>` syntax for all Vue components
- Keep components focused: single responsibility principle
- Use composition API with composables for shared logic

### Java/Spring Backend

- Use `camelCase` for variables and methods
- Use `UPPER_SNAKE_CASE` for constants
- Use `PascalCase` for classes
- Use constructor injection with `@RequiredArgsConstructor` from Lombok
- Use `@Slf4j` for logging
- Always handle exceptions with try/catch blocks
- Return `ResultBean` for all API responses

### Naming Conventions

| Type | Convention | Example |
|------|------------|---------|
| Components | PascalCase | `UserProfile.vue` |
| Composables | camelCase + use prefix | `useChatApi.js` |
| Utils | camelCase | `formatDate.js` |
| CSS classes | kebab-case | `text-gray-500` |
| Constants | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |
| Java Classes | PascalCase | `UserController.java` |
| Java Methods | camelCase | `analyzeText()` |

### Imports Ordering

**Java:**
1. Java standard library imports
2. Third-party imports (Spring, Lombok, etc.)
3. Local imports (com.insight.*)

**JavaScript:**
1. Node.js built-in modules
2. Third-party packages
3. Local imports (relative paths)

### Error Handling

- Validate input parameters at function start
- Use proper HTTP status codes (400, 500)
- Never expose API keys in error responses
- Wrap async operations in try/catch blocks
- Log errors with SLF4J/Logback

### API Responses

All API responses use `ResultBean` with structure:

```java
{
  "code": "200",
  "message": "success",
  "data": { ... }
}
```

**POST /insight/analyze:**
```json
{
  "subtext": "string",
  "emotions": ["string"],
  "powerBalance": "string",
  "flags": ["string"],
  "strategies": ["string"],
  "analysisSummary": "string"
}
```

**POST /insight/dojo/chat:**
```json
{
  "reply": "string",
  "feedback": { "score": number, "analysis": "string", "suggestion": "string" }
}
```

## Tailwind CSS Guidelines

- Use Tailwind utility classes
- Use `clsx` and `tailwind-merge` for dynamic classes
- Apply glassmorphism with backdrop utilities

## API Key Security

- NEVER expose API keys in frontend code
- All AI API calls go through backend proxy
- Store in `backend/src/main/resources/application.yml`
- Use environment variables for sensitive data: `${OPENROUTER_API_KEY}`

## File Structure

```
frontend/
├── src/
│   ├── components/     # Reusable UI components
│   ├── layouts/        # Page layouts
│   ├── features/       # Feature modules
│   │   ├── decoder/    # 关系透镜
│   │   ├── dojo/       # 社交演练场
│   │   ├── dashboard/  # 数据仪表盘
│   │   └── auth/       # 认证模块
│   ├── router/         # Vue Router
│   ├── stores/         # Pinia stores
│   ├── services/       # API services
│   └── utils/          # Utilities

backend/
├── src/main/
│   ├── java/com/insight/
│   │   ├── controller/ # REST API controllers
│   │   ├── service/    # Business logic
│   │   ├── config/     # Configuration classes
│   │   ├── entity/     # JPA entities
│   │   ├── mapper/     # MyBatis mappers
│   │   └── util/       # Utility classes
│   └── resources/
│       ├── application.yml    # App configuration
│       └── mappers/           # MyBatis XML
```

## API Endpoints

| Method | Endpoint | Description | Temp |
|--------|----------|-------------|------|
| POST | /insight/analyze | Analyze conversation | 0.7 |
| POST | /insight/dojo/chat | Dojo chat simulation | 0.8 |
| GET | /insight/dojo/config | Get dojo config | - |
| GET | /insight/health | Health check | - |
| POST | /api/ai/chat | AI chat completion | - |
| POST | /api/users/login | User login | - |
| POST | /api/users/register | User registration | - |

## Environment Variables

**Backend (`backend/src/main/resources/application.yml`):**
```yaml
openrouter:
  api:
    key: ${OPENROUTER_API_KEY:your_key}
    url: https://openrouter.ai/api/v1
  model: deepseek/deepseek-chat

deepseek:
  api:
    key: ${DEEPSEEK_API_KEY:your_key}
    url: https://api.deepseek.com

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/insight
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:password}
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
```

**Frontend (`frontend/.env.development`):**
```env
VITE_API_BASE_URL=http://localhost:8080/insight
VITE_USE_MOCK=false
```

## Development Workflow

1. Start backend: `cd backend && mvn spring-boot:run`
2. Start frontend: `cd frontend && npm run dev`
3. Access app at `http://localhost:5173`
4. Backend API at `http://localhost:8080`
5. API docs at `http://localhost:8080/swagger-ui.html`
