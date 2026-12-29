# Virtual Workspace (Productivity Center)

A full-stack monorepo application for virtual study and work spaces featuring heartbeat-based presence tracking, customizable rooms, task management, and session timers.

## Application URLs

- Frontend Application: `http://localhost:4200`
- Backend API Base: `http://localhost:8080/api/v1`
- Swagger UI Documentation: `http://localhost:8080/swagger-ui.html`
- OpenAPI Specification: `http://localhost:8080/v3/api-docs`
- Remote Dev API Tunnel: `https://vocalist-virtual-luckiness.ngrok-free.dev`

## Architecture and Core Features

- Backend: Java 21, Spring Boot 4.0.6, Spring Security with stateless JWT authentication, PostgreSQL, Redis distributed cache, Bucket4j rate limiting, Flyway database migrations, MapStruct compile-time DTO mappers.
- Frontend: Angular 22 with standalone components, SSR (Server-Side Rendering) and client hydration, reactive state facades, Lucide icons, custom SCSS/CSS design tokens (no external CSS frameworks).
- Authentication and Security: Stateless JWT token issuance and validation, refresh token rotation with database revocation, BCrypt password hashing, and per-IP rate limiting on authentication routes.
- User Profiles: Automatic profile initialization via Spring domain events upon registration, profile fetching, and profile metadata updates.
- Virtual Rooms: Public and private room creation, slice-based pagination, room metadata updates, room deletion, and personal favorite room bookmarking.
- Heartbeat Presence System: Client HTTP heartbeat signaling with a background scheduler disconnecting inactive participants after 30 seconds of inactivity, backed by Redis caching.
- Focus and Task Tools: Integrated room timer/stopwatch and user-scoped task management CRUD.

## Monorepo File Structure

```
Productivity-Center/
├── backend/                   # Spring Boot modular monolith backend
│   ├── src/main/java/app/virtual_workspace/
│   │   ├── accounts/          # Authentication, user entities, and profile domain
│   │   ├── config/            # Redis cache and Jackson JSON configurations
│   │   ├── exceptions/        # Centralized REST exception handler and error responses
│   │   ├── rooms/             # Room lifecycle, favorites, and room membership domain
│   │   ├── scheduling/        # Background scheduled presence eviction
│   │   ├── security/          # JWT filter, rate limiting filter, and security rules
│   │   ├── shared/            # Common API response structures
│   │   └── tasks/             # Task management domain
│   ├── src/main/resources/    # Application properties and Flyway SQL migrations
│   ├── Dockerfile             # Multi-stage container build for backend
│   ├── pom.xml                # Maven dependencies and build configuration
│   └── README.md              # Backend-specific architecture and API documentation
├── frontend/                  # Angular SSR web application
│   ├── src/app/
│   │   ├── core/              # Global interceptors, guards, toast/auth services, models
│   │   └── features/          # Domain feature components: auth, profile, rooms, not-found
│   ├── src/environments/      # Environment-specific API configuration
│   ├── dev-proxy.conf.json    # Proxy config for remote ngrok tunnel
│   ├── local-proxy.conf.json  # Proxy config for localhost backend
│   ├── proxy.conf.json        # Proxy config for Docker Compose backend service
│   ├── Dockerfile             # Container build for frontend client
│   ├── package.json           # Frontend dependencies and npm scripts
│   └── README.md              # Frontend-specific architecture and route documentation
├── docker-compose-dev.yml     # Multi-container local environment (db, redis, backend, frontend)
└── README.md                  # Project overview documentation
```

## CI and local development

CI runs on pushes to `main` and pull requests targeting `main`. Backend and frontend quality jobs run in parallel. After both succeed, the final job builds the backend and frontend Docker images. Images are built for validation and are not published.

The backend job checks Spotless formatting, compiles, runs JUnit tests and packages the Spring Boot JAR. Install JDK 21 and run these commands from the repository root.

| Task | Command |
| --- | --- |
| Format Java sources | `./backend/mvnw -f backend/pom.xml spotless:apply` |
| Check Java formatting | `./backend/mvnw -f backend/pom.xml spotless:check` |
| Run backend tests | `./backend/mvnw -f backend/pom.xml test` |
| Build the backend JAR | `./backend/mvnw -f backend/pom.xml package` |

Backend tests use an isolated in-memory H2 database and Hibernate schema creation. Production Flyway migrations are not exercised by this test configuration.

The frontend job installs the lockfile dependencies, checks Prettier formatting, runs Vitest through Angular CLI and builds the production application. Use Node.js 22.23.4 and run these commands from `frontend/`.

```bash
npm ci
npm run format        # Fix formatting
npm run format:check  # Check formatting
npm test -- --watch=false
npm run build
```

If formatting fails, run the corresponding format command, review the changes and rerun the check. To reproduce the final CI job from the repository root, run `docker build --tag productivity-center-backend:ci ./backend` and `docker build --tag productivity-center-frontend:ci ./frontend`.

## Subproject Documentation

- Backend details, configurations, and API endpoints: [backend/README.md](backend/README.md)
- Frontend details, routing, and component architecture: [frontend/README.md](frontend/README.md)

## Multi-Container Setup

Launch the stack using Docker Compose:

```bash
docker compose -f docker-compose-dev.yml up --build
```

