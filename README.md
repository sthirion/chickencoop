# 🐔 Chicken Coop Manager

A full-stack application for managing chickens and tracking daily egg production.

## Overview

This application helps you manage your chicken coop by:

- **Tracking your chickens** (name, breed, birth year, leg bands)
- **Adding, editing, and removing chickens** with soft-delete functionality
- **Recording daily egg production** per chicken
- **Viewing performance leaderboards** ranked by egg production
- **Managing custom breeds** with performance statistics
- **Analyzing egg production trends** with detailed daily breakdowns

## Technology Stack

### Backend

- **Java Spring Boot 3.2.0** - REST API framework
- **Spring Security** - JWT-based authentication
- **H2 Database** - File-based database for persistent storage
- **Spring Data JPA** - Database access layer
- **Maven** - Build and dependency management
- **JaCoCo** - Code coverage reporting

### Frontend

- **Vite** - Fast development server and build tool
- **React 19** - UI framework
- **TypeScript** - Type-safe JavaScript
- **CSS3** - Modern styling with gradients and responsive design
- **Vitest** - Testing framework with V8 coverage

## Project Structure

```
se4qe-sthirion/
├── backend/                           # Spring Boot application
│   ├── src/main/java/com/thirion/chickencoop/
│   │   ├── entity/                   # JPA entities (Chicken, EggRecord, User)
│   │   ├── repository/               # Data repositories
│   │   ├── controller/               # REST controllers
│   │   ├── service/                  # Business logic layer
│   │   ├── security/                 # JWT authentication & filters
│   │   ├── config/                   # Security & app configuration
│   │   ├── dto/                      # Data transfer objects
│   │   └── ChickenCoopApplication.java
│   ├── src/main/resources/
│   │   └── application.properties    # Database and server config
│   ├── src/test/java/                # JUnit tests
│   └── pom.xml                       # Maven dependencies
│
└── frontend/                          # Vite + React application
    ├── src/
    │   ├── components/               # React components
    │   │   ├── AuthForm.tsx          # Login/Register form (invite-only)
    │   │   ├── BreedManager.tsx      # Breed management interface
    │   │   ├── BreedPerformance.tsx  # Breed leaderboard
    │   │   ├── ChickenForm.tsx       # Create/edit chicken form
    │   │   ├── ChickenList.tsx       # List all chickens (co-located tests)
    │   │   ├── EggTracker.tsx        # Log egg production (co-located tests)
    │   │   ├── Performance.tsx       # Individual chicken leaderboard (co-located tests)
    │   │   └── UserMenu.tsx          # User profile menu
    │   ├── services/                 # API service layer
    │   │   ├── api.ts                # Centralized API calls
    │   │   └── authService.ts        # JWT token management
    │   ├── types/                    # TypeScript interfaces
    │   ├── App.tsx                   # Main application component
    │   └── App.css                   # Application styles
    └── package.json                  # npm dependencies
```

## Prerequisites

- **Java 21 LTS** (recommended - required for full test compatibility)
  - ⚠️ **Important**: Java 25 is not yet supported by JaCoCo and Mockito/Byte Buddy testing tools
  - Use Java 21, 17, or 11 for best compatibility
- **Maven 3.6+**
- **Node.js 20+** and npm (required for Vitest V8 coverage)

## Getting Started

### 1. Start the Backend

```bash
cd backend
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

On first boot the database is empty and a local admin account is created automatically:

| Field | Value |
|-------|-------|
| Email | `admin@example.com` |
| Password | `admin` |

Log in at `http://localhost:5173` with those credentials to get started.

#### Starting with Seed Data

To start the backend with sample data pre-populated, use the `--seed-data` flag:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.arguments="--seed-data"
```

This seed data will persist until you restart the backend.

### Authentication Endpoints

- `POST /api/auth/register` - Register with a valid invite token (invite-only)
- `POST /api/auth/login` - Authenticate and receive JWT token

### Chicken Endpoints (Authenticated)

- `GET /api/chickens` - List all alive chickens
- `GET /api/chickens/{id}` - Get specific chicken details
- `POST /api/chickens` - Create a new chicken
- `PUT /api/chickens/{id}` - Update chicken information
- `DELETE /api/chickens/{id}` - Soft delete a chicken (mark as dead)
- `GET /api/chickens/breed-performance` - Get breed performance leaderboard (public)

### Egg Record Endpoints (Authenticated)

- `GET /api/egg-records` - List all egg records
- `GET /api/egg-records/date/{date}` - Get records for a specific date
- `GET /api/egg-records/chicken/{chickenId}` - Get records for a specific chicken
- `POST /api/egg-records` - Record eggs laid today
- `DELETE /api/egg-records/{id}` - Delete an egg record
- `GET /api/egg-records/performance` - Get individual chicken performance statistics (public)

### Breed Endpoints

- `GET /api/breeds` - List all available breeds (public)
- `GET /api/breeds/{id}` - Get specific breed details (public)
- `POST /api/breeds` - Create a new breed (authenticated)
- `DELETE /api/breeds/{id}` - Delete a breed (authenticated)

### 2. Start the Frontend

In a new terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend will start on `http://localhost:5173`

