# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

See Insight is an AI-powered social relationship analysis and practice platform. It uses Vue 3 + Vite (frontend) and Spring Boot 3 + Java 21 (backend).

## Build Commands

```bash
npm run install:all    # Install all dependencies (root + frontend + backend Maven)
npm run dev           # Run both frontend (localhost:5173) and backend (localhost:8080)
npm run dev:frontend  # Frontend only
npm run dev:backend   # Backend only (cd to backend, then mvn spring-boot:run)
npm run build         # Build frontend to dist/
```

### Frontend Testing (Vitest)
```bash
cd frontend
npm run test           # Watch mode
npm run test:run       # Run once
npm run test -- src/__tests__/FileName.spec.js  # Single test file
npm run test:coverage  # Coverage report
npm run lint           # ESLint with auto-fix
npm run format         # Prettier format
```

### Backend Testing (JUnit)
```bash
cd backend
mvn test                           # All tests
mvn test -Dtest=ClassName          # Specific test class
mvn test -Dtest=ClassName#method   # Specific test method
```

### Backend Build
```bash
cd backend
mvn spring-boot:run   # Dev mode with hot reload
mvn clean package      # Build JAR
```

## Architecture

### Frontend (Vue 3 + Vite + Tailwind CSS 4)
- **Structure**: Feature-based modules under `src/features/` (decoder, dojo, dashboard)
- **State**: Pinia stores in `src/stores/`
- **Routing**: Vue Router with lazy loading under `src/router/`
- **API**: Services layer in `src/services/api.js` - all AI calls go through backend proxy
- **Styling**: Tailwind CSS 4 with `clsx` + `tailwind-merge` for dynamic classes
- **Components**: Use `<script setup>` syntax (Composition API)
- **Mobile**: Capacitor for Android packaging (`frontend/android/`)

### Backend (Spring Boot 3.4.1 + Java 21)
- **Layers**: Controller → Service → Mapper/Repository
- **Config**: `backend/src/main/resources/application.yml`
- **AI Integration**: OpenRouter or DeepSeek API (keys stored in environment variables)
- **Prompts**: `Prompts.java` - system prompts for analysis and dojo chat
- **API Response**: All responses wrapped in `ResultBean` with structure `{code, message, data}`

### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /insight/analyze | Analyze conversation (temp 0.7) |
| POST | /insight/dojo/chat | Dojo chat simulation (temp 0.8) |
| GET | /insight/dojo/config | Get dojo config (characters/scenarios) |
| GET | /insight/health | Health check |

### Key Configuration Files
- **Frontend proxy**: `vite.config.js` - proxies `/insight` and `/api` to backend
- **Frontend env**: `frontend/.env.development` - `VITE_API_BASE_URL`, `VITE_USE_MOCK`
- **Backend env**: `backend/src/main/resources/application.yml` - DB, Redis, AI API keys

## Code Conventions

### Vue Components
- Use `<script setup>` with Composition API
- Composables use `use` prefix (e.g., `useChatApi`)
- Props with `defineProps`, events with `defineEmits`

### Java Backend
- Constructor injection via `@RequiredArgsConstructor` (Lombok)
- `@Slf4j` for logging
- `@RestControllerAdvice` for global exception handling
- Return `ResultBean` for all API responses

### Naming
- Vue components: PascalCase (`UserProfile.vue`)
- Composables/utils: camelCase with `use` prefix
- Java classes: PascalCase, methods: camelCase
- CSS classes: kebab-case (Tailwind utilities)

## Important Notes

- **API Security**: All AI API calls go through backend proxy - never call OpenRouter/DeepSeek directly from frontend
- **Mobile Development**: Use LAN IP (not `localhost`) when testing Android on device
- **Dojo Characters**: Defined in `DojoConfig.java` - 4 personality types (controlling, avoidant, people-pleasing, narcissistic) + 2 scenarios
- **AI Temperature**: Analysis uses 0.7, Dojo chat uses 0.8
