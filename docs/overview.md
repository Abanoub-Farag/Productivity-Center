# Project overview

Productivity Center (Virtual Workspace) is a web application for people who study or work in shared virtual rooms. It combines room presence with personal productivity tools so users can see who is active while tracking tasks and focus sessions.

## Main features

- Account registration and login, with editable profiles and profile pictures.
- Create, browse, update and delete rooms with public or private visibility; bookmark favorite rooms.
- Join rooms and view members. Periodic HTTP heartbeats update activity, and scheduled backend work marks inactive members offline.
- Manage personal tasks and start or complete room timer sessions.
- View a dashboard combining task and focus analytics.

The Angular application provides the user interface. A Spring Boot API handles application operations and persists data in PostgreSQL. Redis is configured as the backend cache provider. See [Architecture](architecture.md) for the runtime layout and [Components](components.md) for representative flows.

The repository includes timer session and presence scheduling in the backend. Presence is refreshed through polling; the implementation described here does not use a WebSocket connection for it.
