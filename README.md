# TicketHive

A movie ticket booking backend I built with Java 21 and Spring Boot. Users sign in, pick a movie, choose seats, and pay. Seats are held for 10 minutes. Admin signs in separately to manage movies, showtimes, users, and all bookings. A small React (Vite) UI is included so the flows can be clicked through in a browser — the design work is on the backend.

## Roles

| Role | Can do |
|---|---|
| `USER` | See movies, book seats, pay, track own tickets |
| `ADMIN` | Add / edit / delete movies, add showtimes, see all users and bookings |

## Why I split it this way

Two services:

| Service | Port | Owns |
|---|---|---|
| `show-service` | 8081 | Movies, shows, seat map |
| `booking-service` | 8082 | Users, login, holds, payment, expiry |

`show-service` is the only service that can change a seat. `booking-service` calls it over HTTP with an internal key. Seat booking uses optimistic locking. After pay, I publish `tickethive.booking.confirmed`. Redis cache-aside on reads; writes clear the keys. Hold attempts are rate-limited. Pay uses an idempotency key. If show-service is down, a circuit breaker fails fast.

## Seed logins

| Email | Password | Role |
|---|---|---|
| `admin@tickethive.com` | `admin123` | ADMIN |
| `rahul@example.com` | `rahul123` | USER |
| `priya@example.com` | `priya123` | USER |

## Tech stack

Java 21, Spring Boot 3.4.3, Spring Security + JWT, JPA/Hibernate, Flyway, PostgreSQL, Redis, Resilience4j, Kafka, React (Vite), Docker, Kubernetes manifests, GitHub Actions, Maven.

## Project structure

```
tickethive/
  pom.xml
  docker-compose.yml
  .github/workflows/ci.yml
  k8s/
  show-service/      # 8081
  booking-service/   # 8082
  web-ui/            # 5180
```

Postgres database `tickethive`:

| Schema | Tables |
|---|---|
| `tickethive_auth` | `users` |
| `tickethive_show` | `movies`, `shows`, `seats` |
| `tickethive_booking` | `bookings`, `booking_seats`, `payment_idempotency` |

Redis: `localhost:6379`

## Seed movies

| Movie | Show | Price |
|---|---|---|
| Inception | Screen 1, tomorrow 7:00 PM IST | ₹250 |
| Dangal | Screen 2, tomorrow 9:30 PM IST | ₹200 |
| 3 Idiots | Screen 1, day after 4:00 PM IST | ₹180 |

12 seats per show (A1–A6, B1–B6). Inception A1 and A2 start as booked.

## Run

```bash
mvn -DskipTests package
docker compose up --build
```

- UI: http://localhost:5180
- Login: `POST http://localhost:8182/api/v1/auth/login`
- Postgres: `localhost:5432` / `tickethive` / `tickethive`
- Redis: `localhost:6379`

```bash
docker compose up postgres kafka redis
mvn -pl show-service spring-boot:run
mvn -pl booking-service spring-boot:run
cd web-ui && npm install && npm run dev
```

```bash
kubectl apply -f k8s/namespace.yaml -f k8s/configmap.yaml -f k8s/postgres.yaml -f k8s/redis.yaml -f k8s/show-service.yaml -f k8s/booking-service.yaml
```

## API

```bash
TOKEN=$(curl -s -X POST http://localhost:8182/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"rahul@example.com","password":"rahul123"}' | jq -r .token)

curl -s http://localhost:8081/api/v1/movies
curl -s http://localhost:8182/api/v1/bookings/me -H "Authorization: Bearer $TOKEN"
```

Admin catalogue:

```bash
ADMIN=$(curl -s -X POST http://localhost:8182/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@tickethive.com","password":"admin123"}' | jq -r .token)

curl -s http://localhost:8182/api/v1/admin/bookings -H "Authorization: Bearer $ADMIN"
```

## Tests

```bash
mvn -B verify
```
