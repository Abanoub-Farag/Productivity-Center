# Architecture

The application is a monorepo with an Angular frontend and a Spring Boot backend. The backend is a single application organized by domain packages. Controllers expose HTTP endpoints, services coordinate operations, and Spring Data repositories access PostgreSQL.

## Runtime layout

```mermaid
flowchart LR
    B[Browser / Angular] -->|HTTP via proxy in Compose| N[Nginx in Compose]
    subgraph Backend[Spring Boot process]
        A[REST controllers and services]
        S[Scheduled jobs]
    end
    A --> P[(PostgreSQL)]
    A --> R[(Redis)]
    N -->|Web requests| F[Frontend server]
    N -->|API requests| A
    F -. serves application .-> B
    S --> P
```

The diagram shows the Compose entry point and the browser's API interaction. Scheduled jobs run inside the backend process. In `compose.yml`, Nginx forwards `/api/` to the backend and other requests to the frontend. The frontend uses an empty API base in the development environment file and a configured remote base in the default environment file. Check the selected build configuration when tracing a request.

## Backend boundaries

Domain packages separate accounts, rooms, tasks, timers and analytics. Within most domains, controllers handle HTTP, services implement operations, repositories handle persistence, and DTOs and MapStruct mappers define API representations. The shared exception handler formats errors. Service methods frequently use transactions for writes and read-only transactions for queries.

PostgreSQL is the durable store. Flyway migrations define schema changes and Hibernate is configured to validate the schema. Redis cache infrastructure is configured in `RedisCacheConfig`; room deletion explicitly evicts the room-members cache entry. Do not assume all reads are cached.

The backend also runs scheduled work within the same application process. Presence and timer timeout jobs operate on persisted records. Registration publishes a Spring event handled by a profile setup listener, keeping profile creation separate from the registration service.

## Frontend boundaries

Angular routes lazy-load feature components. Shared services and HTTP interceptors live in `core`, while feature services and facades hold feature-specific HTTP calls and state. Facades use Angular signals and RxJS to connect requests to views. The build includes an SSR server entry point, but the server route configuration currently selects client rendering for all paths.

See [Components](components.md) for request sequences and [Project structure](project-structure.md) for code locations.
