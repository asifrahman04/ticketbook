# Ticketbook

Ticket booking backend (Java 21, Spring Boot 3.3, MySQL, Redis, Docker Compose).
Goal: **no double booking** even when many users try to book the same seat at the same time.

## Roadmap
- [x] Step 1: Project setup, entities (Movie, Show, Seat), create movie/show, list seats
- [ ] Step 2: Booking API + concurrency-safe seat locking
- [ ] Step 3: Redis seat hold (5 min TTL) + Spring Security (JWT)
- [ ] Step 4: Kafka events, JUnit/Mockito tests, Swagger
- [ ] Step 5: Deploy, architecture diagram, load test results

## Run locally (simplest way)
Requirements: Java 21 and Maven only. No Docker, no database install.

```bash
mvn spring-boot:run         # starts the app on http://localhost:8080 with an in-memory H2 database
```
H2 web console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:ticketbook`, user `sa`, empty password).

## Run with MySQL and Redis (later steps)
```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## No local setup at all: GitHub Codespaces
Push this repo to GitHub, click Code > Codespaces > Create codespace, then run `mvn spring-boot:run` in the terminal.

## Try the APIs
```bash
# 1. create a movie
curl -X POST localhost:8080/api/movies -H "Content-Type: application/json" \
  -d '{"title":"Inception","language":"English","durationMinutes":148}'

# 2. create a show (this also creates 5 rows x 10 seats = 50 seats)
curl -X POST localhost:8080/api/shows -H "Content-Type: application/json" \
  -d '{"movieId":1,"screen":"Screen 1","startTime":"2026-12-20T18:30:00","rows":5,"seatsPerRow":10}'

# 3. see the seats of show 1
curl localhost:8080/api/shows/1/seats
```
