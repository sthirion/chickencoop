# Chicken Coop Manager - Frontend

React + TypeScript + Vite frontend application for managing chickens and tracking egg production.

## Technology Stack

- **React 19.2** - UI framework with modern hooks
- **TypeScript** - Type-safe development
- **Vite 5** - Fast development server and build tool
- **Vitest** - Testing framework with V8 coverage
- **ESLint 9** - Code quality and consistency

## Prerequisites

- **Node.js 20+** and npm (required for Vitest V8 coverage)
- Backend API running on `http://localhost:8080`

## Getting Started

### Install Dependencies

```bash
npm install
```

### Development Server

```bash
npm run dev
```

The application will start on `http://localhost:5173`

### Build for Production

```bash
npm run build
```

## Testing

### Run Tests

```bash
npm test
```

### Run Tests with UI

```bash
npm test:ui
```

### Generate Coverage Report

```bash
npm test:coverage
```

View coverage at: `coverage/index.html`

**Current Status:**

- ✅ 16/16 tests passing
- ✅ 0 ESLint errors
- ✅ 73.1% code coverage (exceeds 60% target)

## Code Quality

### Linting

```bash
npm run lint
```

The project uses ESLint 9 with TypeScript-aware rules and React best practices.

### Pre-commit Hooks

Husky runs linting and tests before each commit to ensure code quality.

## Project Structure

```
frontend/
├── src/
│   ├── components/       # React components
│   │   ├── AuthForm.tsx       # Login/registration
│   │   ├── ChickenList.tsx    # Chicken CRUD operations
│   │   ├── ChickenForm.tsx    # Add/edit chicken form
│   │   ├── EggTracker.tsx     # Daily egg recording
│   │   └── Performance.tsx    # Leaderboard & analytics
│   ├── services/         # API service layer
│   │   ├── api.ts             # HTTP client & endpoints
│   │   └── authService.ts     # Authentication logic
│   ├── types/            # TypeScript interfaces
│   ├── App.tsx           # Main application
│   └── main.tsx          # Entry point
├── public/               # Static assets
└── test/                 # Test utilities
```

## Features

- **Authentication**: JWT-based login/registration
- **Chicken Management**: CRUD operations for chickens
- **Egg Tracking**: Daily egg production recording
- **Performance Dashboard**: Rankings and analytics
- **Theme Support**: Light/dark/system themes
- **Responsive Design**: Mobile-friendly interface

## Environment Variables

The application uses the following default configuration:

- **API URL**: `http://localhost:8080` (development)
- **Production API**: Configured during build via `VITE_API_URL`

## Browser Support

- Modern evergreen browsers (Chrome, Firefox, Safari, Edge)
- ES2020+ JavaScript features
- CSS Grid and Flexbox

---

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Babel](https://babeljs.io/) (or [oxc](https://oxc.rs) when used in [rolldown-vite](https://vite.dev/guide/rolldown)) for Fast Refresh
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/) for Fast Refresh

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend updating the configuration to enable type-aware lint rules:

```js
export default defineConfig([
  globalIgnores(["dist"]),
  {
    files: ["**/*.{ts,tsx}"],
    extends: [
      // Other configs...

      // Remove tseslint.configs.recommended and replace with this
      tseslint.configs.recommendedTypeChecked,
      // Alternatively, use this for stricter rules
      tseslint.configs.strictTypeChecked,
      // Optionally, add this for stylistic rules
      tseslint.configs.stylisticTypeChecked,

      // Other configs...
    ],
    languageOptions: {
      parserOptions: {
        project: ["./tsconfig.node.json", "./tsconfig.app.json"],
        tsconfigRootDir: import.meta.dirname,
      },
      // other options...
    },
  },
]);
```

You can also install [eslint-plugin-react-x](https://github.com/Rel1cx/eslint-react/tree/main/packages/plugins/eslint-plugin-react-x) and [eslint-plugin-react-dom](https://github.com/Rel1cx/eslint-react/tree/main/packages/plugins/eslint-plugin-react-dom) for React-specific lint rules:

```js
// eslint.config.js
import reactX from "eslint-plugin-react-x";
import reactDom from "eslint-plugin-react-dom";

export default defineConfig([
  globalIgnores(["dist"]),
  {
    files: ["**/*.{ts,tsx}"],
    extends: [
      // Other configs...
      // Enable lint rules for React
      reactX.configs["recommended-typescript"],
      // Enable lint rules for React DOM
      reactDom.configs.recommended,
    ],
    languageOptions: {
      parserOptions: {
        project: ["./tsconfig.node.json", "./tsconfig.app.json"],
        tsconfigRootDir: import.meta.dirname,
      },
      // other options...
    },
  },
]);
```
