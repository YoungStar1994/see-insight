# See Insight - Agent Development Guide

## Project Overview

AI-powered social insight analysis platform with frontend (Vue 3 + Vite) and backend (Express).

## Tech Stack

- **Frontend**: Vue 3 (Composition API), Vite, Tailwind CSS 4, Vitest
- **Backend**: Express 5, Axios, Helmet, CORS, Morgan
- **AI Integration**: OpenRouter API (deepseek/deepseek-chat)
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
npm run dev:backend            # Backend only: http://localhost:9080
```

### Production Build

```bash
npm run build                  # Build frontend to dist/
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

**Backend (Jest):**
```bash
cd backend
npm test                       # Run all tests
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

### JavaScript/Express Backend

- Use CommonJS for backend (`require` syntax)
- Use `camelCase` for variables and functions
- Use `UPPER_SNAKE_CASE` for constants
- Use `PascalCase` for classes
- Use `async/await` for all async operations
- Always handle promise rejections with try/catch

### Naming Conventions

| Type | Convention | Example |
|------|------------|---------|
| Components | PascalCase | `UserProfile.vue` |
| Composables | camelCase + use prefix | `useChatApi.js` |
| Utils | camelCase | `formatDate.js` |
| CSS classes | kebab-case | `text-gray-500` |
| Constants | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |

### Imports Ordering

1. Node.js built-in modules (`require`)
2. Third-party packages
3. Local imports (relative paths)

### Error Handling

- Validate input parameters at function start
- Use proper HTTP status codes (400, 500)
- Never expose API keys in error responses
- Wrap async operations in try/catch blocks

### API Responses

All AI responses must use JSON object mode with response structure:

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
- Store in `.env` file, access via `process.env.VARIABLE_NAME`

## File Structure

```
frontend/
├── src/
│   ├── components/     # Reusable UI components
│   ├── layouts/        # Page layouts
│   ├── features/       # Feature modules
│   ├── router/         # Vue Router
│   ├── stores/         # Pinia stores
│   ├── services/       # API services
│   └── utils/          # Utilities
backend/
├── index.js            # Main entry
├── routes/             # Route handlers
├── middleware/         # Custom middleware
├── services/           # Business logic
└── utils/              # Utilities
```

## API Endpoints

| Method | Endpoint | Temp |
|--------|----------|------|
| POST | /insight/analyze | 0.7 |
| POST | /insight/dojo/chat | 0.8 |
| GET | /insight/health | - |

## Environment Variables

```env
OPENROUTER_API_KEY=your_key
PORT=9080
```
