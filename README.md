# Leave Request API

Spring Boot REST API for employee leave requests, backed by MySQL.

## Run
    docker compose up -d
    mvn spring-boot:run

## Test (uses in-memory H2, no MySQL needed)
    mvn test

## Endpoints
| Method | Path | Purpose |
|---|---|---|
| POST | /api/leaves | Create a request |
| GET | /api/leaves/{id} | Fetch one |
| GET | /api/leaves?employeeId=1 | List for an employee |
| PATCH | /api/leaves/{id}/approve | Approve |
| PATCH | /api/leaves/{id}/reject | Reject |

Create body: `{"employeeId":1,"startDate":"2027-01-10","endDate":"2027-01-12","reason":"Family event"}`

## Known limitations
- No authentication
- Concurrent creates can bypass the overlap check

## Deploy on Vercel
Vercel builds `Dockerfile.vercel`. Set these environment variables to a hosted MySQL database:

- `DB_URL` (format: `jdbc:mysql://HOST:PORT/DATABASE?sslMode=REQUIRED`)
- `DB_USER`
- `DB_PASSWORD`

The API has no authentication, so use demo data only.
