# Components and data flow

## Request handling

Frontend feature services use Angular `HttpClient` to call the `/api/v1` endpoints. Facades coordinate view state and requests where a feature needs shared state. The backend controller delegates to a domain service, which uses repositories for persistence and mappers for API DTOs. Responses commonly use the shared `ApiResponse` envelope.

```mermaid
sequenceDiagram
    participant V as Angular view
    participant F as Feature facade / service
    participant C as REST controller
    participant S as Domain service
    participant R as JPA repository
    participant D as PostgreSQL
    V->>F: User action
    F->>C: HTTP request
    C->>S: Domain operation
    S->>R: Read or write
    R->>D: SQL
    D-->>R: Result
    R-->>S: Entities or projections
    S-->>C: DTO or result
    C-->>F: HTTP response
    F-->>V: Update state
```

This is the typical path. Scheduled jobs and registration event listeners also invoke persistence without a browser request.

## Rooms and presence

`RoomsFacade` loads room lists and favorites through `RoomsDataService` and `FavoriteRoomService`. On the detail page, `RoomDetailFacade` requests membership, room data and favorite status, then sends a heartbeat immediately and every 25 seconds. Successful heartbeats increment a signal used to refresh the member list.

`RoomMembersController` delegates to `RoomMembersService`. The service creates or reactivates membership on join and updates the last-active timestamp on heartbeat. `RoomMembersStatusScheduler` runs every 30 seconds and marks online memberships with activity older than 30 seconds offline. Heartbeats update existing membership rows; they do not create them.

`RoomService` handles room CRUD, while `FavoriteRoomService` manages bookmarks. The room list excludes private rooms. See the respective services for operation-specific checks.

## Timers and tasks

`TimerFacade` manages the local timer display and delegates session requests to `TimerDataService`. `TimerSessionController` calls `TimerSessionService` to start or complete a persisted session. The service checks membership when starting and updates the membership timer flag. `TimerSessionScheduler` runs every 30 seconds and finalizes timed-out running sessions using the member's last-active time when available. Its query only selects sessions whose membership has `timerActive` set to true. The current frontend heartbeat sends an empty body, and the controller defaults that flag to false, so timeout finalization is not guaranteed after subsequent heartbeats.

`TaskFacade` uses the frontend `TaskService` for personal task operations. On the backend, `TaskController` delegates to the tasks domain's `TaskService`, which queries and updates tasks for the current user. Tasks are user-scoped even when displayed in the room detail panel.

## Accounts and analytics

`AuthService` manages frontend account state and calls the authentication endpoints. On registration, backend `UserAuthService` saves the user and publishes `UserRegisteredEvent`. `ProfileSetupListener` creates the associated profile. Profile operations are handled by `ProfileController` and `ProfileService`.

The analytics view requests `GET /api/v1/dashboard` with a date range through `AnalyticsDataService`. `DashboardController` delegates to `DashboardService`, which combines results from `TaskAnalyticsService` and `TimerSessionAnalyticsService`. Their repositories provide the underlying data for the response.

See [Project structure](project-structure.md) for source locations and [Architecture](architecture.md) for deployment boundaries.
