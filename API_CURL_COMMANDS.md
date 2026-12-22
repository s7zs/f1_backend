# F1 Backend — curl Commands

Base URL: `http://localhost:8082`

All timing commands use `curl-format.txt` for performance metrics.  
For endpoints that require a JWT, replace `YOUR_TOKEN` with the token returned from `/f1/auth/login`.

---

## Auth

### Register
```bash
curl -w "@curl-format.txt" -o /dev/null -s -X POST http://localhost:8082/f1/auth/register \ -H "Content-Type: application/json" \ -d '{"username": "johndoe", "email": "john@example.com", "password": "password123"}'
```
curl -w "@curl-format.txt" -o /dev/null -s -X POST http://localhost:8082/f1/auth/register \
### Login
```bash
curl -w "@curl-format.txt" -o /dev/null -s -X POST http://localhost:8082/f1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "john@example.com", "password": "password123"}'
```

---

## Users (JWT required)

### Get my profile
```bash
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8082/f1/users/me \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Update my profile
```bash
curl -w "@curl-format.txt" -o /dev/null -s -X PUT http://localhost:8082/f1/users/me \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"username": "newname", "favoriteDriverId": 1, "favoriteTeamId": 2}'
```

---

## Drivers

### Get all drivers (default year 2025)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/drivers"
```

### Get all drivers for a specific year
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/drivers?year=2024"
```

### Get drivers by season
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/drivers/season/2025"
```

### Get single driver
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/drivers/1?year=2025"
```

---

## Teams

### Get all teams (default year 2025)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/teams"
```

### Get all teams for a specific year
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/teams?year=2024"
```

### Get single team
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/teams/1"
```

---

## Races

### Get all races (default year 2025)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/races"
```

### Get all races for a specific year
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/races?year=2024"
```

### Get single race
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/races/1"
```

### Get race results
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/races/1/results"
```

---

## Tracks

### Get all tracks
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/tracks"
```

### Get single track
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/tracks/1"
```

---

## Standings

### Driver championship standings (default year 2025)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/standings/drivers"
```

### Driver standings for a specific year
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/standings/drivers?year=2024"
```

### Constructor championship standings (default year 2025)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/standings/constructors"
```

### Constructor standings for a specific year
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/standings/constructors?year=2024"
```

---

## Live Data (OpenF1 proxy)

All `/f1/live/*` endpoints accept optional query params: `session_key`, `meeting_key`, `driver_number`, etc.  
Defaults to `session_key=latest` and `meeting_key=latest` when omitted.

### Aggregated live timing snapshot
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/timing"
```

### Sessions
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/sessions"
```

### Sessions filtered by meeting
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/sessions?meeting_key=latest"
```

### Meetings
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/meetings"
```

### Drivers (live session)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/drivers"
```

### Laps
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/laps"
```

### Laps for a specific driver
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/laps?driver_number=1"
```

### Intervals (gaps between cars)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/intervals"
```

### Positions
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/positions"
```

### Pit stops
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/pits"
```

### Stints (tyre info)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/stints"
```

### Race control messages
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/race-control"
```

### Weather
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/weather"
```

### Starting grid
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/starting-grid"
```

### Session result (classification)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/session-result"
```

### Championship driver standings (live)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/champ-drivers"
```

### Championship team standings (live)
```bash
curl -w "@curl-format.txt" -o /dev/null -s "http://localhost:8082/f1/live/champ-teams"
```

### SSE live timing stream (keeps connection open)
```bash
curl -N http://localhost:8082/f1/live/stream \
  -H "Accept: text/event-stream"
```

---

## curl-format.txt

Create this file alongside your curl commands:

```
    time_namelookup:  %{time_namelookup}s\n
       time_connect:  %{time_connect}s\n
    time_appconnect:  %{time_appconnect}s\n
   time_pretransfer:  %{time_pretransfer}s\n
      time_redirect:  %{time_redirect}s\n
 time_starttransfer:  %{time_starttransfer}s\n
                    ----------\n
         time_total:  %{time_total}s\n
        http_code:    %{http_code}\n
```