### 3. Open the Application

Navigate to `http://localhost:5173` in your web browser.

## Authentication & Security

- **User Registration**: Invite-only — request an invite link from an existing member
- **JWT Authentication**: Secure token-based authentication
- **Protected Routes**: Most endpoints require authentication
- **Public Access**: Performance leaderboard available without login
- **Session Persistence**: Stay logged in across page refreshes

## Features

### Chicken Management

- **Add Chickens**: Enter name, breed, birth year, and leg band info
- **Leg Band Tracking**: Color and position tracking for individual identification
- **Edit Chickens**: Update chicken information anytime
- **Soft Delete**: Mark chickens as dead without losing historical data
- **View Age**: Automatically calculates age from birth year
- **Breed Selection**: Choose from predefined or custom breeds

### Egg Tracking

- **Record Eggs**: Select a chicken, date, and number of eggs laid
- **View History**: See all egg records with chicken names
- **Daily Tracking**: Track production on a per-chicken, per-day basis

### Performance Leaderboards

#### Individual Chicken Performance
- **Rankings**: View chickens ranked by total eggs and average eggs per day
- **Daily Breakdown**: See egg production for each day of the selected period in a visual table
- **Month/Year Selection**: Choose any month to view historical performance
- **Days Active**: Track how many days each chicken has been laying since their first egg
- **Detailed Analytics**: View total eggs, average per day, and daily records

#### Breed Performance Leaderboard
- **Breed Rankings**: Ranked by average eggs per day across all chickens
- **Top 3 Medals**: 🥇 Gold, 🥈 Silver, 🥉 Bronze for top performing breeds
- **Public Access**: View leaderboards without authentication
- **Performance Metrics**: Total eggs, average eggs/day, chicken count, days laying
- **Aggregated Stats**: See which breeds are most productive in your coop

### Breed Management

- **Create Breeds**: Add custom chicken breeds to your coop
- **Delete Breeds**: Remove breeds you no longer use
- **Public Breed List**: View all available breeds without login
- **Performance Tracking**: See which breeds are most productive
- **Breed Association**: Assign breeds to individual chickens

### Theme Support

- **Light Theme**: Clean, bright interface for daytime use
- **Dark Theme**: Easy on the eyes for evening work
- **System Theme**: Automatically follows your OS/browser preference
- **Persistent**: Your theme choice is saved across sessions

## Database

The application uses an H2 file-based database that:

- Automatically creates and updates the schema on startup
- Persists data across restarts (stored at `/data/chickencoop/db` in production)
- Uses in-memory mode locally (`jdbc:h2:mem`) for development

## API Examples

### Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123","fullName":"John Doe"}'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'
```

Response includes JWT token:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "fullName": "John Doe"
}
```

## Inviting a New User (Admin only)

Registration is closed by default. To invite someone, generate a single-use invite link using your admin JWT.

### Step 1 — Get your JWT (login)

**PowerShell:**
```powershell
$resp = Invoke-RestMethod -Uri "https://chickencoop.thirion.org/api/auth/login" `
  -Method POST -ContentType "application/json" `
  -Body '{"email":"<your-email>","password":"<your-password>"}'
$token = $resp.token
```

**curl:**
```bash
TOKEN=$(curl -s -X POST https://chickencoop.thirion.org/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"<your-email>","password":"<your-password>"}' \
  | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
```

### Step 2 — Create an invite

**PowerShell:**
```powershell
$invite = Invoke-RestMethod -Uri "https://chickencoop.thirion.org/api/admin/invites" `
  -Method POST -ContentType "application/json" `
  -Headers @{ Authorization = "Bearer $token" }

Write-Host "Send this link: https://chickencoop.thirion.org?invite=$($invite.token)"
Write-Host "Expires: $($invite.expiresAt)"
```

**curl:**
```bash
curl -s -X POST https://chickencoop.thirion.org/api/admin/invites \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json"
```

### Step 3 — Send the link

Share the URL with the person you want to invite:
```
https://chickencoop.thirion.org?invite=<token>
```

The link opens the registration form pre-loaded with the invite token. It expires after **7 days** and can only be used once.

### Create a Chicken (Authenticated)

```bash
curl -X POST http://localhost:8080/api/chickens \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Henrietta","breed":"Rhode Island Red","birthYear":2022}'
```

