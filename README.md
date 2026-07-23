# Statis

Handball team management and statistics platform.

Built as part of Proyecto Final (2025A) at ITBA — Instituto Tecnológico de Buenos Aires.

## Overview

Statis allows handball institutions (clubs/schools) to manage their teams, schedule matches and training sessions, record match events in real time, and compute detailed statistics at the team and player level.

## Architecture

The project is a monorepo with two main components:

- **`app/`** — Mobile client built with React Native and Expo.
- **`api/`** — REST API built with Spring Boot and PostgreSQL.

### Frontend

| Stack | Purpose |
|---|---|
| React Native 0.79 + Expo SDK 53 | Cross-platform mobile app |
| Expo Router | File-based navigation |
| TypeScript | Type safety |
| Firebase Auth | Authentication (email/password) |
| TanStack React Query | Server state + offline cache |
| Zod + React Hook Form | Validation and forms |
| twrnc | Tailwind-style styling |

### Backend

| Stack | Purpose |
|---|---|
| Java 24 + Spring Boot 3.4 | Application framework |
| Spring Security + OAuth2 Resource Server | JWT authentication (Firebase ID tokens) |
| Spring Data JPA + PostgreSQL 17 | Persistence |
| Docker Compose | Dev environment (DB + Mock OAuth2) |
| SpringDoc OpenAPI | API documentation (`/swagger-ui.html`) |

## Project Structure

```
pf-2025a-statis/
├── app/                          # Expo mobile client
│   ├── app/                      #   File-based routes
│   │   ├── (auth)/               #     Login, register, password reset
│   │   └── (main)/               #     Tabs, admin screens, stats, matches
│   ├── api/                      #   API service layer (Axios + Zod schemas)
│   ├── components/               #   UI components
│   ├── hooks/                    #   React Query hooks
│   ├── providers/                #   Auth and Query providers
│   └── firebase.config.js        #   Firebase initialization
├── api/                          # Spring Boot REST API
│   ├── src/main/java/...         #   Domain modules (user, institution, team, match, training, stat)
│   ├── compose.yaml              #   Docker Compose services
│   └── makefile                  #   Dev commands
└── LICENSE                       # MIT
```

## Getting Started

### Prerequisites

- Node.js 18+ and npm
- Java 24+
- Docker and Docker Compose
- GNU Make

### Backend

```bash
cd api
make dev        # Starts the API + PostgreSQL + Mock OAuth2 Server
```

The API runs at `http://localhost:8080`. Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

### Frontend

```bash
cd app
cp .env.example .env    # Fill in Firebase config and API base URL
npm install
npx expo start
```

Scan the QR code with Expo Go or run on a simulator.

## Authentication

The app uses Firebase Auth for sign-in. On login, the Firebase ID token is sent as a Bearer token in the `Authorization` header. The backend validates it against Firebase's public keys via Spring Security's OAuth2 Resource Server.

## Key Features

- **Institution & team management** — Create institutions, add teams, invite members
- **Match scheduling** — Create matches, assign players, record events (shots, fouls, turnovers, sanctions)
- **Training sessions** — Schedule trainings, track player attendance and absences
- **Statistics** — Aggregated team stats, individual player stats, per-match breakdowns, shot zone heatmaps, goalkeeper performance

## License

MIT — see [LICENSE](LICENSE).
