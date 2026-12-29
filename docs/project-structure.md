# Project structure

Paths below are relative to the repository root. Generated build output and installed dependencies are omitted.

```text
backend/
  pom.xml
  src/main/java/app/virtual_workspace/
    Application.java
    accounts/  rooms/  tasks/  timer/  analytics/
    config/  exceptions/  security/  shared/  scheduling/
  src/main/resources/
    application.properties
    db/migration/
  src/test/java/app/virtual_workspace/
frontend/
  package.json
  angular.json
  src/
    main.ts  main.server.ts  server.ts
    app/
      app.routes.ts  app.config.ts
      core/  features/
    environments/
nginx/nginx.conf
compose.yml
.github/workflows/
```

## Backend

- `Application.java` starts Spring Boot and enables caching, scheduling and method security.
- `accounts/` contains account, profile and authentication operations, including the registration event listener.
- `rooms/` contains room lifecycle, favorites and membership operations.
- `tasks/` contains personal task operations and task analytics. `timer/` contains timer sessions, timeout handling and focus analytics.
- `analytics/` combines task and timer analytics for the dashboard.
- `config/`, `exceptions/`, `security/` and `shared/` contain application configuration, API error handling, request authentication infrastructure and shared response or storage utilities. `scheduling/` contains the room presence scheduler.
- `src/main/resources/db/migration/` contains versioned Flyway SQL, with some files grouped in domain subdirectories. `application.properties` references environment variables for external services and application settings.
- `src/test/java/` contains backend tests. `pom.xml` declares dependencies and Maven build plugins.

## Frontend

- `src/main.ts` bootstraps the browser application. `main.server.ts` and `server.ts` provide server entry points.
- `src/app/app.routes.ts` defines navigation and lazy-loaded routes. `app.config.ts` registers routing and HTTP providers.
- `src/app/core/` contains shared services, models, guards, interceptors and toast UI.
- `src/app/features/` groups auth, profile, rooms, tasks and analytics. Feature folders contain views, models and services as needed. Room detail coordinates several facades.
- `src/environments/` supplies API base settings. `angular.json` defines build configurations and environment replacement.

## Operations

`compose.yml` defines frontend, backend, PostgreSQL, Redis and Nginx services. `nginx/nginx.conf` defines proxy routing. The backend and frontend each have a Dockerfile. `.github/workflows/docker-build.yml` contains the container build workflow.

See [Architecture](architecture.md) for runtime boundaries and [Components](components.md) for the main interactions.
