# See Insight - Agent Development Guide

## Project Overview

AI-powered social insight analysis platform with frontend (Vue 3 + Vite) and backend (Express).

## Tech Stack

- **Frontend**: Vue 3 (Composition API), Vite, Tailwind CSS 4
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

### Android App (Capacitor)

This project uses Capacitor to package the Vue web app as a native Android application.

#### Initial Setup

```bash
cd frontend
npm install @capacitor/core @capacitor/cli @capacitor/android
npx cap init "See Insight" com.see.insight --web-dir dist
npx cap add android
```

#### Development Workflow

```bash
# 1. Make changes to Vue code
npm run dev

# 2. Build for production
npm run build

# 3. Sync web assets to Android
npx cap sync

# 4. Open in Android Studio
npx cap open android
```

#### Building APK

1. Open Android Studio: `npx cap open android`
2. Connect a device or start an emulator
3. Click "Run" (▶️) to install debug APK
4. To build release APK:
   - Build → Generate Signed Bundle/APK...
   - Choose "APK"
   - Create or select a keystore
   - Select "release" variant
   - APK location: `android/app/build/outputs/apk/release/`

#### Android Project Location

```
frontend/android/          # Native Android project
├── app/                   # Main app module
├── build.gradle           # Project configuration
└── gradlew               # Gradle wrapper
```

### Testing

Testing frameworks are configured and ready:

**Frontend (Vitest):**
```bash
cd frontend
npm run test                    # Run tests in watch mode
npm run test:run                # Run tests once
npm run test:coverage           # Generate coverage report
```

**Backend (Jest):**
```bash
cd backend
npm test                        # Run all tests
npm run test:watch              # Run tests in watch mode
npm run test:coverage           # Generate coverage report
```

## Linting

No linting tool is currently configured. To add ESLint:
```bash
npm install -D eslint
npx eslint .                   # Lint all files
npx eslint src/file.js         # Lint specific file
```

## Code Style Guidelines

### Vue Components

- Use `<script setup>` syntax for all Vue components
- Keep components focused: single responsibility principle
- Use composition API with composables for shared logic
- Prefix component props with valid JavaScript names (avoid reserved words)

### JavaScript/Express Backend

- Use CommonJS for backend (`require` syntax)
- Use `camelCase` for variables and functions
- Use `UPPER_SNAKE_CASE` for constants
- Use `PascalCase` for classes and constructor functions
- Use `async/await` for all asynchronous operations
- Always handle promise rejections with try/catch

### API Responses

All AI responses must use JSON object mode:

```javascript
{
  response_format: { type: "json_object" }
}
```

Required response structure for `/insight/analyze`:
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

Required response structure for `/insight/dojo/chat`:
```json
{
  "reply": "string",
  "feedback": {
    "score": number,
    "analysis": "string",
    "suggestion": "string"
  }
}
```

### Naming Conventions

| Type | Convention | Example |
|------|------------|---------|
| Components | PascalCase | `UserProfile.vue` |
| Composables | camelCase + use prefix | `useChatApi.js` |
| Utility functions | camelCase | `formatDate()` |
| API service files | camelCase | `openRouterService.js` |
| CSS classes | kebab-case | `text-gray-500` |
| Constants | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |
| Environment vars | UPPER_SNAKE_CASE | `API_KEY` |

### Error Handling

- Always validate input parameters at the beginning of functions
- Use proper HTTP status codes (400 for bad request, 500 for server errors)
- Log errors with appropriate severity levels using `morgan` for HTTP logs
- Never expose API keys or sensitive information in error responses
- Wrap async operations in try/catch blocks

### Imports Ordering

Organize imports in this order:

1. Node.js built-in modules (`require` statements)
2. Third-party packages
3. Local imports (relative paths)
4. Type imports (if using TypeScript)

### API Key Security

- NEVER expose API keys in frontend code
- All AI API calls must go through backend proxy
- Store API keys in `.env` file with `dotenv`
- Access via `process.env.VARIABLE_NAME`

### Tailwind CSS Guidelines

- Use Tailwind utility classes for styling
- Use `clsx` and `tailwind-merge` for dynamic classes
- Apply glassmorphism effects with backdrop utilities
- Maintain consistent color usage from design system
- Use `group` and `group-hover` for hover interactions

### File Structure

```
frontend/
├── src/
│   ├── components/       # Reusable UI components
│   ├── layouts/          # Page layouts
│   ├── features/         # Feature-based modules
│   │   └── [feature]/    # Feature: view + api
│   ├── router/           # Vue Router configuration
│   ├── stores/           # Pinia stores
│   ├── services/         # API services
│   ├── utils/            # Utility functions
│   └── assets/           # Static assets
├── android/              # Native Android project
backend/
├── index.js              # Main entry point
├── routes/               # Route handlers
│   ├── analyze.js        # Conversation analysis endpoint
│   └── dojo.js           # Practice ground endpoint
├── middleware/           # Custom middleware
│   ├── errorHandler.js   # Global error handling
│   └── rateLimiter.js    # Rate limiting
├── services/             # Business logic
│   └── openRouter.js     # OpenRouter API service
├── validators/           # Request validation
│   └── schemas.js        # Validation schemas
└── utils/                # Utility functions
    └── response.js       # Response wrapper
```

## API Endpoints

| Method | Endpoint | Description | Temperature |
|--------|----------|-------------|-------------|
| POST | /insight/analyze | Conversation analysis | 0.7 |
| POST | /insight/dojo/chat | Practice ground chat | 0.8 |
| GET | /insight/health | Health check | N/A |

完整的 API 文档请参阅 [API_DOCUMENTATION.md](../API_DOCUMENTATION.md)。

## Environment Variables

Create `.env` file in root directory:

```env
OPENROUTER_API_KEY=your_api_key_here
PORT=9080
```

## VS Code Extensions

Recommended extensions (from `.vscode/extensions.json`):
- Vue - Official (Volar)
- Tailwind CSS IntelliSense
- ESLint