### Record Eggs

```bash
curl -X POST http://localhost:8080/api/egg-records \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{"date":"2025-12-10","count":2,"chickenId":1}'
```

## Testing

### Backend Tests

Run JUnit tests with Maven:

```bash
cd backend
mvn test
```

Tests cover service layer logic, performance calculations, and bug fixes.

### Frontend Tests

Run Vitest tests:

```bash
cd frontend
npm test
```

Tests include component rendering, user interactions, and bug regression tests for the Performance leaderboard.

## CI/CD Pipeline

The project includes a GitHub Actions workflow for automated testing and deployment.

### Workflow Features

**Triggered on:**

- Pull requests to `main` or `develop` branches
- Manual workflow dispatch

**Build & Test Stage:**

1. **Backend:**
   - Compiles with Maven
   - Runs JUnit tests with JaCoCo coverage
   - Enforces 60% minimum coverage
   - Uploads coverage reports as artifacts

2. **Frontend:**
   - Installs dependencies
   - Runs ESLint linting
   - Builds TypeScript/React application
   - Runs Vitest tests with coverage
   - Enforces 60% minimum coverage
   - Uploads coverage reports as artifacts

3. **PR Comments:**
   - Posts coverage summary table on pull requests
   - Shows pass/fail status for both components

**Deploy Stage** (on merged PRs):

- Currently manual: deploy with `hetzner-deploy` after merging (see [Deployment](#deployment))

### Viewing Reports

After each workflow run:

1. Go to the Actions tab in GitHub
2. Click on the workflow run
3. Download artifacts (coverage reports, test results, deployment info)

Coverage reports are retained for 30 days, deployment info for 90 days.

## Development

### Code Quality & Pre-commit Hooks

The project uses **Husky** to automatically run linting and tests before each commit, ensuring code quality is maintained.

**Frontend pre-commit checks:**

- ESLint validation (all TypeScript/React files)
- Vitest unit tests (all 16 tests must pass)

**Setup:**

```bash
cd frontend
npm install  # Automatically installs Husky hooks
```

**Manual checks:**

```bash
# Run linting
cd frontend
npm run lint

# Run tests
npm test
```

### Build Backend

```bash
cd backend
mvn clean package
```

### Build Frontend for Production

```bash
cd frontend
npm run build
```

## Deployment

Hosted on a Hetzner VPS (Ubuntu, Nuremberg) and deployed with the `hetzner-deploy` repo.

- **Backend**: Spring Boot systemd service `chickencoop`, running as the `chickencoop` user. Each deploy goes to `/opt/chickencoop/releases/<timestamp>` and a `current` symlink is switched, so rollback is instant.
- **Frontend**: Nginx static files at `/var/www/chickencoop/`
- **Live URL**: https://chickencoop.thirion.org

### Deploy

From a checkout of `hetzner-deploy` (manifests `sites/chickencoop-api.json` and `sites/chickencoop.json`):

```powershell
deploy.ps1 -Site chickencoop-api             # build the jar, back up the database, switch release, health check
deploy.ps1 -Site chickencoop                 # build and upload the frontend
deploy.ps1 -Site chickencoop-api -Rollback   # previous release and the database backup taken before the newer one
```

A deploy backs up `/data/chickencoop` first, and puts the code and the data back if the health check
(`/api/breeds`) fails. The frontend build needs `VITE_API_URL=https://chickencoop.thirion.org/api`,
which the manifest sets; without it the app calls `http://localhost:8080/api`.

The production secrets (`JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `FRONTEND_URL`) are in
`/opt/chickencoop/shared/.env` on the server, not in the repo or the systemd unit. The same file sets
`SERVER_ADDRESS=127.0.0.1` (the app listens on loopback only, behind Nginx) and
`SPRING_DATASOURCE_URL=jdbc:h2:file:/data/chickencoop/db`, which overrides the properties file so H2
does not open its auto-server network port.

### Server access

```powershell
ssh hetzner      # ssh config alias for the VPS
```

### Useful Server Commands

```bash
# Logs
journalctl -u chickencoop -f

# Restart backend
systemctl restart chickencoop

# Nginx reload
systemctl reload nginx

# Cert renewal check
certbot renew --dry-run
```

### Key Server Paths

| Path | Purpose |
|------|---------|
| `/opt/chickencoop/current/` | Active release (the jar) |
| `/opt/chickencoop/shared/.env` | Production secrets |
| `/opt/chickencoop/shared/backups/` | Data backups taken before each deploy |
| `/data/chickencoop/db.mv.db` | H2 database |
| `/var/www/chickencoop/` | Frontend static files |
| `/etc/nginx/sites-available/chickencoop` | Nginx config |

## License

MIT
