# APEX F1 Backend

REST API behind the APEX F1 app ([s7zs/apexf1_app](https://github.com/s7zs/apexf1_app)). It serves Formula 1 season data (races, drivers, teams, tracks, standings), proxies live timing from [OpenF1](https://openf1.org), and lets signed-in users make race and pit-stop predictions.

## Tech stack

- Java 21, Spring Boot 4 (Web MVC, WebFlux client, Data JPA, Security, Validation, Cache, Actuator)
- PostgreSQL 16
- JWT authentication (jjwt)
- Caffeine cache for live timing
- Maven wrapper, Docker / Docker Compose

## Getting started

### 1. Configure secrets

Secrets are read from environment variables. For local runs, put them in a `.env` file in the project root. Spring Boot and Docker Compose both read it, and it's gitignored.

```bash
cp .env.example .env
```

Then fill in `.env`:

| Variable | Required | Description |
|---|---|---|
| `DB_PASSWORD` | yes | Postgres password |
| `JWT_SECRET` | yes | Base64 JWT signing key, at least 32 bytes. Generate one with `openssl rand -base64 64` |
| `DB_URL` | no | Defaults to `jdbc:postgresql://localhost:5432/fromula1` |
| `DB_USERNAME` | no | Defaults to `postgres` |

### 2a. Run with Docker Compose

Starts Postgres and the API together:

```bash
docker compose up --build
```

### 2b. Or run locally

You need Java 21 and a Postgres database named `fromula1` (the spelling matches the config):

```bash
./mvnw spring-boot:run
```

Either way, the API runs at **http://localhost:8082**.

> Hibernate creates the tables on startup (`ddl-auto=update`), but the F1 reference data (races, drivers, teams, tracks and results) isn't seeded by this repo. Load it into the database separately.

## Authentication

Register or log in to get a JWT, then send it as a header on protected endpoints:

```
Authorization: Bearer <token>
```

Tokens expire after 24 hours. All `GET` endpoints for F1 data and live timing are public; profile and prediction endpoints need a token.

```bash
curl -X POST http://localhost:8082/f1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "john@example.com", "password": "password123"}'
```

## API overview

`year` defaults to `2025` wherever it's accepted.

### Auth (public)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/f1/auth/register` | Create an account (`username`, `email`, `password`) |
| POST | `/f1/auth/login` | Log in (`email`, `password`) and get a JWT |

### Users (token required)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/f1/users/me` | Current user's profile |
| PUT | `/f1/users/me` | Update username, favorite driver and team |

### Season data (public)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/f1/races?year=` | Races in a season |
| GET | `/f1/races/{id}` | One race |
| GET | `/f1/races/{id}/results` | Race results, in finishing order |
| GET | `/f1/drivers?year=` | Drivers in a season |
| GET | `/f1/drivers/season/{year}` | Drivers in a given season |
| GET | `/f1/drivers/{id}?year=` | One driver with season stats |
| GET | `/f1/teams?year=` | Teams in a season |
| GET | `/f1/teams/{id}` | One team |
| GET | `/f1/tracks` | All tracks |
| GET | `/f1/tracks/{id}` | One track |
| GET | `/f1/standings/drivers?year=` | Drivers' championship |
| GET | `/f1/standings/constructors?year=` | Constructors' championship |

### Predictions (token required)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/f1/predictions/race` | Predict a race winner (`raceId`, `predictedDriverId`) |
| POST | `/f1/predictions/pitstop` | Predict a driver's first pit-stop lap (`raceId`, `driverId`, `predictedLap`) |
| GET | `/f1/predictions/my?raceId=` | Your predictions for a race |

Submitting again for the same race and prediction type replaces your earlier prediction.

### Live timing (public, from OpenF1)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/f1/live/timing` | Combined snapshot: session, timing tower, race control, weather |
| GET | `/f1/live/stream` | Server-Sent Events stream of positions and intervals, pushed every 10 s |
| GET | `/f1/live/{resource}` | Pass-through to OpenF1, cached briefly with Caffeine. Query params are forwarded (for example `?session_key=latest`) |

`{resource}` is one of: `sessions`, `meetings`, `drivers`, `laps`, `intervals`, `positions`, `pits`, `stints`, `race-control`, `weather`, `starting-grid`, `session-result`, `champ-drivers`, `champ-teams`.

More example requests are in [API_CURL_COMMANDS.md](API_CURL_COMMANDS.md), and Flutter integration progress is tracked in [API_INTEGRATION_STATUS.md](API_INTEGRATION_STATUS.md).

## Tests

```bash
./mvnw test
```

Integration tests use the `test` profile with an in-memory H2 database. `F1BackendApplicationTests.contextLoads` runs without that profile, so it needs Postgres running.

## Project layout

```
src/main/java/com/f1/f1_backend/
├── users/        registration, login, profile
├── security/     JWT filter, security and CORS config
├── races/        races and results
├── drivers/
├── teams/
├── tracks/
├── standings/
├── predictions/  race-winner and pit-stop predictions
├── live/         OpenF1 pass-through endpoints and SSE stream
├── open_f1/      aggregated /f1/live/timing snapshot
├── config/       cache setup
└── exception/    global error handling
```
