# F1 App — API Integration Status (Flutter)

> **Base URL**: `http://localhost:8082`
> **Auth**: JWT Bearer token (24h expiry) — obtained from `/f1/auth/login` or `/f1/auth/register`
> **Last updated**: 2026-05-26

---

## Legend

| Symbol | Meaning |
|--------|---------|
| ✅ | Integrated in Flutter |
| ⬜ | Not yet integrated |
| 🔴 | Backend done — Flutter pending |

---

## Authentication

| Method | Endpoint | Description | Flutter |
|--------|----------|-------------|---------|
| POST | `/f1/auth/register` | Register new user | ⬜ |
| POST | `/f1/auth/login` | Login user, returns JWT | ⬜ |

---

## User Profile

> Requires JWT `Authorization: Bearer <token>`

| Method | Endpoint | Description | Flutter |
|--------|----------|-------------|---------|
| GET | `/f1/users/me` | Get authenticated user profile | ⬜ |
| PUT | `/f1/users/me` | Update username / favorite driver & team | ⬜ |

---

## Races

> Public — no auth required

| Method | Endpoint | Description | Query Params | Flutter |
|--------|----------|-------------|--------------|---------|
| GET | `/f1/races` | Get all races for a season | `year` (default: 2025) | ⬜ |
| GET | `/f1/races/{id}` | Get single race details | — | ⬜ |
| GET | `/f1/races/{id}/results` | Get race results (sorted by finish) | — | ⬜ |

---

## Drivers

> Public — no auth required

| Method | Endpoint | Description | Query Params | Flutter |
|--------|----------|-------------|--------------|---------|
| GET | `/f1/drivers` | Get all drivers for a season | `year` (default: 2025) | ⬜ |
| GET | `/f1/drivers/season/{year}` | Get drivers for specific season | — | ⬜ |
| GET | `/f1/drivers/{id}` | Get single driver with season stats | `year` (default: 2025) | ⬜ |

---

## Teams

> Public — no auth required

| Method | Endpoint | Description | Query Params | Flutter |
|--------|----------|-------------|--------------|---------|
| GET | `/f1/teams` | Get all teams for a season | `year` (default: 2025) | ⬜ |
| GET | `/f1/teams/{id}` | Get single team | — | ⬜ |

---

## Tracks

> Public — no auth required

| Method | Endpoint | Description | Flutter |
|--------|----------|-------------|---------|
| GET | `/f1/tracks` | Get all tracks | ⬜ |
| GET | `/f1/tracks/{id}` | Get single track with holder info | ⬜ |

---

## Standings

> Public — no auth required

| Method | Endpoint | Description | Query Params | Flutter |
|--------|----------|-------------|--------------|---------|
| GET | `/f1/standings/drivers` | Driver championship standings (by points) | `year` (default: 2025) | ⬜ |
| GET | `/f1/standings/constructors` | Constructor championship standings (by points) | `year` (default: 2025) | ⬜ |

---

## Live Data

> Public — no auth required | Data proxied from `api.openf1.org`
> Default params: `session_key=latest`, `meeting_key=latest`

| Method | Endpoint | Description | Flutter |
|--------|----------|-------------|---------|
| GET | `/f1/live/sessions` | F1 sessions for a meeting | ⬜ |
| GET | `/f1/live/meetings` | F1 meetings / events | ⬜ |
| GET | `/f1/live/drivers` | Live driver data (position, gaps, lap) | ⬜ |
| GET | `/f1/live/laps` | Lap timing data | ⬜ |
| GET | `/f1/live/intervals` | Gap / interval data between drivers | ⬜ |
| GET | `/f1/live/positions` | Live driver positions | ⬜ |
| GET | `/f1/live/pits` | Pit stop information | ⬜ |
| GET | `/f1/live/stints` | Tire stint information | ⬜ |
| GET | `/f1/live/race-control` | Race control messages (flags, SC, VSC, DRS) | ⬜ |
| GET | `/f1/live/weather` | Weather data (air/track temp, rainfall) | ⬜ |
| GET | `/f1/live/starting-grid` | Starting grid information | ⬜ |
| GET | `/f1/live/session-result` | Final session results | ⬜ |
| GET | `/f1/live/champ-drivers` | Driver championship live data | ⬜ |
| GET | `/f1/live/champ-teams` | Team/constructor championship live data | ⬜ |
| GET | `/f1/live/timing` | Full aggregated live timing snapshot | ⬜ |
| GET | `/f1/live/stream` | **SSE stream** — live timing push every 10s (`text/event-stream`) | ⬜ |

---

## Summary

| Category | Total Endpoints | Integrated | Remaining |
|----------|----------------|------------|-----------|
| Auth | 2 | 0 | 2 |
| User Profile | 2 | 0 | 2 |
| Races | 3 | 0 | 3 |
| Drivers | 3 | 0 | 3 |
| Teams | 2 | 0 | 2 |
| Tracks | 2 | 0 | 2 |
| Standings | 2 | 0 | 2 |
| Live Data | 16 | 0 | 16 |
| **Total** | **32** | **0** | **32** |

> Update the table above and change ⬜ → ✅ as endpoints are integrated in Flutter.

---

## Notes

- The SSE stream (`/f1/live/stream`) requires special handling in Flutter — use `http` package with chunked response or the `eventsource` package, not a standard `http.get`.
- Live endpoints default to `latest` session/meeting — pass explicit keys when targeting a specific race weekend.
- JWT tokens expire after **24 hours**; implement token refresh or re-login logic in Flutter.
